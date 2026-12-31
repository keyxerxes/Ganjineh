package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.download.OfflineDownloadManager
import com.example.data.local.FavoriteEntity
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.DownloadTaskProgress
import com.example.domain.model.Poet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val favorites: List<FavoriteEntity> = emptyList(),
    val downloadedPoets: List<Poet> = emptyList(),
    val outdatedPoets: List<Poet> = emptyList(),
    val totalDownloadedPoems: Int = 0,
    val totalPackageSizeBytes: Long = 0L,
    val isCheckingUpdates: Boolean = false,
    val updateCheckMessage: String? = null,
    val activeDownloads: Map<String, DownloadTaskProgress> = emptyMap()
)

class DownloadsAndFavoritesViewModel(
    private val repository: GanjoorRepository,
    private val downloadManager: OfflineDownloadManager
) : ViewModel() {

    private val isCheckingUpdates = MutableStateFlow(false)
    private val updateCheckMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeFavorites(),
        repository.observeDownloadedPoets(),
        repository.observeTotalDownloadedPoems(),
        downloadManager.activeDownloads,
        isCheckingUpdates,
        updateCheckMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val favs = values[0] as List<FavoriteEntity>
        @Suppress("UNCHECKED_CAST")
        val poets = values[1] as List<Poet>
        val total = values[2] as Int
        @Suppress("UNCHECKED_CAST")
        val downloads = values[3] as Map<String, DownloadTaskProgress>
        val checking = values[4] as Boolean
        val msg = values[5] as String?

        LibraryUiState(
            favorites = favs,
            downloadedPoets = poets,
            outdatedPoets = poets.filter { it.hasPoemUpdate },
            totalDownloadedPoems = total,
            totalPackageSizeBytes = poets.sumOf { it.gdbSizeBytes },
            isCheckingUpdates = checking,
            updateCheckMessage = msg,
            activeDownloads = downloads
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    fun removeFavorite(poemId: Int) {
        viewModelScope.launch { repository.removeFavorite(poemId) }
    }

    fun downloadPoet(poet: Poet, forceRefresh: Boolean = false) {
        downloadManager.downloadPoetAll(poet, forceRefresh = forceRefresh)
    }

    fun updateAllOutdated() {
        downloadManager.updateAllOutdatedPoets(uiState.value.downloadedPoets)
    }

    fun checkPoemUpdates() {
        if (isCheckingUpdates.value) return
        viewModelScope.launch {
            isCheckingUpdates.value = true
            updateCheckMessage.value = null
            repository.refreshGdbCatalogOnly()
                .onSuccess { count ->
                    updateCheckMessage.value = if (count > 0) {
                        "$count دیوان ویرایش تازه دارند و آماده‌ی بروزرسانی هستند."
                    } else {
                        "تمام اشعار آفلاین شما آخرین نسخه گنجور هستند."
                    }
                }
                .onFailure {
                    updateCheckMessage.value = "بررسی بروزرسانی ناموفق بود. اتصال اینترنت را بررسی کنید."
                }
            isCheckingUpdates.value = false
        }
    }

    fun clearUpdateMessage() {
        updateCheckMessage.value = null
    }

    fun deletePoetDownloads(poetId: Int) {
        viewModelScope.launch { downloadManager.deletePoetDownloads(poetId) }
    }

    fun cancelDownload(key: String) {
        downloadManager.cancelDownload(key)
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DownloadsAndFavoritesViewModel(container.repository, container.downloadManager) as T
                }
            }
    }
}
