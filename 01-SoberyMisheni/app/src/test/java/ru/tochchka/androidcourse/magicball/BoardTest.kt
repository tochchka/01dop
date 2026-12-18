package ru.tochchka.androidcourse.magicball

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class BoardTest {
    @Test fun boardStartsAtRequiredPositionWithFiveTargets() {
        val board = Board(Random(8))
        board.reset(400f, 600f)
        assertEquals(100f, board.x, 0.01f)
        assertEquals(100f, board.y, 0.01f)
        assertEquals(40f, board.radius, 0.01f)
        assertEquals(5, board.targets.distinct().size)
        assertEquals(0, board.score)
        assertFalse(board.won)
        board.move(0f, 0f, 1f / 60f)
        assertEquals(100f, board.x, 0.01f)
        assertEquals(100f, board.y, 0.01f)
    }

    @Test fun ballDoesNotCrossEdges() {
        val board = Board(Random(8))
        board.reset(400f, 600f)
        repeat(200) { board.move(8f, -8f, 0.016f) }
        assertTrue(board.x in board.radius..(400f - board.radius))
        assertTrue(board.y in board.radius..(600f - board.radius))
    }

    @Test fun collisionCountsAndLastTargetWins() {
        val board = Board(Random(8))
        board.reset(400f, 600f)
        board.targets.clear()
        board.targets.add(Target(board.x, board.y))
        board.move(0f, 0f, 0.016f)
        assertTrue(board.won)
        assertEquals(5, board.score)
    }
}
