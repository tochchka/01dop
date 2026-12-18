package ru.tochchka.androidcourse.arkanoid

import org.junit.Assert.*
import org.junit.Test

class ArkanoidGameTest {
    @Test fun classicAndChallengeHaveDifferentStartingRows() {
        val game = ArkanoidGame()
        assertEquals(40, game.bricks.size)
        game.reset(true)
        assertEquals(24, game.bricks.size)
        game.launch()
        game.bricks.clear()
        game.tick(0.01f)
        assertEquals(2, game.level)
        assertEquals(40, game.bricks.size)
        game.launch()
        game.bricks.clear()
        game.tick(0.01f)
        assertEquals(3, game.level)
        assertEquals(56, game.bricks.size)
        game.launch()
        game.bricks.clear()
        game.tick(0.01f)
        assertTrue(game.won)
    }

    @Test fun ballReturnsFromPaddleAndPauseHoldsIt() {
        val game = ArkanoidGame()
        game.launch()
        val ball = game.balls[0]
        ball.y = game.paddleY - game.ballRadius - 1f
        ball.vy = 290f
        game.tick(0.02f)
        assertTrue(ball.vy < 0f)
        val y = ball.y
        assertTrue(game.switchPause())
        game.tick(0.05f)
        assertEquals(y, ball.y, 0f)
    }

    @Test fun threeBonusEffects() {
        val game = ArkanoidGame()
        game.applyBonus(Bonus(BonusType.SECOND_BALL, 300f, 600f, 200f))
        assertEquals(2, game.balls.size)
        game.applyBonus(Bonus(BonusType.WIDE_PADDLE, 300f, 600f, 200f))
        assertEquals(165f, game.paddleWidth, 0f)
        assertEquals(10f, game.wideSeconds, 0f)
        val brick = game.bricks.first()
        game.applyBonus(Bonus(BonusType.BOMB, brick.centerX, 600f, brick.centerY))
        assertNotNull(game.blast)
        assertFalse(game.bricks.contains(brick))
        assertEquals(40 - game.bricks.size, game.score)
    }

    @Test fun fallingLastBallEndsRound() {
        val game = ArkanoidGame()
        game.launch()
        game.balls[0].y = game.height + game.ballRadius + 1f
        game.balls[0].vy = 200f
        game.tick(0.01f)
        assertTrue(game.lost)
        game.reset(false)
        assertFalse(game.lost)
        assertEquals(1, game.balls.size)
    }
}
