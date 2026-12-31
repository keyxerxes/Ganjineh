package com.example.data.download

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.GanjoorDatabase
import com.example.domain.model.DownloadStatus
import com.example.domain.model.Poet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream
import kotlin.coroutines.coroutineContext

data class GdbImportResult(
    val poemCount: Int,
    val categoryCount: Int,
    val localAvatarPath: String?,
    val description: String?
)

class GdbPackageImporter(
    private val context: Context,
    private val database: GanjoorDatabase
) {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun downloadAndImport(
        poet: Poet,
        onDownloadProgress: (bytesRead: Long, totalBytes: Long) -> Unit,
        onStageChanged: (stage: String, completedPoems: Int, totalPoems: Int) -> Unit
    ): GdbImportResult = withContext(Dispatchers.IO) {
        val downloadUrl = poet.gdbDownloadUrl?.takeIf { it.isNotBlank() }
            ?: error("آدرس بسته فشرده برای این شاعر موجود نیست")

        val workDir = File(context.cacheDir, "gdb_tmp_${poet.id}_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
        val zipFile = File(workDir, "package.zip")
        val avatarDir = File(context.filesDir, "poet_avatars").apply { mkdirs() }

        try {
            // 1. Stream download .zip package
            onStageChanged("در حال دانلود بسته فشرده...", 0, 0)
            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "GanjinehAndroid/2.0")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("خطا در دانلود بسته شاعر (${response.code})")
                }
                val body = response.body ?: error("پاسخ خالی از سرور")
                val expectedTotal = if (body.contentLength() > 0L) body.contentLength() else poet.gdbSizeBytes
                var downloaded = 0L
                var lastReportTime = 0L

                body.byteStream().use { input ->
                    BufferedOutputStream(FileOutputStream(zipFile)).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportTime > 80L || (expectedTotal > 0 && downloaded >= expectedTotal)) {
                                onDownloadProgress(downloaded, expectedTotal)
                                lastReportTime = now
                            }
                        }
                        output.flush()
                    }
                }
                onDownloadProgress(downloaded, maxOf(expectedTotal, downloaded))
            }

            // 2. Safely extract .gdb and bundled .png avatar
            onStageChanged("در حال استخراج بسته...", 0, 0)
            var extractedGdb: File? = null
            var savedAvatarPath: String? = null
            val workDirCanonical = workDir.canonicalPath + File.separator
            var totalExtractedBytes = 0L
            val maxExtractedBytes = 250L * 1024L * 1024L // 250 MB safety cap

            ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
                while (true) {
                    coroutineContext.ensureActive()
                    val entry = zis.nextEntry ?: break
                    if (entry.isDirectory) {
                        zis.closeEntry()
                        continue
                    }
                    val safeName = File(entry.name).name
                    if (safeName.isBlank()) {
                        zis.closeEntry()
                        continue
                    }
                    val lower = safeName.lowercase()
                    val targetFile: File? = when {
                        lower.endsWith(".gdb") -> {
                            val candidate = File(workDir, safeName)
                            if (!candidate.canonicalPath.startsWith(workDirCanonical)) {
                                error("مسیر نامعتبر در فایل فشرده")
                            }
                            candidate
                        }
                        lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> {
                            val ext = if (lower.endsWith(".png")) "png" else "jpg"
                            File(avatarDir, "${poet.id}.$ext")
                        }
                        else -> null
                    }

                    if (targetFile != null) {
                        BufferedOutputStream(FileOutputStream(targetFile)).use { out ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val r = zis.read(buf)
                                if (r == -1) break
                                totalExtractedBytes += r
                                if (totalExtractedBytes > maxExtractedBytes) {
                                    error("حجم بسته استخراج‌شده بیش از حد مجاز است")
                                }
                                out.write(buf, 0, r)
                            }
                            out.flush()
                        }
                        if (lower.endsWith(".gdb")) {
                            extractedGdb = targetFile
                        } else {
                            savedAvatarPath = targetFile.absolutePath
                        }
                    }
                    zis.closeEntry()
                }
            }

            val gdbFile = extractedGdb ?: error("فایل پایگاه داده (.gdb) در بسته یافت نشد")

            // 3. Read SQLite .gdb and bulk-import inside single Room transaction
            onStageChanged("در حال ثبت آنی اشعار در حافظه...", 0, 0)
            val result = importGdbFile(
                gdbFile = gdbFile,
                targetPoet = poet,
                savedAvatarPath = savedAvatarPath,
                onProgress = { done, total ->
                    onStageChanged("در حال ذخیره اشعار...", done, total)
                }
            )
            result
        } finally {
            zipFile.delete()
            workDir.deleteRecursively()
        }
    }

    private suspend fun importGdbFile(
        gdbFile: File,
        targetPoet: Poet,
        savedAvatarPath: String?,
        onProgress: (done: Int, total: Int) -> Unit
    ): GdbImportResult {
        val srcDb = SQLiteDatabase.openDatabase(
            gdbFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )
        try {
            // Read poet description if present
            var poetDescription: String? = null
            var effectivePoetName = targetPoet.name
            srcDb.rawQuery("SELECT id, name, description FROM poet", null).use { c ->
                while (c.moveToNext()) {
                    val pId = c.getInt(0)
                    val pName = if (!c.isNull(1)) c.getString(1) else null
                    val pDesc = if (!c.isNull(2)) c.getString(2) else null
                    if (pId == targetPoet.id || poetDescription == null) {
                        if (!pDesc.isNullOrBlank()) poetDescription = pDesc
                        if (effectivePoetName.isBlank() && !pName.isNullOrBlank()) {
                            effectivePoetName = pName
                        }
                    }
                }
            }

            // Read all categories
            data class RawCat(
                val id: Int,
                val poetId: Int,
                val title: String,
                val parentId: Int,
                val url: String?
            )
            val rawCats = LinkedHashMap<Int, RawCat>()
            srcDb.rawQuery("SELECT id, poet_id, text, parent_id, url FROM cat ORDER BY parent_id ASC, id ASC", null).use { c ->
                while (c.moveToNext()) {
                    val id = c.getInt(0)
                    val pId = if (!c.isNull(1) && c.getInt(1) != 0) c.getInt(1) else targetPoet.id
                    val text = if (!c.isNull(2)) c.getString(2).orEmpty() else ""
                    val parentId = if (!c.isNull(3)) c.getInt(3) else 0
                    val url = if (!c.isNull(4)) c.getString(4) else null
                    rawCats[id] = RawCat(id, pId, text, parentId, url)
                }
            }

            // Read poems
            data class RawPoem(
                val id: Int,
                val catId: Int,
                val title: String,
                val url: String?
            )
            val rawPoems = ArrayList<RawPoem>()
            val poemsByCat = HashMap<Int, MutableList<RawPoem>>()
            srcDb.rawQuery("SELECT id, cat_id, title, url FROM poem ORDER BY cat_id ASC, id ASC", null).use { c ->
                while (c.moveToNext()) {
                    val p = RawPoem(
                        id = c.getInt(0),
                        catId = c.getInt(1),
                        title = if (!c.isNull(2)) c.getString(2).orEmpty() else "",
                        url = if (!c.isNull(3)) c.getString(3) else null
                    )
                    rawPoems.add(p)
                    poemsByCat.getOrPut(p.catId) { mutableListOf() }.add(p)
                }
            }

            // Build prev/next navigation map per category
            val navMap = HashMap<Int, Pair<RawPoem?, RawPoem?>>(rawPoems.size)
            for (list in poemsByCat.values) {
                for (idx in list.indices) {
                    val prev = list.getOrNull(idx - 1)
                    val next = list.getOrNull(idx + 1)
                    navMap[list[idx].id] = prev to next
                }
            }

            // Precompute ancestorsSerialized for each category
            fun buildAncestors(catId: Int): String {
                val chain = ArrayList<Pair<Int, String>>()
                var currId = rawCats[catId]?.parentId ?: 0
                var guard = 0
                while (currId != 0 && guard < 12) {
                    val parent = rawCats[currId] ?: break
                    val safeTitle = parent.title.replace("||", " ").replace("::", " ")
                    chain.add(parent.id to safeTitle)
                    currId = parent.parentId
                    guard++
                }
                chain.reverse()
                return chain.joinToString("||") { "${it.first}::${it.second}" }
            }

            // Write to Room inside a single fast transaction
            val totalPoems = rawPoems.size
            val now = System.currentTimeMillis()
            val writableDb: SupportSQLiteDatabase = database.openHelper.writableDatabase
            writableDb.beginTransaction()
            try {
                // Clean old verses & poems for this poet to avoid duplicate/stale verses when updating
                writableDb.execSQL(
                    "DELETE FROM verses WHERE poemId IN (SELECT id FROM poems WHERE poetId = ?)",
                    arrayOf(targetPoet.id)
                )
                writableDb.execSQL(
                    "DELETE FROM poems WHERE poetId = ?",
                    arrayOf(targetPoet.id)
                )

                // Insert categories
                val catStmt = writableDb.compileStatement(
                    """
                    INSERT OR REPLACE INTO categories
                    (id, poetId, parentId, title, fullUrl, description, ancestorsSerialized, isDownloaded, poemCount, sortOrder)
                    VALUES (?, ?, ?, ?, ?, ?, ?, 1, ?, ?)
                    """.trimIndent()
                )
                var catOrder = 0
                for (cat in rawCats.values) {
                    catStmt.clearBindings()
                    catStmt.bindLong(1, cat.id.toLong())
                    catStmt.bindLong(2, targetPoet.id.toLong())
                    if (cat.parentId == 0) catStmt.bindNull(3) else catStmt.bindLong(3, cat.parentId.toLong())
                    catStmt.bindString(4, cat.title)
                    if (cat.url.isNullOrBlank()) catStmt.bindNull(5) else catStmt.bindString(5, cat.url)
                    catStmt.bindNull(6)
                    catStmt.bindString(7, buildAncestors(cat.id))
                    catStmt.bindLong(8, (poemsByCat[cat.id]?.size ?: 0).toLong())
                    catStmt.bindLong(9, (catOrder++).toLong())
                    catStmt.executeInsert()
                }
                catStmt.close()

                // First read all verses grouped by poem_id (faster single sequential table scan!)
                data class RawVerse(val vOrder: Int, val position: Int, val text: String)
                val versesByPoem = HashMap<Int, ArrayList<RawVerse>>(maxOf(totalPoems, 16))
                srcDb.rawQuery(
                    "SELECT poem_id, vorder, position, text FROM verse ORDER BY poem_id ASC, vorder ASC",
                    null
                ).use { c ->
                    while (c.moveToNext()) {
                        val poemId = c.getInt(0)
                        val vOrder = c.getInt(1)
                        val position = c.getInt(2)
                        val text = if (!c.isNull(3)) c.getString(3).orEmpty().trim() else ""
                        versesByPoem.getOrPut(poemId) { ArrayList(16) }.add(
                            RawVerse(vOrder, position, text)
                        )
                    }
                }

                // Insert poems
                val poemStmt = writableDb.compileStatement(
                    """
                    INSERT OR REPLACE INTO poems
                    (id, catId, poetId, poetName, categoryTitle, title, fullTitle, fullUrl, plainText,
                     poemSummary, metre, rhymeLetters, poemFormat, sourceName,
                     nextPoemId, nextPoemTitle, prevPoemId, prevPoemTitle, isDownloaded, savedAtMillis)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL, NULL, NULL, NULL, ?, ?, ?, ?, 1, ?)
                    """.trimIndent()
                )
                val verseStmt = writableDb.compileStatement(
                    """
                    INSERT INTO verses (remoteId, poemId, vOrder, coupletIndex, versePosition, text)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                )

                var insertedPoems = 0
                for (poem in rawPoems) {
                    coroutineContext.ensureActive()
                    val catTitle = rawCats[poem.catId]?.title.orEmpty()
                    val verses = versesByPoem[poem.id].orEmpty()
                    val plainText = verses.joinToString("\n") { it.text }
                    val fullTitle = if (catTitle.isNotBlank()) {
                        "$effectivePoetName » $catTitle » ${poem.title}"
                    } else {
                        "$effectivePoetName » ${poem.title}"
                    }
                    val (prevPoem, nextPoem) = navMap[poem.id] ?: (null to null)

                    poemStmt.clearBindings()
                    poemStmt.bindLong(1, poem.id.toLong())
                    poemStmt.bindLong(2, poem.catId.toLong())
                    poemStmt.bindLong(3, targetPoet.id.toLong())
                    poemStmt.bindString(4, effectivePoetName)
                    poemStmt.bindString(5, catTitle)
                    poemStmt.bindString(6, poem.title)
                    poemStmt.bindString(7, fullTitle)
                    if (poem.url.isNullOrBlank()) poemStmt.bindNull(8) else poemStmt.bindString(8, poem.url)
                    poemStmt.bindString(9, plainText)
                    if (nextPoem == null) {
                        poemStmt.bindNull(10)
                        poemStmt.bindNull(11)
                    } else {
                        poemStmt.bindLong(10, nextPoem.id.toLong())
                        poemStmt.bindString(11, nextPoem.title)
                    }
                    if (prevPoem == null) {
                        poemStmt.bindNull(12)
                        poemStmt.bindNull(13)
                    } else {
                        poemStmt.bindLong(12, prevPoem.id.toLong())
                        poemStmt.bindString(13, prevPoem.title)
                    }
                    poemStmt.bindLong(14, now)
                    poemStmt.executeInsert()

                    // Insert verses with accurate coupletIndex computation
                    var coupletIndex = 0
                    for (v in verses) {
                        if (v.position == 1 || v.position == 3) {
                            // second hemistich keeps same coupletIndex
                        } else if (v.vOrder > 1 && verses.firstOrNull()?.vOrder != v.vOrder) {
                            coupletIndex++
                        }
                        verseStmt.clearBindings()
                        verseStmt.bindLong(1, (poem.id * 1000L + v.vOrder))
                        verseStmt.bindLong(2, poem.id.toLong())
                        verseStmt.bindLong(3, v.vOrder.toLong())
                        verseStmt.bindLong(4, coupletIndex.toLong())
                        verseStmt.bindLong(5, v.position.toLong())
                        verseStmt.bindString(6, v.text)
                        verseStmt.executeInsert()
                    }

                    insertedPoems++
                    if (insertedPoems % 50 == 0 || insertedPoems == totalPoems) {
                        onProgress(insertedPoems, totalPoems)
                    }
                }
                poemStmt.close()
                verseStmt.close()

                writableDb.setTransactionSuccessful()
            } finally {
                writableDb.endTransaction()
            }

            // Update poet metadata & installedPubDate
            val installedCount = database.ganjoorDao().countDownloadedPoemsForPoet(targetPoet.id)
            database.ganjoorDao().updatePoetAfterGdbImport(
                poetId = targetPoet.id,
                status = DownloadStatus.COMPLETE.name,
                count = installedCount,
                installedPubDate = targetPoet.remotePubDate,
                localAvatarPath = savedAvatarPath,
                description = poetDescription
            )

            return GdbImportResult(
                poemCount = installedCount,
                categoryCount = rawCats.size,
                localAvatarPath = savedAvatarPath,
                description = poetDescription
            )
        } finally {
            srcDb.close()
        }
    }
}
