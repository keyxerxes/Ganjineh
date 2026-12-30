package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.AudioPlaybackState
import com.example.audio.RecitationAudioPlayer
import com.example.data.local.FavoriteEntity
import com.example.data.repository.GanjoorRepository
import com.example.domain.model.PoemDetail
import com.example.domain.model.RecitationTrack
import com.example.domain.model.SearchResultItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PoemContentState {
    data object Loading : PoemContentState
    data class Success(val poem: PoemDetail) : PoemContentState
    data class Error(val message: String) : PoemContentState
}

data class PoemScreenState(
    val content: PoemContentState = PoemContentState.Loading,
    val isFavorite: Boolean = false,
    val favoriteEntry: FavoriteEntity? = null,
    val audioState: AudioPlaybackState = AudioPlaybackState(),
    val similarPoems: List<SearchResultItem> = emptyList(),
    val isLoadingSimilar: Boolean = false
)

class PoemViewModel(
    private val repository: GanjoorRepository,
    private val audioPlayer: RecitationAudioPlayer
) : ViewModel() {

    private val currentPoemId = MutableStateFlow(0)
    private val contentState = MutableStateFlow<PoemContentState>(PoemContentState.Loading)
    private val similarPoems = MutableStateFlow<List<SearchResultItem>>(emptyList())
    private val isLoadingSimilar = MutableStateFlow(false)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val favoriteFlow = currentPoemId.flatMapLatest { id ->
        if (id > 0) repository.observeFavorite(id) else flowOf(null)
    }

    val uiState: StateFlow<PoemScreenState> = combine(
        contentState,
        favoriteFlow,
        audioPlayer.state,
        similarPoems,
        isLoadingSimilar
    ) { content, fav, audio, similar, loadingSim ->
        PoemScreenState(
            content = content,
            isFavorite = fav != null,
            favoriteEntry = fav,
            audioState = audio,
            similarPoems = similar,
            isLoadingSimilar = loadingSim
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PoemScreenState()
    )

    fun loadPoem(poemId: Int) {
        if (currentPoemId.value == poemId && contentState.value is PoemContentState.Success) return
        currentPoemId.value = poemId
        similarPoems.value = emptyList()
        viewModelScope.launch {
            contentState.value = PoemContentState.Loading
            repository.loadPoem(poemId)
                .onSuccess { detail ->
                    contentState.value = PoemContentState.Success(detail)
                }
                .onFailure { err ->
                    contentState.value = PoemContentState.Error(
                        err.localizedMessage ?: "امکان دریافت شعر وجود ندارد"
                    )
                }
        }
    }

    fun toggleFavorite() {
        val poem = (contentState.value as? PoemContentState.Success)?.poem ?: return
        val currentlyFav = uiState.value.isFavorite
        viewModelScope.launch {
            repository.toggleFavorite(poem, currentlyFav)
        }
    }

    fun savePersonalNote(note: String) {
        val poem = (contentState.value as? PoemContentState.Success)?.poem ?: return
        viewModelScope.launch {
            repository.saveFavoriteWithNote(poem, note)
        }
    }

    fun playRecitation(track: RecitationTrack) {
        val poemId = currentPoemId.value
        if (poemId > 0) {
            audioPlayer.playTrack(poemId, track)
        }
    }

    fun toggleAudioPlayPause() {
        audioPlayer.togglePlayPause()
    }

    fun seekAudioTo(ms: Long) {
        audioPlayer.seekTo(ms)
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    fun loadSimilarPoems() {
        val poem = (contentState.value as? PoemContentState.Success)?.poem ?: return
        val metre = poem.metre ?: return
        val rhyme = poem.rhymeLetters.orEmpty()
        if (similarPoems.value.isNotEmpty() || isLoadingSimilar.value) return
        viewModelScope.launch {
            isLoadingSimilar.value = true
            repository.loadSimilarPoems(metre, rhyme)
                .onSuccess { list ->
                    similarPoems.value = list.filter { it.poemId != poem.id }
                }
            isLoadingSimilar.value = false
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PoemViewModel(container.repository, container.audioPlayer) as T
                }
            }
    }
}
