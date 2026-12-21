package ru.tochchka.androidcourse.snake

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class SnakeGameTest {
    @Test fun startHasThreeSegmentsAndFoodOutsideBody() {
        for (seed in 0..100) {
            val game = SnakeGame(Random(seed))
            assertEquals(3, game.segments.size)
            assertFalse(game.segments.contains(game.food))
            assertEquals(Direction.RIGHT, game.direction)
            assertEquals(0, game.score)
        }
    }

    @Test fun reversalAndSecondTurnInSameStepAreRejected() {
        val game = SnakeGame(Random(3))
        game.turn(Direction.LEFT)
        game.step()
        assertEquals(Cell(11, 10), game.segments.first())
        game.turn(Direction.UP)
        game.turn(Direction.LEFT)
        game.step()
        assertEquals(Cell(11, 9), game.segments.first())
        game.turn(Direction.LEFT)
        game.step()
        assertEquals(Cell(10, 9), game.segments.first())
    }

    @Test fun eatGrowsSnakeAndResetClearsScore() {
        val random = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(until: Int): Int = 208.coerceAtMost(until - 1)
        }
        val game = SnakeGame(random)
        assertEquals(Cell(11, 10), game.food)
        game.step()
        assertEquals(1, game.score)
        assertEquals(4, game.segments.size)
        assertFalse(game.segments.contains(game.food))
        game.reset()
        assertEquals(0, game.score)
        assertEquals(3, game.segments.size)
    }

    @Test fun boundaryStopsGame() {
        val game = SnakeGame(Random(3))
        repeat(30) { game.step() }
        assertTrue(game.gameOver)
        assertEquals(Cell(19, 10), game.segments.first())
    }

    @Test fun selfCollisionStopsGame() {
        val sequentialFood = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(until: Int): Int = 208.coerceAtMost(until - 1)
        }
        val game = SnakeGame(sequentialFood)
        repeat(4) { game.step() }
        assertEquals(7, game.segments.size)
        game.turn(Direction.UP)
        game.step()
        game.turn(Direction.LEFT)
        game.step()
        game.turn(Direction.DOWN)
        game.step()
        assertTrue(game.gameOver)
    }
}
