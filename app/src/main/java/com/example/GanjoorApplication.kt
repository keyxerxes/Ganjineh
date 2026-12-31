package com.example

import android.app.Application
import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.audio.RecitationAudioPlayer
import com.example.data.download.OfflineDownloadManager
import com.example.data.local.GanjoorDatabase
import com.example.data.local.PreferencesManager
import com.example.data.remote.NetworkModule
import com.example.data.repository.GanjoorRepository
import com.example.update.AppUpdateManager
import java.io.File

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: GanjoorDatabase by lazy { GanjoorDatabase.getInstance(appContext) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(appContext) }
    val repository: GanjoorRepository by lazy {
        GanjoorRepository(
            appContext = appContext,
            api = NetworkModule.apiService,
            dao = database.ganjoorDao()
        )
    }
    val downloadManager: OfflineDownloadManager by lazy {
        OfflineDownloadManager(
            appContext = appContext,
            database = database,
            api = NetworkModule.apiService,
            dao = database.ganjoorDao()
        )
    }
    val audioPlayer: RecitationAudioPlayer by lazy { RecitationAudioPlayer() }
    val updateManager: AppUpdateManager by lazy { AppUpdateManager(appContext) }
}

class GanjoorApplication : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(filesDir, "coil_cache"))
                    .maxSizeBytes(120L * 1024L * 1024L) // 120 MB persistent cache for poet avatars
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }

    override fun onTerminate() {
        super.onTerminate()
        container.audioPlayer.stop()
    }
}
