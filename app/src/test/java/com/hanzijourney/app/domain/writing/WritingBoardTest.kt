package com.hanzijourney.app.domain.writing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WritingBoardTest {
    private fun p(x: Float, y: Float) = StrokePoint(x, y)

    @Test fun strokeLifecycle() {
        var b = WritingBoard().start(p(0.1f, 0.1f)).move(p(0.2f, 0.2f))
        assertEquals(0, b.strokeCount)
        assertEquals(2, b.active.size)
        b = b.end()
        assertEquals(1, b.strokeCount)
        assertTrue(b.active.isEmpty())
    }

    @Test fun moveWithoutStartIsIgnored() {
        assertTrue(WritingBoard().move(p(0.5f, 0.5f)).isEmpty)
    }

    @Test fun undoRemovesLastStrokeOrCancelsActive() {
        val two = WritingBoard().start(p(0f, 0f)).end().start(p(1f, 1f)).end()
        assertEquals(2, two.strokeCount)
        assertEquals(1, two.undo().strokeCount)
        val drawing = two.start(p(0.3f, 0.3f))
        assertEquals(2, drawing.undo().strokeCount) // chỉ huỷ nét đang vẽ dở
        assertTrue(WritingBoard().undo().isEmpty)
    }

    @Test fun clearEmptiesBoard() {
        assertTrue(WritingBoard().start(p(0f, 0f)).end().clear().isEmpty)
    }
}
