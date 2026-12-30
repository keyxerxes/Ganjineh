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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val favorites: List<FavoriteEntity> = emptyList(),
    val downloadedPoets: List<Poet> = emptyList(),
    val totalDownloadedPoems: Int = 0,
    val activeDownloads: Map<String, DownloadTaskProgress> = emptyMap()
)

class DownloadsAndFavoritesViewModel(
    private val repository: GanjoorRepository,
    private val downloadManager: OfflineDownloadManager
) : ViewModel() {

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeFavorites(),
        repository.observeDownloadedPoets(),
        repository.observeTotalDownloadedPoems(),
        downloadManager.activeDownloads
    ) { favs, poets, total, downloads ->
        LibraryUiState(
            favorites = favs,
            downloadedPoets = poets,
            totalDownloadedPoems = total,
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

    fun downloadPoet(poet: Poet) {
        downloadManager.downloadPoetAll(poet)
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
