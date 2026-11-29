package com.hanzijourney.app.domain.writing

/** Điểm trên bảng viết, toạ độ chuẩn hoá 0..1 theo kích thước bảng (không phụ thuộc xoay màn hình). */
data class StrokePoint(val x: Float, val y: Float)

/**
 * Bảng viết tự do cho một chữ. Chỉ lưu nét người dùng vẽ; app KHÔNG chấm đúng/sai và không biết thứ tự nét chuẩn
 * (chưa có dữ liệu nét đã duyệt giấy phép).
 */
data class WritingBoard(
    val strokes: List<List<StrokePoint>> = emptyList(),
    val active: List<StrokePoint> = emptyList()
) {
    val strokeCount: Int get() = strokes.size
    val isEmpty: Boolean get() = strokes.isEmpty() && active.isEmpty()

    fun start(p: StrokePoint): WritingBoard = copy(active = listOf(p))

    fun move(p: StrokePoint): WritingBoard = if (active.isEmpty()) this else copy(active = active + p)

    fun end(): WritingBoard = if (active.isEmpty()) this else copy(strokes = strokes + listOf(active), active = emptyList())

    /** Xoá nét cuối (hoặc huỷ nét đang vẽ dở). */
    fun undo(): WritingBoard = when {
        active.isNotEmpty() -> copy(active = emptyList())
        strokes.isNotEmpty() -> copy(strokes = strokes.dropLast(1))
        else -> this
    }

    fun clear(): WritingBoard = WritingBoard()
}
