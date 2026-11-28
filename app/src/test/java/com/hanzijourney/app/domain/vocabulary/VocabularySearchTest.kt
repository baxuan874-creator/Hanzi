package com.hanzijourney.app.domain.vocabulary

import com.hanzijourney.app.data.content.VocabularyDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private fun v(id: String, hanzi: String, pinyin: String, meaning: String) = VocabularyDto(
    id = id, curriculumId = "c", levelId = "l", hanzi = hanzi, pinyin = pinyin, meaningVi = meaning,
    sourceRef = "s", licenseRef = "r", reviewStatus = "approved"
)

class VocabularySearchTest {
    private val words = listOf(
        v("1", "你好", "nǐ hǎo", "xin chào"),
        v("2", "谢谢", "xièxie", "cảm ơn"),
        v("3", "再见", "zàijiàn", "tạm biệt"),
        v("4", "对不起", "duìbuqǐ", "xin lỗi"),
        v("5", "您好", "nín hǎo", "xin chào (lịch sự)"),
        v("6", "你", "nǐ", "bạn")
    )

    private fun ids(q: String) = VocabularySearch.search(words, q).map { it.id }

    @Test fun blankQueryReturnsEverything() {
        assertEquals(words, VocabularySearch.search(words, ""))
        assertEquals(words, VocabularySearch.search(words, "   "))
    }

    @Test fun normalizeDropsAccentsSpacesAndDigits() {
        assertEquals("nihao", VocabularySearch.normalize("nǐ hǎo"))
        assertEquals("nihao", VocabularySearch.normalize("ni3 hao3"))
        assertEquals("xinchao", VocabularySearch.normalize("Xin chào"))
        assertEquals("dai", VocabularySearch.normalize("đài"))
        assertEquals("lu", VocabularySearch.normalize("lǚ"))
    }

    @Test fun pinyinMatchesWithOrWithoutTones() {
        assertEquals(setOf("1", "5"), ids("hao").toSet())
        assertTrue("1" in ids("ni hao"))
        assertTrue("1" in ids("ni3hao3"))
        assertTrue("1" in ids("nǐ hǎo"))
        assertEquals(listOf("2"), ids("xiexie"))
    }

    @Test fun vietnameseMatchesWithOrWithoutAccents() {
        assertEquals(listOf("3"), ids("tam biet"))
        assertEquals(listOf("2"), ids("cam on"))
        assertEquals(listOf("2"), ids("cảm ơn"))
        assertEquals(setOf("1", "5", "4"), ids("xin").toSet())
    }

    @Test fun hanziSearchMatchesOnlyHanzi() {
        assertEquals(listOf("6", "1"), ids("你")) // exact first, then the word that starts with it
        assertEquals(listOf("5"), ids("您"))
        assertEquals(listOf("3"), ids("再见"))
        assertTrue(ids("好").size == 2) // contained in 你好 and 您好
    }

    @Test fun exactMatchesComeFirst() {
        assertEquals("6", ids("ni").first())            // pinyin "nǐ" exactly, before nǐ hǎo / nín hǎo
        assertEquals(listOf("1", "5"), ids("xin chao"))  // exact meaning before the longer one
    }

    @Test fun noMatchGivesEmptyList() {
        assertTrue(ids("zzzz").isEmpty())
        assertTrue(ids("123").isEmpty())
    }
}
