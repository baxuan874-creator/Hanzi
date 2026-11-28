package com.hanzijourney.app.ui.vocabulary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hanzijourney.app.HanziApp
import com.hanzijourney.app.data.content.ContentLoader
import com.hanzijourney.app.data.content.ContentRepository
import com.hanzijourney.app.data.content.VocabularyDto
import com.hanzijourney.app.data.progress.ProgressRepository
import com.hanzijourney.app.domain.vocabulary.VocabularySearch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class WordFilter { LEARNED, ALL, FAVORITES }

data class VocabularyRow(val vocab: VocabularyDto, val learned: Boolean, val favorite: Boolean)

data class VocabularyUiState(
    val loading: Boolean = true,
    val rows: List<VocabularyRow> = emptyList(),
    val query: String = "",
    val filter: WordFilter = WordFilter.LEARNED,
    val totalWords: Int = 0,
    val learnedWords: Int = 0
)

class VocabularyViewModel(
    progress: ProgressRepository,
    private val content: ContentRepository,
    private val loader: ContentLoader
) : ViewModel() {
    private val allWords = MutableStateFlow<List<VocabularyDto>?>(null)
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(WordFilter.LEARNED)

    val state: StateFlow<VocabularyUiState> = combine(
        allWords, progress.observeLearnedWordIds(), progress.observeFavoriteIds(), query, filter
    ) { words, learned, favorites, q, f ->
        if (words == null) {
            VocabularyUiState(loading = true, query = q, filter = f)
        } else {
            val base = when (f) {
                WordFilter.LEARNED -> words.filter { it.id in learned }
                WordFilter.ALL -> words
                WordFilter.FAVORITES -> words.filter { it.id in favorites }
            }
            VocabularyUiState(
                loading = false,
                rows = VocabularySearch.search(base, q).map { VocabularyRow(it, it.id in learned, it.id in favorites) },
                query = q,
                filter = f,
                totalWords = words.size,
                learnedWords = words.count { it.id in learned }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VocabularyUiState())

    init {
        viewModelScope.launch {
            allWords.value = try {
                loader.ensureLoaded()
                content.allVocabulary()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    fun setQuery(text: String) { query.value = text }
    fun setFilter(value: WordFilter) { filter.value = value }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HanziApp
                VocabularyViewModel(app.container.progressRepository, app.container.contentRepository, app.container.contentLoader)
            }
        }
    }
}
