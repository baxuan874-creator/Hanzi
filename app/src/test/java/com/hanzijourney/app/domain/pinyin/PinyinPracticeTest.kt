package com.hanzijourney.app.domain.pinyin

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinPracticeTest {
    @Test fun toneOfReadsMarks() {
        assertEquals(1, PinyinTones.toneOf("mā"))
        assertEquals(2, PinyinTones.toneOf("shú"))
        assertEquals(3, PinyinTones.toneOf("hǎo"))
        assertEquals(4, PinyinTones.toneOf("zhì"))
        assertEquals(0, PinyinTones.toneOf("ma"))
    }

    @Test fun stripToneRemovesMarks() {
        assertEquals("ma", PinyinTones.stripTone("mǎ"))
        assertEquals("shu", PinyinTones.stripTone("shù"))
        assertEquals("tang", PinyinTones.stripTone("táng"))
    }

    @Test fun toneSetsAreConsistent() {
        for (set in PinyinData.toneSets) {
            assertEquals(4, set.forms.size)
            set.forms.forEachIndexed { i, form ->
                assertEquals("${set.base} thanh ${i + 1}", i + 1, PinyinTones.toneOf(form))
                assertEquals(set.base, PinyinTones.stripTone(form))
            }
            assertEquals(4, set.forms.toSet().size)
        }
    }

    @Test fun initialItemsAreConsistent() {
        for (item in PinyinData.initials) {
            assertTrue(item.syllable, PinyinTones.stripTone(item.syllable).startsWith(item.initial))
            assertTrue(item.syllable, item.initial != item.rival)
        }
    }

    @Test fun generateGivesUniqueIdsAndValidAnswers() {
        val qs = PinyinQuestions.generate(10, Random(7))
        assertEquals(10, qs.size)
        assertEquals(10, qs.map { it.id }.toSet().size)
        qs.forEach { assertTrue(it.id, it.answer in it.options) }
        assertEquals(PinyinQuestionType.entries.toSet(), qs.map { it.type }.toSet())
    }

    @Test fun sessionScoresAndAdvances() {
        val qs = PinyinQuestions.generate(2, Random(1))
        var s = PinyinSession(qs)
        s = s.select(qs[0].answer)
        assertTrue(s.answered && s.lastCorrect)
        assertEquals(1, s.correctCount)
        s = s.select("x") // đã trả lời: bỏ qua
        assertEquals(1, s.correctCount)
        s = s.next()
        val wrong = qs[1].options.first { it != qs[1].answer }
        s = s.select(wrong)
        assertFalse(s.lastCorrect)
        assertEquals(listOf(qs[1].id), s.wrongIds)
        s = s.next()
        assertTrue(s.finished)
        assertEquals(1, s.correctCount)
    }

    @Test fun nextIgnoredBeforeAnswer() {
        val s = PinyinSession(PinyinQuestions.generate(3, Random(2)))
        assertEquals(0, s.next().index)
    }
}
