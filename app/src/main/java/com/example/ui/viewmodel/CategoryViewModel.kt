package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.download.OfflineDownloadManager
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.CategoryPage
import com.example.domain.model.DownloadTaskProgress
import com.example.domain.model.Poet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CategoryContentState {
    data object Loading : CategoryContentState
    data class Success(val page: CategoryPage) : CategoryContentState
    data class Error(val message: String) : CategoryContentState
}

data class CategoryScreenState(
    val content: CategoryContentState = CategoryContentState.Loading,
    val activeDownloads: Map<String, DownloadTaskProgress> = emptyMap(),
    val filterText: String = ""
)

class CategoryViewModel(
    private val repository: GanjoorRepository,
    private val downloadManager: OfflineDownloadManager
) : ViewModel() {

    private val contentState = MutableStateFlow<CategoryContentState>(CategoryContentState.Loading)
    private val filterText = MutableStateFlow("")

    val uiState: StateFlow<CategoryScreenState> = combine(
        contentState,
        downloadManager.activeDownloads,
        filterText
    ) { content, downloads, filter ->
        CategoryScreenState(
            content = content,
            activeDownloads = downloads,
            filterText = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CategoryScreenState()
    )

    fun loadPoetRoot(poetId: Int) {
        viewModelScope.launch {
            contentState.value = CategoryContentState.Loading
            repository.loadPoetCategory(poetId)
                .onSuccess { contentState.value = CategoryContentState.Success(it) }
                .onFailure {
                    contentState.value = CategoryContentState.Error(
                        it.localizedMessage ?: "امکان بارگذاری آثار شاعر وجود ندارد"
                    )
                }
        }
    }

    fun loadCategory(catId: Int, poetIdHint: Int? = null) {
        viewModelScope.launch {
            contentState.value = CategoryContentState.Loading
            repository.loadCategory(catId, poetIdHint)
                .onSuccess { contentState.value = CategoryContentState.Success(it) }
                .onFailure {
                    contentState.value = CategoryContentState.Error(
                        it.localizedMessage ?: "امکان بارگذاری بخش وجود ندارد"
                    )
                }
        }
    }

    fun setFilterText(text: String) {
        filterText.value = text
    }

    fun downloadFullPoet(poet: Poet) {
        downloadManager.downloadPoetAll(poet)
    }

    fun downloadCategory(poetId: Int, poetName: String, catId: Int, catTitle: String) {
        downloadManager.downloadCategory(poetId, poetName, catId, catTitle)
    }

    fun cancelDownload(key: String) {
        downloadManager.cancelDownload(key)
    }

    fun deleteCategoryOffline(catId: Int, poetId: Int) {
        viewModelScope.launch {
            downloadManager.deleteCategoryDownloads(catId, poetId)
            loadCategory(catId, poetId)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CategoryViewModel(container.repository, container.downloadManager) as T
                }
            }
    }
}
