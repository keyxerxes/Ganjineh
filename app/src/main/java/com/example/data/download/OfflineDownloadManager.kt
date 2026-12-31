package com.example.data.download

import android.content.Context
import com.example.data.local.CategoryEntity
import com.example.data.local.GanjoorDao
import com.example.data.local.GanjoorDatabase
import com.example.data.remote.GanjoorApiService
import com.example.data.remote.GanjoorCatDto
import com.example.data.repository.GanjoorMapper
import com.example.domain.model.DownloadStatus
import com.example.domain.model.DownloadTaskProgress
import com.example.domain.model.Poet
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.atomic.AtomicInteger

class OfflineDownloadManager(
    appContext: Context,
    database: GanjoorDatabase,
    private val api: GanjoorApiService,
    private val dao: GanjoorDao
) {
    private val gdbImporter = GdbPackageImporter(appContext.applicationContext, database)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val runningJobs = mutableMapOf<String, Job>()

    private val _activeDownloads = MutableStateFlow<Map<String, DownloadTaskProgress>>(emptyMap())
    val activeDownloads: StateFlow<Map<String, DownloadTaskProgress>> = _activeDownloads.asStateFlow()

    /**
     * Downloads or updates a poet's complete works.
     * Primary path: ultra-fast official Ganjoor `.gdb` zip package (< 1 MB for most poets).
     * Fallback path: REST API tree download if no GDB package URL is available.
     */
    fun downloadPoetAll(poet: Poet, forceRefresh: Boolean = false) {
        val key = poetKey(poet.id)
        if (runningJobs[key]?.isActive == true) return

        val job = scope.launch {
            try {
                // Ensure we have the latest GDB metadata if missing
                val resolvedPoet = resolveLatestPoetMeta(poet, forceRefresh)

                if (!resolvedPoet.gdbDownloadUrl.isNullOrBlank()) {
                    val isUpdate = resolvedPoet.hasPoemUpdate || forceRefresh
                    val title = if (isUpdate) {
                        "بروزرسانی دیوان ${resolvedPoet.name}"
                    } else {
                        "دیوان ${resolvedPoet.name}"
                    }
                    try {
                        updateProgress(
                            DownloadTaskProgress(
                                targetKey = key,
                                title = title,
                                poetId = resolvedPoet.id,
                                catId = resolvedPoet.rootCatId,
                                completedPoems = 0,
                                totalPoems = 0,
                                currentPoemTitle = "شروع دریافت بسته فشرده...",
                                bytesDownloaded = 0L,
                                totalBytes = resolvedPoet.gdbSizeBytes,
                                isPackageMode = true
                            )
                        )
                        val result = gdbImporter.downloadAndImport(
                            poet = resolvedPoet,
                            onDownloadProgress = { read, total ->
                                updateProgress(
                                    DownloadTaskProgress(
                                        targetKey = key,
                                        title = title,
                                        poetId = resolvedPoet.id,
                                        catId = resolvedPoet.rootCatId,
                                        completedPoems = 0,
                                        totalPoems = 0,
                                        currentPoemTitle = "در حال دریافت بسته فشرده...",
                                        bytesDownloaded = read,
                                        totalBytes = if (total > 0L) total else resolvedPoet.gdbSizeBytes,
                                        isPackageMode = true
                                    )
                                )
                            },
                            onStageChanged = { stage, donePoems, totalPoems ->
                                updateProgress(
                                    DownloadTaskProgress(
                                        targetKey = key,
                                        title = title,
                                        poetId = resolvedPoet.id,
                                        catId = resolvedPoet.rootCatId,
                                        completedPoems = donePoems,
                                        totalPoems = totalPoems,
                                        currentPoemTitle = stage,
                                        bytesDownloaded = resolvedPoet.gdbSizeBytes,
                                        totalBytes = resolvedPoet.gdbSizeBytes,
                                        isPackageMode = totalPoems == 0
                                    )
                                )
                            }
                        )
                        updateProgress(
                            DownloadTaskProgress(
                                targetKey = key,
                                title = title,
                                poetId = resolvedPoet.id,
                                catId = resolvedPoet.rootCatId,
                                completedPoems = result.poemCount,
                                totalPoems = result.poemCount,
                                currentPoemTitle = "${result.poemCount} شعر با موفقیت ذخیره شد",
                                isFinished = true,
                                bytesDownloaded = resolvedPoet.gdbSizeBytes,
                                totalBytes = resolvedPoet.gdbSizeBytes,
                                isPackageMode = false
                            )
                        )
                        return@launch
                    } catch (e: CancellationException) {
                        throw e
                    } catch (gdbError: Exception) {
                        // Fall back cleanly to REST API only when the poet has no prior full install
                        if (forceRefresh || resolvedPoet.downloadStatus == DownloadStatus.COMPLETE) {
                            throw gdbError
                        }
                        updateProgress(
                            DownloadTaskProgress(
                                targetKey = key,
                                title = "دیوان ${resolvedPoet.name}",
                                poetId = resolvedPoet.id,
                                catId = resolvedPoet.rootCatId,
                                completedPoems = 0,
                                totalPoems = 0,
                                currentPoemTitle = "تلاش با روش جایگزین (دریافت آنلاین)..."
                            )
                        )
                    }
                }

                // Fallback REST API download
                updateProgress(
                    DownloadTaskProgress(
                        targetKey = key,
                        title = "کل آثار ${resolvedPoet.name}",
                        poetId = resolvedPoet.id,
                        catId = resolvedPoet.rootCatId,
                        completedPoems = 0,
                        totalPoems = 0,
                        currentPoemTitle = "در حال دریافت فهرست کتاب‌ها..."
                    )
                )
                val poetComplete = api.getPoetById(resolvedPoet.id)
                val rootCat = poetComplete.cat ?: error("فهرست کتاب‌های شاعر دریافت نشد")
                executeCategoryTreeDownload(
                    key = key,
                    title = "کل آثار ${resolvedPoet.name}",
                    poetId = resolvedPoet.id,
                    rootCat = rootCat,
                    markPoetComplete = true
                )
            } catch (e: CancellationException) {
                removeProgress(key)
                throw e
            } catch (e: Exception) {
                setError(
                    key,
                    "دیوان ${poet.name}",
                    poet.id,
                    poet.rootCatId,
                    e.message ?: "خطا در دانلود"
                )
            } finally {
                runningJobs.remove(key)
            }
        }
        runningJobs[key] = job
    }

    fun updateAllOutdatedPoets(poets: List<Poet>) {
        val targets = poets.filter { it.hasPoemUpdate || (it.downloadStatus == DownloadStatus.COMPLETE && it.hasFastPackage && it.installedPubDate.isNullOrBlank()) }
        if (targets.isEmpty()) return
        targets.forEach { poet ->
            downloadPoetAll(poet, forceRefresh = true)
        }
    }

    private suspend fun resolveLatestPoetMeta(poet: Poet, forceRefresh: Boolean): Poet {
        val existing = dao.getPoetById(poet.id)?.let(GanjoorMapper::poetEntityToDomain) ?: poet
        if (!existing.gdbDownloadUrl.isNullOrBlank() && !forceRefresh) {
            return existing
        }
        val catalog = GdbCatalogParser.fetchCatalog().getOrNull() ?: return existing
        val match = catalog.firstOrNull { it.poetId == poet.id } ?: return existing
        dao.updatePoetGdbMeta(
            poetId = match.poetId,
            catId = match.catId,
            downloadUrl = match.downloadUrl,
            sizeBytes = match.fileSizeBytes,
            pubDate = match.pubDate,
            imageUrl = match.imageUrl
        )
        return dao.getPoetById(poet.id)?.let(GanjoorMapper::poetEntityToDomain) ?: existing.copy(
            gdbDownloadUrl = match.downloadUrl,
            gdbSizeBytes = match.fileSizeBytes,
            remotePubDate = match.pubDate,
            imageUrl = existing.imageUrl ?: match.imageUrl
        )
    }

    fun downloadCategory(poetId: Int, poetName: String, catId: Int, catTitle: String) {
        val key = catKey(catId)
        if (runningJobs[key]?.isActive == true) return

        val job = scope.launch {
            try {
                val title = if (poetName.isNotBlank()) "$poetName • $catTitle" else catTitle
                updateProgress(
                    DownloadTaskProgress(
                        targetKey = key,
                        title = title,
                        poetId = poetId,
                        catId = catId,
                        completedPoems = 0,
                        totalPoems = 0,
                        currentPoemTitle = "در حال آماده‌سازی فهرست بخش..."
                    )
                )
                val catResponse = api.getCategoryById(catId, poems = true)
                val rootCat = catResponse.cat ?: error("اطلاعات بخش دریافت نشد")
                executeCategoryTreeDownload(
                    key = key,
                    title = title,
                    poetId = catResponse.poet?.id ?: poetId,
                    rootCat = rootCat,
                    markPoetComplete = false
                )
            } catch (e: CancellationException) {
                removeProgress(key)
                throw e
            } catch (e: Exception) {
                setError(key, catTitle, poetId, catId, e.message ?: "خطا در دانلود بخش")
            } finally {
                runningJobs.remove(key)
            }
        }
        runningJobs[key] = job
    }

    fun cancelDownload(targetKey: String) {
        runningJobs[targetKey]?.cancel()
        runningJobs.remove(targetKey)
        removeProgress(targetKey)
    }

    fun dismissDownloadBanner(targetKey: String) {
        removeProgress(targetKey)
    }

    suspend fun deletePoetDownloads(poetId: Int) {
        cancelDownload(poetKey(poetId))
        dao.removePoetDownloads(poetId)
    }

    suspend fun deleteCategoryDownloads(catId: Int, poetId: Int) {
        cancelDownload(catKey(catId))
        dao.deleteDownloadedPoemsForCategory(catId)
        dao.markCategoryDownloaded(catId, false)
        val remaining = dao.countDownloadedPoemsForPoet(poetId)
        val status = if (remaining > 0) DownloadStatus.PARTIAL.name else DownloadStatus.NONE.name
        dao.updatePoetDownloadStats(poetId, status, remaining)
        if (remaining == 0) {
            dao.clearInstalledPubDate(poetId)
        }
    }

    private suspend fun executeCategoryTreeDownload(
        key: String,
        title: String,
        poetId: Int,
        rootCat: GanjoorCatDto,
        markPoetComplete: Boolean
    ) {
        val allCategories = mutableListOf<GanjoorCatDto>()
        val poemIdsWithTitles = linkedMapOf<Int, String>()

        suspend fun traverse(cat: GanjoorCatDto, parentId: Int?, order: Int) {
            dao.upsertCategory(
                GanjoorMapper.catDtoToEntity(
                    cat = cat,
                    poetId = poetId,
                    parentId = parentId,
                    sortOrder = order,
                    isDownloaded = false
                )
            )
            allCategories.add(cat)
            cat.poems.orEmpty().forEach { poem ->
                poemIdsWithTitles[poem.id] = poem.title
            }
            cat.children.orEmpty().forEachIndexed { idx, childSummary ->
                updateProgress(
                    DownloadTaskProgress(
                        targetKey = key,
                        title = title,
                        poetId = poetId,
                        catId = rootCat.id,
                        completedPoems = 0,
                        totalPoems = poemIdsWithTitles.size,
                        currentPoemTitle = "بررسی ${childSummary.title}..."
                    )
                )
                val childFull = api.getCategoryById(childSummary.id, poems = true).cat
                if (childFull != null) {
                    traverse(childFull, cat.id, idx)
                } else {
                    dao.upsertCategory(
                        CategoryEntity(
                            id = childSummary.id,
                            poetId = poetId,
                            parentId = cat.id,
                            title = childSummary.title,
                            fullUrl = childSummary.fullUrl,
                            description = childSummary.description,
                            sortOrder = idx
                        )
                    )
                }
            }
        }

        traverse(rootCat, rootCat.ancestors?.lastOrNull()?.id, 0)

        val total = poemIdsWithTitles.size
        if (total == 0) {
            allCategories.forEach { dao.markCategoryDownloaded(it.id, true) }
            removeProgress(key)
            return
        }

        val completedCounter = AtomicInteger(0)
        val semaphore = Semaphore(4)

        coroutineScope {
            poemIdsWithTitles.entries.map { (poemId, poemTitle) ->
                async {
                    semaphore.withPermit {
                        val existing = dao.getPoemById(poemId)
                        val hasVerses = existing != null && existing.isDownloaded && dao.getVersesForPoem(poemId).isNotEmpty()
                        if (!hasVerses) {
                            val remotePoem = api.getPoemById(
                                id = poemId,
                                catInfo = true,
                                catPoems = false,
                                rhymes = true,
                                recitations = false,
                                comments = false,
                                navigation = true
                            )
                            val poemEntity = GanjoorMapper.poemDtoToEntity(remotePoem, isDownloaded = true)
                            val verseEntities = GanjoorMapper.verseDtosToEntities(poemId, remotePoem.verses.orEmpty())
                            dao.saveFullPoemWithVerses(poemEntity, verseEntities)
                        }
                        val done = completedCounter.incrementAndGet()
                        updateProgress(
                            DownloadTaskProgress(
                                targetKey = key,
                                title = title,
                                poetId = poetId,
                                catId = rootCat.id,
                                completedPoems = done,
                                totalPoems = total,
                                currentPoemTitle = poemTitle
                            )
                        )
                    }
                }
            }.awaitAll()
        }

        allCategories.forEach { dao.markCategoryDownloaded(it.id, true) }
        val totalForPoet = dao.countDownloadedPoemsForPoet(poetId)
        val status = if (markPoetComplete) DownloadStatus.COMPLETE.name else DownloadStatus.PARTIAL.name
        dao.updatePoetDownloadStats(poetId, status, totalForPoet)

        updateProgress(
            DownloadTaskProgress(
                targetKey = key,
                title = title,
                poetId = poetId,
                catId = rootCat.id,
                completedPoems = total,
                totalPoems = total,
                currentPoemTitle = "دانلود با موفقیت کامل شد",
                isFinished = true
            )
        )
    }

    private fun updateProgress(progress: DownloadTaskProgress) {
        _activeDownloads.update { it + (progress.targetKey to progress) }
    }

    private fun removeProgress(key: String) {
        _activeDownloads.update { it - key }
    }

    private fun setError(key: String, title: String, poetId: Int, catId: Int?, message: String) {
        _activeDownloads.update {
            it + (key to DownloadTaskProgress(
                targetKey = key,
                title = title,
                poetId = poetId,
                catId = catId,
                completedPoems = 0,
                totalPoems = 0,
                errorMessage = message
            ))
        }
    }

    companion object {
        fun poetKey(poetId: Int) = "poet_$poetId"
        fun catKey(catId: Int) = "cat_$catId"
    }
}
