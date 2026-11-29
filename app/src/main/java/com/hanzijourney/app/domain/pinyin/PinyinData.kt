package com.hanzijourney.app.domain.pinyin

/** Một âm tiết với 4 thanh, viết sẵn (thanh 1..4 theo thứ tự). Soạn tay, cần người biết tiếng Trung rà soát. */
data class ToneSet(val base: String, val forms: List<String>)

/** Âm tiết kèm thanh mẫu và thanh mẫu dễ nhầm với nó. */
data class InitialItem(val syllable: String, val initial: String, val rival: String)

object PinyinData {
    val toneSets: List<ToneSet> = listOf(
        ToneSet("ma", listOf("mā", "má", "mǎ", "mà")),
        ToneSet("ba", listOf("bā", "bá", "bǎ", "bà")),
        ToneSet("shu", listOf("shū", "shú", "shǔ", "shù")),
        ToneSet("yi", listOf("yī", "yí", "yǐ", "yì")),
        ToneSet("mai", listOf("māi", "mái", "mǎi", "mài")),
        ToneSet("wen", listOf("wēn", "wén", "wěn", "wèn")),
        ToneSet("tang", listOf("tāng", "táng", "tǎng", "tàng")),
        ToneSet("li", listOf("lī", "lí", "lǐ", "lì"))
    )

    val initials: List<InitialItem> = listOf(
        InitialItem("bā", "b", "p"), InitialItem("pā", "p", "b"),
        InitialItem("dā", "d", "t"), InitialItem("tā", "t", "d"),
        InitialItem("gē", "g", "k"), InitialItem("kē", "k", "g"),
        InitialItem("jī", "j", "q"), InitialItem("qī", "q", "j"),
        InitialItem("zhī", "zh", "ch"), InitialItem("chī", "ch", "zh"),
        InitialItem("zī", "z", "c"), InitialItem("cī", "c", "z"),
        InitialItem("shī", "sh", "s"), InitialItem("sī", "s", "sh")
    )
}
