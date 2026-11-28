package com.hanzijourney.app.ui.vocabulary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hanzijourney.app.data.content.ContentRepository
import com.hanzijourney.app.data.content.VocabularyDto
import com.hanzijourney.app.data.progress.ProgressRepository
import com.hanzijourney.app.domain.review.ReviewItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WordDetailUiState(
    val loading: Boolean = true,
    val vocab: VocabularyDto? = null,
    val learned: Boolean = false,
    val favorite: Boolean = false,
    val review: ReviewItem? = null
)

class WordDetailViewModel(
    private val wordId: String,
    private val progress: ProgressRepository,
    content: ContentRepository
) : ViewModel() {
    private val vocab = MutableStateFlow<VocabularyDto?>(null)
    private val loaded = MutableStateFlow(false)

    val state: StateFlow<WordDetailUiState> = combine(
        vocab, loaded, progress.observeLearnedWordIds(), progress.observeFavoriteIds(), progress.observeReviewItem(wordId)
    ) { word, isLoaded, learned, favorites, review ->
        WordDetailUiState(
            loading = !isLoaded,
            vocab = word,
            learned = wordId in learned,
            favorite = wordId in favorites,
            review = review
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WordDetailUiState())

    init {
        viewModelScope.launch {
            vocab.value = try { content.vocabulary(listOf(wordId)).firstOrNull() } catch (e: Exception) { null }
            loaded.value = true
        }
    }

    fun toggleFavorite() {
        val makeFavorite = !state.value.favorite
        viewModelScope.launch { progress.setFavorite(wordId, makeFavorite) }
    }

    companion object {
        fun factory(wordId: String, progress: ProgressRepository, content: ContentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = WordDetailViewModel(wordId, progress, content) as T
            }
    }
}
