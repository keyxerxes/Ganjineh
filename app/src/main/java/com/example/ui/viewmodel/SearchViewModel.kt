package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.Poet
import com.example.domain.model.SearchMode
import com.example.domain.model.SearchResultItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val selectedPoet: Poet? = null,
    val poets: List<Poet> = emptyList(),
    val searchMode: SearchMode = SearchMode.AUTO,
    val results: List<SearchResultItem> = emptyList(),
    val usedOfflineFallback: Boolean = false,
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = false
)

class SearchViewModel(
    private val repository: GanjoorRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedPoet = MutableStateFlow<Poet?>(null)
    private val searchMode = MutableStateFlow(SearchMode.AUTO)
    private val results = MutableStateFlow<List<SearchResultItem>>(emptyList())
    private val usedOffline = MutableStateFlow(false)
    private val isSearching = MutableStateFlow(false)
    private val hasSearched = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val currentPage = MutableStateFlow(1)
    private val canLoadMore = MutableStateFlow(false)

    val uiState: StateFlow<SearchUiState> = combine(
        query,
        selectedPoet,
        repository.observePoets(),
        searchMode,
        results,
        usedOffline,
        isSearching,
        hasSearched,
        errorMessage,
        currentPage,
        canLoadMore
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        SearchUiState(
            query = values[0] as String,
            selectedPoet = values[1] as Poet?,
            poets = values[2] as List<Poet>,
            searchMode = values[3] as SearchMode,
            results = values[4] as List<SearchResultItem>,
            usedOfflineFallback = values[5] as Boolean,
            isSearching = values[6] as Boolean,
            hasSearched = values[7] as Boolean,
            errorMessage = values[8] as String?,
            currentPage = values[9] as Int,
            canLoadMore = values[10] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState()
    )

    fun setQuery(text: String) {
        query.value = text
    }

    fun selectPoet(poet: Poet?) {
        selectedPoet.value = poet
        if (hasSearched.value && query.value.isNotBlank()) {
            performSearch(resetPage = true)
        }
    }

    fun setSearchMode(mode: SearchMode) {
        searchMode.value = mode
        if (hasSearched.value && query.value.isNotBlank()) {
            performSearch(resetPage = true)
        }
    }

    fun performSearch(resetPage: Boolean = true) {
        val term = query.value.trim()
        if (term.isBlank()) return
        val targetPage = if (resetPage) 1 else currentPage.value + 1

        viewModelScope.launch {
            isSearching.value = true
            errorMessage.value = null
            if (resetPage) {
                hasSearched.value = true
            }
            repository.searchPoems(
                query = term,
                poetId = selectedPoet.value?.id ?: 0,
                mode = searchMode.value,
                page = targetPage
            ).onSuccess { (items, isOffline) ->
                usedOffline.value = isOffline
                currentPage.value = targetPage
                results.value = if (resetPage) items else (results.value + items).distinctBy { it.poemId }
                canLoadMore.value = !isOffline && items.size >= 25
            }.onFailure { err ->
                errorMessage.value = err.localizedMessage ?: "خطا در جستجو"
                if (resetPage) results.value = emptyList()
            }
            isSearching.value = false
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SearchViewModel(container.repository) as T
                }
            }
    }
}
