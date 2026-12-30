package com.example

import android.app.Application
import android.content.Context
import com.example.audio.RecitationAudioPlayer
import com.example.data.download.OfflineDownloadManager
import com.example.data.local.GanjoorDatabase
import com.example.data.local.PreferencesManager
import com.example.data.remote.NetworkModule
import com.example.data.repository.GanjoorRepository
import com.example.update.AppUpdateManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: GanjoorDatabase by lazy { GanjoorDatabase.getInstance(appContext) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(appContext) }
    val repository: GanjoorRepository by lazy {
        GanjoorRepository(
            api = NetworkModule.apiService,
            dao = database.ganjoorDao()
        )
    }
    val downloadManager: OfflineDownloadManager by lazy {
        OfflineDownloadManager(
            api = NetworkModule.apiService,
            dao = database.ganjoorDao()
        )
    }
    val audioPlayer: RecitationAudioPlayer by lazy { RecitationAudioPlayer() }
    val updateManager: AppUpdateManager by lazy { AppUpdateManager(appContext) }
}

class GanjoorApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        container.audioPlayer.stop()
    }
}
