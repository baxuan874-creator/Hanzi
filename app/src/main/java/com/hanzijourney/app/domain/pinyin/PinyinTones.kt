package com.hanzijourney.app.domain.pinyin

object PinyinTones {
    private val marks = mapOf(
        1 to "āēīōūǖ", 2 to "áéíóúǘ", 3 to "ǎěǐǒǔǚ", 4 to "àèìòùǜ"
    )
    private val plain = "aeiouü"

    /** Số thanh (1..4) theo dấu trên âm tiết; 0 nếu không có dấu (thanh nhẹ hoặc chưa đánh dấu). */
    fun toneOf(syllable: String): Int {
        for (ch in syllable) for ((tone, set) in marks) if (ch in set) return tone
        return 0
    }

    /** Bỏ dấu thanh, giữ chữ cái gốc. */
    fun stripTone(syllable: String): String = buildString {
        for (ch in syllable) {
            val replaced = marks.values.firstNotNullOfOrNull { set -> set.indexOf(ch).takeIf { it >= 0 }?.let { plain[it] } }
            append(replaced ?: ch)
        }
    }

    fun toneLabel(tone: Int): String = when (tone) {
        1 -> "Thanh 1 (ˉ)"
        2 -> "Thanh 2 (ˊ)"
        3 -> "Thanh 3 (ˇ)"
        4 -> "Thanh 4 (ˋ)"
        else -> "Thanh nhẹ"
    }
}
