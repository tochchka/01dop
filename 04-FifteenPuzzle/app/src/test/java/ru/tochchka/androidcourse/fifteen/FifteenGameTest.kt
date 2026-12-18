package ru.tochchka.androidcourse.fifteen

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class FifteenGameTest {
    @Test fun shuffleKeepsEveryTileAndIsSolvable() {
        for (seed in 0..100) {
            val game = FifteenGame(Random(seed))
            val tiles = (0 until 16).map(game::tileAt)
            assertEquals((0..15).toList(), tiles.sorted())
            val numbered = tiles.filter { it != 0 }
            val inversions = numbered.indices.sumOf { i -> numbered.drop(i+1).count { it < numbered[i] } }
            val blankRowFromBottom = 4 - tiles.indexOf(0) / 4
            assertEquals(1, (inversions + blankRowFromBottom) % 2)
            assertEquals(0, game.moves)
            assertFalse(game.won)
        }
    }

    @Test fun onlyAdjacentTilesMoveAndCount() {
        val game = FifteenGame(Random(15))
        val blank = (0 until 16).first { game.tileAt(it) == 0 }
        val x = blank % 4
        val adjacent = if (x != 3) blank + 1 else blank - 1
        val distant = if (blank / 4 < 2) 12 else 0
        assertFalse(game.move(distant))
        assertFalse(game.move(blank))
        assertFalse(game.move(-1))
        assertEquals(0, game.moves)
        assertTrue(game.move(adjacent))
        assertEquals(0, game.tileAt(adjacent))
        assertEquals(1, game.moves)
    }

    @Test fun puzzleCanBeSolvedByUndoingTheShuffleAndThenStops() {
        val game = FifteenGame(Random(9))
        val random = Random(9)
        val blankHistory = mutableListOf(15)
        repeat(121) {
            val blank = blankHistory.last()
            val prev = blankHistory.getOrNull(blankHistory.size - 2)
            val choices = (0 until 16).filter {
                abs(it / 4 - blank / 4) + abs(it % 4 - blank % 4) == 1 && it != prev
            }
            blankHistory += choices.random(random)
        }
        for (blank in blankHistory.dropLast(1).reversed()) {
            if (game.won) break
            assertTrue(game.move(blank))
        }
        assertTrue(game.won)
        assertFalse(game.move(14))
        game.shuffle()
        assertEquals(0, game.moves)
        assertFalse(game.won)
    }
}
