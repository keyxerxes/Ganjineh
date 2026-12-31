package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.FaalHistoryEntity
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.PoemDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FaalUiState(
    val intention: String = "",
    val currentPoem: PoemDetail? = null,
    val isOfflineResult: Boolean = false,
    val isRandomMode: Boolean = false,
    val isLoading: Boolean = false,
    val showResultSheet: Boolean = false,
    val errorMessage: String? = null,
    val history: List<FaalHistoryEntity> = emptyList()
)

class FaalViewModel(
    private val repository: GanjoorRepository
) : ViewModel() {

    private val intention = MutableStateFlow("")
    private val currentPoem = MutableStateFlow<PoemDetail?>(null)
    private val isOfflineResult = MutableStateFlow(false)
    private val isRandomMode = MutableStateFlow(false)
    private val isLoading = MutableStateFlow(false)
    private val showResultSheet = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FaalUiState> = combine(
        intention,
        currentPoem,
        isOfflineResult,
        isRandomMode,
        isLoading,
        showResultSheet,
        errorMessage,
        repository.observeFaalHistory()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        FaalUiState(
            intention = values[0] as String,
            currentPoem = values[1] as PoemDetail?,
            isOfflineResult = values[2] as Boolean,
            isRandomMode = values[3] as Boolean,
            isLoading = values[4] as Boolean,
            showResultSheet = values[5] as Boolean,
            errorMessage = values[6] as String?,
            history = values[7] as List<FaalHistoryEntity>
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FaalUiState()
    )

    fun setIntention(text: String) {
        intention.value = text
    }

    fun openResultSheet() {
        if (currentPoem.value != null) {
            showResultSheet.value = true
        }
    }

    fun dismissResultSheet() {
        showResultSheet.value = false
    }

    fun takeHafezFaal() {
        viewModelScope.launch {
            isLoading.value = true
            isRandomMode.value = false
            errorMessage.value = null
            repository.takeHafezFaal(intention.value.trim())
                .onSuccess { (poem, offline) ->
                    currentPoem.value = poem
                    isOfflineResult.value = offline
                    showResultSheet.value = true
                }
                .onFailure { err ->
                    errorMessage.value = err.localizedMessage ?: "امکان گرفتن فال وجود ندارد"
                }
            isLoading.value = false
        }
    }

    fun takeRandomPoem(poetId: Int = 0) {
        viewModelScope.launch {
            isLoading.value = true
            isRandomMode.value = true
            errorMessage.value = null
            repository.takeRandomPoem(poetId)
                .onSuccess { (poem, offline) ->
                    currentPoem.value = poem
                    isOfflineResult.value = offline
                    showResultSheet.value = true
                }
                .onFailure { err ->
                    errorMessage.value = err.localizedMessage ?: "شعر تصادفی دریافت نشد"
                }
            isLoading.value = false
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FaalViewModel(container.repository) as T
                }
            }
    }
}
