package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.PreferencesManager
import com.example.data.local.ReaderSettings
import com.example.domain.model.DownloadTaskProgress
import com.example.ui.theme.ReadingTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val preferencesManager: PreferencesManager,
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

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(container.preferencesManager, container) as T
                }
            }
    }
}
