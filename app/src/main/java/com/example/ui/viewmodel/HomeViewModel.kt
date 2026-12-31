package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.download.OfflineDownloadManager
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.DownloadTaskProgress
import com.example.domain.model.Poet
import com.example.domain.model.PoetFilterTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val allPoetsCount: Int = 0,
    val poets: List<Poet> = emptyList(),
    val downloadedPoets: List<Poet> = emptyList(),
    val outdatedPoets: List<Poet> = emptyList(),
    val totalDownloadedPoems: Int = 0,
    val filterQuery: String = "",
    val selectedTab: PoetFilterTab = PoetFilterTab.ALL,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isCheckingPoemUpdates: Boolean = false,
    val poemUpdateNotice: String? = null,
    val errorMessage: String? = null,
    val activeDownloads: Map<String, DownloadTaskProgress> = emptyMap()
)

private val FEATURED_POET_IDS = setOf(
    2,   // حافظ
    7,   // سعدی
    5,   // مولانا
    4,   // فردوسی
    3,   // خیام
    6,   // نظامی
    9,   // عطار
    22,  // صائب
    28,  // سهراب سپهری
    27,  // پروین اعتصامی
    10,  // وحشی
    12,  // رودکی
    11,  // سنایی
    35,  // شهریار
    41,  // فروغ فرخزاد
    29,  // نیما یوشیج
    30,  // احمد شاملو
    19,  // بیدل
    14,  // ناصر خسرو
    8    // خواجو
)

class HomeViewModel(
    private val repository: GanjoorRepository,
    private val downloadManager: OfflineDownloadManager
) : ViewModel() {

    private val filterQuery = MutableStateFlow("")
    private val selectedTab = MutableStateFlow(PoetFilterTab.ALL)
    private val isLoading = MutableStateFlow(true)
    private val isRefreshing = MutableStateFlow(false)
    private val isCheckingPoemUpdates = MutableStateFlow(false)
    private val poemUpdateNotice = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observePoets(),
        repository.observeDownloadedPoets(),
        repository.observeTotalDownloadedPoems(),
        filterQuery,
        selectedTab,
        isLoading,
        isRefreshing,
        isCheckingPoemUpdates,
        poemUpdateNotice,
        errorMessage,
        downloadManager.activeDownloads
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allPoets = values[0] as List<Poet>
        @Suppress("UNCHECKED_CAST")
        val downloaded = values[1] as List<Poet>
        val totalCount = values[2] as Int
        val query = values[3] as String
        val tab = values[4] as PoetFilterTab
        val loading = values[5] as Boolean
        val refreshing = values[6] as Boolean
        val checkingUpdates = values[7] as Boolean
        val updateNotice = values[8] as String?
        val error = values[9] as String?
        @Suppress("UNCHECKED_CAST")
        val downloads = values[10] as Map<String, DownloadTaskProgress>

        val outdated = downloaded.filter { it.hasPoemUpdate }

        val tabList = when (tab) {
            PoetFilterTab.ALL -> allPoets
            PoetFilterTab.FEATURED -> allPoets.filter {
                it.id in FEATURED_POET_IDS || it.name in FEATURED_NAMES
            }
            PoetFilterTab.COMPACT -> allPoets
                .filter { it.gdbSizeBytes in 1L..1_048_576L }
                .sortedBy { it.gdbSizeBytes }
            PoetFilterTab.OFFLINE -> downloaded
            PoetFilterTab.UPDATES -> outdated
        }

        val filtered = if (query.isBlank()) {
            tabList
        } else {
            val q = query.trim()
            tabList.filter {
                it.name.contains(q) || (it.nickname?.contains(q) == true)
            }
        }

        HomeUiState(
            allPoetsCount = allPoets.size,
            poets = filtered,
            downloadedPoets = downloaded,
            outdatedPoets = outdated,
            totalDownloadedPoems = totalCount,
            filterQuery = query,
            selectedTab = tab,
            isLoading = loading && allPoets.isEmpty(),
            isRefreshing = refreshing,
            isCheckingPoemUpdates = checkingUpdates,
            poemUpdateNotice = updateNotice,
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

    fun checkPoemUpdates() {
        if (isCheckingPoemUpdates.value) return
        viewModelScope.launch {
            isCheckingPoemUpdates.value = true
            poemUpdateNotice.value = null
            repository.refreshGdbCatalogOnly()
                .onSuccess { count ->
                    poemUpdateNotice.value = if (count > 0) {
                        "$count دیوان دارای ویرایش تازه در گنجور هستند."
                    } else {
                        "همه دیوان‌های دانلودشده شما به‌روز هستند."
                    }
                }
                .onFailure {
                    poemUpdateNotice.value = "بررسی بروزرسانی اشعار ناموفق بود؛ اتصال اینترنت را چک کنید."
                }
            isCheckingPoemUpdates.value = false
        }
    }

    fun clearPoemUpdateNotice() {
        poemUpdateNotice.value = null
    }

    fun setFilterQuery(query: String) {
        filterQuery.value = query
    }

    fun selectTab(tab: PoetFilterTab) {
        selectedTab.value = tab
    }

    fun downloadPoet(poet: Poet, forceRefresh: Boolean = false) {
        downloadManager.downloadPoetAll(poet, forceRefresh = forceRefresh)
    }

    fun updateAllOutdated() {
        downloadManager.updateAllOutdatedPoets(uiState.value.downloadedPoets)
    }

    fun cancelDownload(key: String) {
        downloadManager.cancelDownload(key)
    }

    fun dismissDownload(key: String) {
        downloadManager.dismissDownloadBanner(key)
    }

    companion object {
        private val FEATURED_NAMES = setOf(
            "حافظ", "سعدی", "مولانا", "فردوسی", "خیام", "نظامی",
            "عطار", "صائب", "سهراب سپهری", "پروین اعتصامی", "شهریار",
            "فروغ فرخزاد", "نیما یوشیج", "رودکی", "وحشی بافقی", "سنایی"
        )

        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(container.repository, container.downloadManager) as T
                }
            }
    }
}
