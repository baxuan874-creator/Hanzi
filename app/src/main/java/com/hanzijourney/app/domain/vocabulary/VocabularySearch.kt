package com.hanzijourney.app.domain.vocabulary

import com.hanzijourney.app.data.content.VocabularyDto
import java.text.Normalizer

/**
 * Dictionary search over Hanzi, Pinyin and Vietnamese meaning.
 *
 * Pinyin and Vietnamese are compared without accents, spaces, punctuation and tone numbers, so "ni hao",
 * "ni3 hao3" and "nǐ hǎo" all find 你好, and "xin chao" finds "xin chào".
 */
object VocabularySearch {
    private val combiningMarks = Regex("\\p{Mn}+")

    /** Lower-case letters only: accents (including đ and ü), spaces, punctuation and digits are dropped. */
    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(combiningMarks, "")
            .replace('đ', 'd')
            .filter { it.isLetter() }

    private fun containsHan(text: String) = text.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }

    /** Words matching [query], best match first. A blank query returns [all] unchanged. */
    fun search(all: List<VocabularyDto>, query: String): List<VocabularyDto> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return all
        if (containsHan(trimmed)) {
            return all.mapNotNull { v ->
                val rank = when {
                    v.hanzi == trimmed -> 0
                    v.hanzi.startsWith(trimmed) -> 1
                    v.hanzi.contains(trimmed) -> 2
                    else -> null
                }
                rank?.let { it to v }
            }.sortedBy { it.first }.map { it.second }
        }
        val q = normalize(trimmed)
        if (q.isEmpty()) return emptyList()
        return all.mapNotNull { v ->
            val pinyin = normalize(v.pinyin)
            val meaning = normalize(v.meaningVi)
            val rank = when {
                pinyin == q -> 0
                meaning == q -> 1
                pinyin.startsWith(q) -> 2
                meaning.startsWith(q) -> 3
                pinyin.contains(q) -> 4
                meaning.contains(q) -> 5
                else -> null
            }
            rank?.let { it to v }
        }.sortedBy { it.first }.map { it.second }
    }
}
