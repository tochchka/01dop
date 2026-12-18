package ru.tochchka.androidcourse.game2048

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class Board2048Test {
    @Test fun resetStartsWithTwoTiles() {
        val game = Board2048(Random(3))
        game.reset()
        assertEquals(2, game.cells.count { it == 2 || it == 4 })
        assertEquals(14, game.cells.count { it == 0 })
        assertEquals(0, game.score)
    }

    @Test fun eachTileMergesOnlyOnce() {
        val game = Board2048(Random(2))
        game.cells[0] = 2
        game.cells[1] = 2
        game.cells[2] = 2
        game.cells[3] = 2
        assertTrue(game.move(Direction.LEFT))
        assertEquals(4, game.cells[0])
        assertEquals(4, game.cells[1])
        assertEquals(8, game.score)
    }

    @Test fun allFourDirectionsUseCorrectOrder() {
        for ((dir, a, b) in listOf(
            Triple(Direction.LEFT, 0, 1), Triple(Direction.RIGHT, 3, 2),
            Triple(Direction.UP, 0, 4), Triple(Direction.DOWN, 12, 8)
        )) {
            val game = Board2048(Random(1))
            game.cells[a] = 32
            game.cells[b] = 32
            assertTrue(game.move(dir))
            assertEquals(64, game.cells[a])
            assertEquals(64, game.score)
        }
    }

    @Test fun unsuccessfulSwipeDoesNotAddTile() {
        val game = Board2048(Random(2))
        game.cells[0] = 2
        assertFalse(game.move(Direction.LEFT))
        assertEquals(1, game.cells.count { it != 0 })
    }

    @Test fun winAndLossFlags() {
        val game = Board2048(Random(2))
        game.cells[0] = 1024
        game.cells[1] = 1024
        game.move(Direction.LEFT)
        assertTrue(game.won)
        game.restore(IntArray(16) { if ((it / 4 + it % 4) % 2 == 0) 2 else 4 }, 50, false, false)
        assertFalse(game.canMove())
        assertTrue(game.lost)
        assertEquals(50, game.score)
    }
}
