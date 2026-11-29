package com.hanzijourney.app.ui.writing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hanzijourney.app.data.content.ContentRepository
import com.hanzijourney.app.domain.writing.WritingBoard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WritingUiState(
    val loading: Boolean = true,
    val missing: Boolean = false,
    val chars: List<String> = emptyList(),
    val index: Int = 0,
    val boards: List<WritingBoard> = emptyList(),
    val showGuide: Boolean = true
) {
    val currentChar: String get() = chars.getOrNull(index).orEmpty()
    val board: WritingBoard get() = boards.getOrNull(index) ?: WritingBoard()
}

class WritingViewModel(wordId: String, content: ContentRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(WritingUiState())
    val state: StateFlow<WritingUiState> = mutableState

    init {
        viewModelScope.launch {
            val hanzi = try { content.vocabulary(listOf(wordId)).firstOrNull()?.hanzi } catch (e: Exception) { null }
            val chars = hanzi.orEmpty().codePoints().toArray()
                .map { String(Character.toChars(it)) }
                .filter { it.isNotBlank() }
            mutableState.value = WritingUiState(
                loading = false,
                missing = chars.isEmpty(),
                chars = chars,
                boards = List(chars.size) { WritingBoard() }
            )
        }
    }

    fun update(change: (WritingBoard) -> WritingBoard) = mutableState.update { s ->
        if (s.index !in s.boards.indices) s
        else s.copy(boards = s.boards.toMutableList().also { it[s.index] = change(it[s.index]) })
    }

    fun toggleGuide() = mutableState.update { it.copy(showGuide = !it.showGuide) }
    fun goTo(newIndex: Int) = mutableState.update { if (newIndex in it.chars.indices) it.copy(index = newIndex) else it }

    companion object {
        fun factory(wordId: String, content: ContentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = WritingViewModel(wordId, content) as T
            }
    }
}
