package com.hanzijourney.app.data.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.hanzijourney.app.domain.audio.SpeechLanguageCheck
import com.hanzijourney.app.domain.audio.SpeechPlayer
import com.hanzijourney.app.domain.audio.SpeechStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/**
 * Giọng đọc dự phòng bằng Android TextToSpeech (PRD 5.9, 11). Không cam kết máy nào cũng có giọng tiếng Trung.
 * Khởi tạo lười: chỉ khi người dùng bấm nghe lần đầu. Gọi trên luồng chính.
 */
class TtsSpeechPlayer(context: Context) : SpeechPlayer {
    private val appContext = context.applicationContext
    private val mutableStatus = MutableStateFlow(SpeechStatus.CHECKING)
    override val status: StateFlow<SpeechStatus> = mutableStatus

    private var tts: TextToSpeech? = null
    private var started = false
    private var pendingText: String? = null

    override fun prepare() {
        if (started) return
        started = true
        try {
            tts = TextToSpeech(appContext) { code -> onInit(code) }
        } catch (e: Exception) {
            mutableStatus.value = SpeechStatus.ENGINE_UNAVAILABLE
        }
    }

    private fun onInit(code: Int) {
        val engine = tts
        if (code != TextToSpeech.SUCCESS || engine == null) {
            mutableStatus.value = SpeechStatus.ENGINE_UNAVAILABLE
            return
        }
        val languageResult = try {
            engine.setLanguage(Locale.SIMPLIFIED_CHINESE)
        } catch (e: Exception) {
            TextToSpeech.LANG_NOT_SUPPORTED
        }
        val result = SpeechLanguageCheck.fromSetLanguageResult(languageResult)
        mutableStatus.value = result
        if (result == SpeechStatus.READY) {
            engine.setSpeechRate(0.85f) // chậm hơn một chút cho người mới học
            pendingText?.let { speakNow(engine, it) }
        }
        pendingText = null
    }

    override fun speak(text: String) {
        if (text.isBlank()) return
        prepare()
        when (mutableStatus.value) {
            SpeechStatus.READY -> tts?.let { speakNow(it, text) }
            SpeechStatus.CHECKING -> pendingText = text // đọc ngay khi khởi tạo xong
            else -> Unit
        }
    }

    private fun speakNow(engine: TextToSpeech, text: String) {
        try {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "hanzi_utterance")
        } catch (e: Exception) {
            mutableStatus.value = SpeechStatus.ENGINE_UNAVAILABLE
        }
    }

    override fun stop() {
        pendingText = null
        try { tts?.stop() } catch (e: Exception) { /* bỏ qua */ }
    }
}
