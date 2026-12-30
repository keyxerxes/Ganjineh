package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.download.OfflineDownloadManager
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.DownloadTaskProgress
import com.example.domain.model.Poet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val poets: List<Poet> = emptyList(),
    val downloadedPoets: List<Poet> = emptyList(),
    val totalDownloadedPoems: Int = 0,
    val filterQuery: String = "",
    val showDownloadedOnly: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val activeDownloads: Map<String, DownloadTaskProgress> = emptyMap()
)

class HomeViewModel(
    private val repository: GanjoorRepository,
    private val downloadManager: OfflineDownloadManager
) : ViewModel() {

    private val filterQuery = MutableStateFlow("")
    private val showDownloadedOnly = MutableStateFlow(false)
    private val isLoading = MutableStateFlow(true)
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observePoets(),
        repository.observeDownloadedPoets(),
        repository.observeTotalDownloadedPoems(),
        filterQuery,
        showDownloadedOnly,
        isLoading,
        isRefreshing,
        errorMessage,
        downloadManager.activeDownloads
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allPoets = values[0] as List<Poet>
        @Suppress("UNCHECKED_CAST")
        val downloaded = values[1] as List<Poet>
        val totalCount = values[2] as Int
        val query = values[3] as String
        val onlyOffline = values[4] as Boolean
        val loading = values[5] as Boolean
        val refreshing = values[6] as Boolean
        val error = values[7] as String?
        @Suppress("UNCHECKED_CAST")
        val downloads = values[8] as Map<String, DownloadTaskProgress>

        val baseList = if (onlyOffline) downloaded else allPoets
        val filtered = if (query.isBlank()) {
            baseList
        } else {
            val q = query.trim()
            baseList.filter {
                it.name.contains(q) || (it.nickname?.contains(q) == true)
            }
        }

        HomeUiState(
            poets = filtered,
            downloadedPoets = downloaded,
            totalDownloadedPoems = totalCount,
            filterQuery = query,
            showDownloadedOnly = onlyOffline,
            isLoading = loading && allPoets.isEmpty(),
            isRefreshing = refreshing,
            errorMessage = if (allPoets.isEmpty()) error else null,
            activeDownloads = downloads
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    init {
        refreshPoets(initial = true)
    }

    fun refreshPoets(initial: Boolean = false) {
        viewModelScope.launch {
            if (initial) isLoading.value = true else isRefreshing.value = true
            errorMessage.value = null
            repository.refreshPoets().onFailure { err ->
                errorMessage.value = err.localizedMessage ?: "خطا در اتصال به گنجور"
            }
            isLoading.value = false
            isRefreshing.value = false
        }
    }

    fun setFilterQuery(query: String) {
        filterQuery.value = query
    }

    fun setShowDownloadedOnly(onlyOffline: Boolean) {
        showDownloadedOnly.value = onlyOffline
    }

    fun downloadPoet(poet: Poet) {
        downloadManager.downloadPoetAll(poet)
    }

    fun cancelDownload(key: String) {
        downloadManager.cancelDownload(key)
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(container.repository, container.downloadManager) as T
                }
            }
    }
}
