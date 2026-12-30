package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.PreferencesManager
import com.example.data.local.ReaderSettings
import com.example.domain.model.DownloadTaskProgress
import com.example.ui.theme.ReadingTheme
import com.example.update.AppUpdateInfo
import com.example.update.AppUpdateManager
import com.example.update.UpdateUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(
    private val preferencesManager: PreferencesManager,
    private val updateManager: AppUpdateManager,
    container: AppContainer
) : ViewModel() {

    val readerSettings: StateFlow<ReaderSettings> = preferencesManager.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderSettings()
        )

    val activeDownloads: StateFlow<Map<String, DownloadTaskProgress>> =
        container.downloadManager.activeDownloads

    val updateState: StateFlow<UpdateUiState> = updateManager.state

    init {
        viewModelScope.launch {
            val settings = preferencesManager.settingsFlow.first()
            if (settings.autoCheckUpdates && settings.githubRepo.isNotBlank()) {
                updateManager.checkForUpdates(settings.githubRepo, silent = true)
            }
        }
    }

    fun setReadingTheme(theme: ReadingTheme) {
        viewModelScope.launch { preferencesManager.setReadingTheme(theme) }
    }

    fun setPoemFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesManager.setPoemFontSize(sizeSp) }
    }

    fun setClassicSerif(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setClassicSerif(enabled) }
    }

    fun setSideBySideCouplets(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setSideBySideCouplets(enabled) }
    }

    fun setShowCoupletNumbers(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setShowCoupletNumbers(enabled) }
    }

    fun setGithubRepo(repo: String) {
        viewModelScope.launch { preferencesManager.setGithubRepo(repo) }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setAutoCheckUpdates(enabled) }
    }

    fun checkForUpdatesManual(repoOverride: String? = null) {
        val repo = repoOverride?.trim()?.takeIf { it.isNotBlank() } ?: readerSettings.value.githubRepo
        if (!repoOverride.isNullOrBlank()) {
            setGithubRepo(repo)
        }
        updateManager.checkForUpdates(repo, silent = false)
    }

    fun startUpdateDownload(info: AppUpdateInfo) {
        updateManager.downloadAndPrepareInstall(info)
    }

    fun cancelUpdateDownload() {
        updateManager.cancelDownload()
    }

    fun installDownloadedUpdate(apkFile: File, info: AppUpdateInfo) {
        updateManager.installPreparedApk(apkFile, info)
    }

    fun dismissUpdateBanner(versionCode: Int) {
        viewModelScope.launch {
            preferencesManager.setDismissedUpdateVersionCode(versionCode)
        }
    }

    fun clearUpdateStatus() {
        updateManager.clearStatus()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(
                        container.preferencesManager,
                        container.updateManager,
                        container
                    ) as T
                }
            }
    }
}
