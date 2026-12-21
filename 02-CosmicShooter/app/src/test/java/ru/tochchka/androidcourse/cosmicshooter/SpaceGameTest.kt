package ru.tochchka.androidcourse.cosmicshooter

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class SpaceGameTest {
    @Test fun secondTouchTriggersBulletAndBulletMovesUp() {
        val game = SpaceGame(Random(3))
        game.reset(400f, 600f, 1f)
        game.shoot()
        val initialY = game.bullets.single().y
        game.update(0.016f, null, null)
        assertTrue(game.bullets.single().y < initialY)
    }

    @Test fun hitRemovesEnemyAndAddsOnePoint() {
        val game = SpaceGame(Random(3))
        game.reset(400f, 600f, 1f)
        game.shoot()
        val bullet = game.bullets.single()
        game.enemies.add(Enemy(bullet.x, bullet.y, 13f, 0f))
        assertEquals(1, game.update(0f, null, null))
        assertEquals(1, game.score)
        assertTrue(game.enemies.isEmpty())
        assertTrue(game.bullets.isEmpty())
    }

    @Test fun enemyAtBottomEndsRoundAndResetClearsState() {
        val game = SpaceGame(Random(3))
        game.reset(400f, 600f, 1f)
        game.enemies.add(Enemy(100f, 594f, 13f, 0f))
        game.update(0f, null, null)
        assertTrue(game.gameOver)
        game.shoot()
        assertTrue(game.bullets.isEmpty())
        game.reset(400f, 600f, 1f)
        assertFalse(game.gameOver)
        assertTrue(game.enemies.isEmpty())
    }
}
