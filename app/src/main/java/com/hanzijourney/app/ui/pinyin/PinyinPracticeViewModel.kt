package com.hanzijourney.app.ui.pinyin

import androidx.lifecycle.ViewModel
import com.hanzijourney.app.domain.pinyin.PinyinQuestions
import com.hanzijourney.app.domain.pinyin.PinyinSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PinyinPracticeViewModel : ViewModel() {
    private val mutableSession = MutableStateFlow(newSession())
    val session: StateFlow<PinyinSession> = mutableSession

    fun select(option: String) { mutableSession.value = mutableSession.value.select(option) }
    fun next() { mutableSession.value = mutableSession.value.next() }
    fun restart() { mutableSession.value = newSession() }

    private fun newSession() = PinyinSession(PinyinQuestions.generate(QUESTION_COUNT))

    companion object { const val QUESTION_COUNT = 10 }
}
