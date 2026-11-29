package com.hanzijourney.app.domain.pinyin

import kotlin.random.Random

enum class PinyinQuestionType { TONE_NUMBER, PICK_FORM, INITIAL }

data class PinyinQuestion(
    val id: String,
    val type: PinyinQuestionType,
    /** TONE_NUMBER / INITIAL: âm tiết hiển thị. PICK_FORM: âm tiết gốc không dấu. */
    val syllable: String,
    /** Chỉ dùng cho PICK_FORM: thanh cần chọn (1..4). */
    val tone: Int?,
    val options: List<String>,
    val answer: String,
    val explanationVi: String
)

object PinyinQuestions {
    fun generate(count: Int, random: Random = Random.Default): List<PinyinQuestion> {
        val pool = mutableListOf<PinyinQuestion>()
        for (set in PinyinData.toneSets) for (t in 1..4) {
            val form = set.forms[t - 1]
            pool += PinyinQuestion(
                id = "tone_${set.base}_$t",
                type = PinyinQuestionType.TONE_NUMBER,
                syllable = form,
                tone = null,
                options = (1..4).map { PinyinTones.toneLabel(it) },
                answer = PinyinTones.toneLabel(t),
                explanationVi = "$form mang ${PinyinTones.toneLabel(t)}."
            )
            pool += PinyinQuestion(
                id = "form_${set.base}_$t",
                type = PinyinQuestionType.PICK_FORM,
                syllable = set.base,
                tone = t,
                options = set.forms.shuffled(random),
                answer = form,
                explanationVi = "${set.base} với ${PinyinTones.toneLabel(t)} viết là $form."
            )
        }
        for (item in PinyinData.initials) {
            pool += PinyinQuestion(
                id = "init_${item.syllable}",
                type = PinyinQuestionType.INITIAL,
                syllable = item.syllable,
                tone = null,
                options = listOf(item.initial, item.rival).shuffled(random),
                answer = item.initial,
                explanationVi = "${item.syllable} bắt đầu bằng \"${item.initial}\", không phải \"${item.rival}\"."
            )
        }
        // Xen kẽ các dạng: lấy lần lượt từng dạng, mỗi dạng chọn ngẫu nhiên, không lặp id.
        val byType = PinyinQuestionType.entries.associateWith { type -> pool.filter { it.type == type }.shuffled(random).toMutableList() }
        val result = mutableListOf<PinyinQuestion>()
        var i = 0
        while (result.size < count && byType.values.any { it.isNotEmpty() }) {
            val type = PinyinQuestionType.entries[i % PinyinQuestionType.entries.size]
            byType.getValue(type).removeFirstOrNull()?.let { result += it }
            i++
        }
        return result
    }
}

/** Trạng thái một lượt luyện Pinyin; bất biến, mỗi thao tác trả về bản mới. */
data class PinyinSession(
    val questions: List<PinyinQuestion>,
    val index: Int = 0,
    val selected: String? = null,
    val correctCount: Int = 0,
    val wrongIds: List<String> = emptyList()
) {
    val finished: Boolean get() = index >= questions.size
    val current: PinyinQuestion? get() = questions.getOrNull(index)
    val answered: Boolean get() = selected != null
    val lastCorrect: Boolean get() = selected != null && selected == current?.answer

    fun select(option: String): PinyinSession {
        val q = current ?: return this
        if (answered || option !in q.options) return this
        return if (option == q.answer) copy(selected = option, correctCount = correctCount + 1)
        else copy(selected = option, wrongIds = wrongIds + q.id)
    }

    fun next(): PinyinSession = if (answered) copy(index = index + 1, selected = null) else this
}
