package com.hanzijourney.app.domain.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechLanguageCheckTest {
    @Test fun availableCodesAreReady() {
        assertEquals(SpeechStatus.READY, SpeechLanguageCheck.fromSetLanguageResult(0))
        assertEquals(SpeechStatus.READY, SpeechLanguageCheck.fromSetLanguageResult(1))
        assertEquals(SpeechStatus.READY, SpeechLanguageCheck.fromSetLanguageResult(2))
    }

    @Test fun missingDataOrUnsupportedMeansNoChineseVoice() {
        assertEquals(SpeechStatus.NO_CHINESE_VOICE, SpeechLanguageCheck.fromSetLanguageResult(-1))
        assertEquals(SpeechStatus.NO_CHINESE_VOICE, SpeechLanguageCheck.fromSetLanguageResult(-2))
    }
}
