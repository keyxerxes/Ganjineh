package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class ReleaseApkAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val abi: String
)

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val tagName: String,
    val notes: String,
    val selectedAsset: ReleaseApkAsset,
    val universalSizeBytes: Long? = null
) {
    val sizeMbText: String
        get() = AppUpdateManager.formatBytes(selectedAsset.sizeBytes)

    val savingsPercent: Int?
        get() {
            val uni = universalSizeBytes ?: return null
            if (uni <= selectedAsset.sizeBytes || uni <= 0L) return null
            return (((uni - selectedAsset.sizeBytes) * 100) / uni).toInt()
        }
}

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val currentVersionName: String) : UpdateUiState
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateUiState
    data class Downloading(
        val info: AppUpdateInfo,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateUiState
    data class ReadyToInstall(
        val info: AppUpdateInfo,
        val apkFile: File,
        val needsInstallPermission: Boolean = false
    ) : UpdateUiState
    data class Error(val message: String, val isRepoMissing: Boolean = false) : UpdateUiState
}

class AppUpdateManager(
    private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var downloadJob: Job? = null

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "GanjinehAndroid/${BuildConfig.VERSION_NAME}")
                        .build()
                )
            }
            .build()
    }

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    init {
        cleanupOldUpdates()
    }

    fun checkForUpdates(repoInput: String, silent: Boolean = false) {
        val repo = normalizeRepoSlug(repoInput)
        if (repo.isBlank() || !repo.contains("/")) {
            if (!silent) {
                _state.value = UpdateUiState.Error(
                    message = "آدرس مخزن گیت‌هاب تنظیم نشده است (فرمت: username/repo).",
                    isRepoMissing = true
                )
            }
            return
        }

        if (_state.value is UpdateUiState.Downloading) return

        scope.launch {
            if (!silent) {
                _state.value = UpdateUiState.Checking
            }
            val result = fetchLatestRelease(repo)
            result.onSuccess { info ->
                if (info != null) {
                    _state.value = UpdateUiState.UpdateAvailable(info)
                } else {
                    if (!silent) {
                        _state.value = UpdateUiState.UpToDate(BuildConfig.VERSION_NAME)
                    } else if (_state.value is UpdateUiState.Checking) {
                        _state.value = UpdateUiState.Idle
                    }
                }
            }.onFailure { err ->
                if (!silent) {
                    _state.value = UpdateUiState.Error(
                        message = err.message ?: "خطا در بررسی بروزرسانی از گیت‌هاب"
                    )
                }
            }
        }
    }

    fun downloadAndPrepareInstall(info: AppUpdateInfo) {
        if (downloadJob?.isActive == true) return
        downloadJob = scope.launch {
            try {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val targetFile = File(updatesDir, "ganjineh-update.apk")
                val tempFile = File(updatesDir, "ganjineh-update.apk.part")
                if (tempFile.exists()) tempFile.delete()

                val request = Request.Builder()
                    .url(info.selectedAsset.downloadUrl)
                    .header("Accept", "application/octet-stream")
                    .build()

                _state.value = UpdateUiState.Downloading(info, 0L, info.selectedAsset.sizeBytes)

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("دانلود نسخه جدید ناموفق بود (کد ${response.code})")
                    }
                    val body = response.body ?: error("پاسخ دانلود خالی است")
                    val total = body.contentLength().takeIf { it > 0 } ?: info.selectedAsset.sizeBytes
                    var downloaded = 0L
                    var lastEmitTime = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                if (now - lastEmitTime >= 120L || downloaded >= total) {
                                    lastEmitTime = now
                                    _state.value = UpdateUiState.Downloading(info, downloaded, total)
                                }
                            }
                            output.flush()
                        }
                    }
                }

                if (tempFile.length() <= 0L) {
                    tempFile.delete()
                    error("فایل دانلودشده ناقص است")
                }
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !context.packageManager.canRequestPackageInstalls()

                _state.value = UpdateUiState.ReadyToInstall(
                    info = info,
                    apkFile = targetFile,
                    needsInstallPermission = needsPermission
                )

                if (!needsPermission) {
                    withContext(Dispatchers.Main) {
                        launchApkInstaller(targetFile)
                    }
                }
            } catch (_: CancellationException) {
                _state.value = UpdateUiState.UpdateAvailable(info)
            } catch (e: Exception) {
                _state.value = UpdateUiState.Error(e.message ?: "خطا در دانلود فایل بروزرسانی")
            } finally {
                downloadJob = null
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    fun installPreparedApk(apkFile: File, info: AppUpdateInfo) {
        if (!apkFile.exists()) {
            _state.value = UpdateUiState.Error("فایل نصب یافت نشد؛ دوباره دانلود کنید.")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            _state.value = UpdateUiState.ReadyToInstall(
                info = info,
                apkFile = apkFile,
                needsInstallPermission = true
            )
            return
        }
        launchApkInstaller(apkFile)
    }

    fun clearStatus() {
        if (_state.value !is UpdateUiState.Downloading) {
            _state.value = UpdateUiState.Idle
        }
    }

    private fun launchApkInstaller(apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private suspend fun fetchLatestRelease(repo: String): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.github.com/repos/$repo/releases/latest"
            val request = Request.Builder().url(url).build()
            val bodyStr = client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@runCatching null
                }
                if (!response.isSuccessful) {
                    error("خطا در ارتباط با گیت‌هاب (کد ${response.code})")
                }
                response.body?.string().orEmpty()
            }
            if (bodyStr.isBlank()) return@runCatching null

            val json = JSONObject(bodyStr)
            val tagName = json.optString("tag_name", "").trim()
            val releaseName = json.optString("name", "").trim()
            val releaseBody = json.optString("body", "").trim()
            val assetsArray = json.optJSONArray("assets") ?: JSONArray()

            val apkAssets = mutableListOf<ReleaseApkAsset>()
            var versionJsonUrl: String? = null

            for (i in 0 until assetsArray.length()) {
                val obj = assetsArray.optJSONObject(i) ?: continue
                val name = obj.optString("name", "")
                val downloadUrl = obj.optString("browser_download_url", "")
                val size = obj.optLong("size", 0L)
                if (name.equals("version.json", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    versionJsonUrl = downloadUrl
                } else if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    apkAssets.add(
                        ReleaseApkAsset(
                            name = name,
                            downloadUrl = downloadUrl,
                            sizeBytes = size,
                            abi = detectAbiFromFileName(name)
                        )
                    )
                }
            }

            if (apkAssets.isEmpty()) return@runCatching null

            var remoteCode = parseBuildCode(releaseName)
            var remoteVersionName = tagName.removePrefix("v").ifBlank { "1.0.0" }
            var notes = releaseBody.ifBlank { "نسخه جدید گنجینه آماده نصب است." }

            // Fetch compact version.json manifest if attached to release for exact versionCode & notes
            if (versionJsonUrl != null) {
                runCatching {
                    val vReq = Request.Builder().url(versionJsonUrl).build()
                    client.newCall(vReq).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val vJson = JSONObject(resp.body?.string().orEmpty())
                            val vc = vJson.optInt("versionCode", 0)
                            if (vc > 0) remoteCode = vc
                            val vn = vJson.optString("versionName", "")
                            if (vn.isNotBlank()) remoteVersionName = vn
                            val vnNotes = vJson.optString("notes", "")
                            if (vnNotes.isNotBlank()) notes = vnNotes
                        }
                    }
                }
            }

            val isNewer = isNewerVersion(
                remoteCode = remoteCode,
                remoteVersionName = remoteVersionName,
                currentCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME
            )
            if (!isNewer) return@runCatching null

            val bestAsset = selectBestApkForDevice(apkAssets, Build.SUPPORTED_ABIS ?: emptyArray())
                ?: return@runCatching null
            val universalSize = apkAssets.firstOrNull { it.abi == "universal" }?.sizeBytes

            AppUpdateInfo(
                versionCode = remoteCode.coerceAtLeast(BuildConfig.VERSION_CODE + 1),
                versionName = remoteVersionName,
                tagName = tagName.ifBlank { "v$remoteVersionName" },
                notes = notes,
                selectedAsset = bestAsset,
                universalSizeBytes = universalSize
            )
        }
    }

    private fun cleanupOldUpdates() {
        runCatching {
            val dir = File(context.cacheDir, "updates")
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    companion object {
        fun normalizeRepoSlug(raw: String): String =
            raw.trim()
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .trim('/')

        fun detectAbiFromFileName(name: String): String {
            val lower = name.lowercase()
            return when {
                lower.contains("arm64-v8a") || lower.contains("arm64") -> "arm64-v8a"
                lower.contains("armeabi-v7a") || lower.contains("armeabi") -> "armeabi-v7a"
                lower.contains("x86_64") -> "x86_64"
                else -> "universal"
            }
        }

        fun selectBestApkForDevice(
            assets: List<ReleaseApkAsset>,
            supportedAbis: Array<String>
        ): ReleaseApkAsset? {
            if (assets.isEmpty()) return null
            for (abi in supportedAbis) {
                val match = assets.filter { it.abi.equals(abi, ignoreCase = true) }
                    .minByOrNull { it.sizeBytes }
                if (match != null) return match
            }
            val universal = assets.filter { it.abi == "universal" }.minByOrNull { it.sizeBytes }
            return universal ?: assets.minByOrNull { it.sizeBytes }
        }

        fun parseBuildCode(releaseName: String): Int {
            val match = Regex("""Build\s*(\d+)""", RegexOption.IGNORE_CASE).find(releaseName)
            return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        }

        fun isNewerVersion(
            remoteCode: Int,
            remoteVersionName: String,
            currentCode: Int,
            currentVersionName: String
        ): Boolean {
            if (remoteCode > 0 && currentCode > 0 && remoteCode != currentCode) {
                return remoteCode > currentCode
            }
            return compareSemVer(remoteVersionName, currentVersionName) > 0
        }

        fun compareSemVer(a: String, b: String): Int {
            val aParts = a.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
            val bParts = b.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
            val maxLen = maxOf(aParts.size, bParts.size)
            for (i in 0 until maxLen) {
                val av = aParts.getOrElse(i) { 0 }
                val bv = bParts.getOrElse(i) { 0 }
                if (av != bv) return av.compareTo(bv)
            }
            return 0
        }

        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "نامشخص"
            val mb = bytes.toDouble() / (1024.0 * 1024.0)
            return if (mb >= 1.0) {
                String.format("%.1f مگابایت", mb)
            } else {
                val kb = bytes.toDouble() / 1024.0
                String.format("%.0f کیلوبایت", kb)
            }
        }
    }
}
