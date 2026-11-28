package com.hanzijourney.app.domain.audio

/** Trạng thái giọng đọc tiếng Trung của máy (Android TextToSpeech). */
enum class SpeechStatus {
    /** Chưa khởi tạo hoặc đang kiểm tra. */
    CHECKING,

    /** Máy có giọng tiếng Trung, dùng được. */
    READY,

    /** Có bộ đọc nhưng thiếu giọng/dữ liệu tiếng Trung. */
    NO_CHINESE_VOICE,

    /** Không có bộ đọc (TTS) hoặc khởi tạo lỗi. */
    ENGINE_UNAVAILABLE
}

/** Quy tắc thuần (dễ test) đổi kết quả của TextToSpeech.setLanguage thành SpeechStatus. */
object SpeechLanguageCheck {
    // Hằng số của TextToSpeech: LANG_AVAILABLE=0, LANG_COUNTRY_AVAILABLE=1,
    // LANG_COUNTRY_VAR_AVAILABLE=2 (dùng được); LANG_MISSING_DATA=-1, LANG_NOT_SUPPORTED=-2 (không dùng được).
    fun fromSetLanguageResult(code: Int): SpeechStatus =
        if (code >= 0) SpeechStatus.READY else SpeechStatus.NO_CHINESE_VOICE
}

/** Cách phát âm duy nhất mà UI biết; triển khai thật nằm ở tầng data. */
interface SpeechPlayer {
    val status: kotlinx.coroutines.flow.StateFlow<SpeechStatus>

    /** Khởi tạo bộ đọc nếu chưa (gọi nhiều lần vẫn an toàn). */
    fun prepare()

    /** Đọc [text]. Nếu chưa dùng được thì không làm gì (UI hiện thông báo theo [status]). */
    fun speak(text: String)

    fun stop()
}
