package ru.tochchka.androidcourse.arkanoid

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sqrt

enum class BonusType { SECOND_BALL, WIDE_PADDLE, BOMB }

data class Ball(var x: Float, var y: Float, var vx: Float, var vy: Float)
data class Bonus(val type: BonusType, val x: Float, var y: Float, val brickY: Float)
data class Blast(val x: Float, val y: Float, var secondsLeft: Float = 0.35f)

class ArkanoidGame {
    val width = 600f
    val height = 850f
    val paddleY = 783f
    val paddleHeight = 17f
    val ballRadius = 11f

    val bricks = mutableListOf<Brick>()
    val balls = mutableListOf<Ball>()
    val bonuses = mutableListOf<Bonus>()
    var blast: Blast? = null
        private set
    var paddleX = width / 2f
        private set
    var score = 0
        private set
    var challenge = false
        private set
    var level = 1
        private set
    var won = false
        private set
    var lost = false
        private set
    var paused = false
        private set
    var waiting = true
        private set
    var wideSeconds = 0f
        private set
    val paddleWidth get() = if (wideSeconds > 0) 165f else 110f

    // Чередуем три цвета на каждом пятом кирпиче, чтобы все бонусы можно было увидеть.
    private val bonusTypes = arrayOf(BonusType.SECOND_BALL, BonusType.WIDE_PADDLE, BonusType.BOMB)

    init { reset(false) }

    fun reset(challengeMode: Boolean) {
        challenge = challengeMode
        score = 0
        level = 1
        won = false
        lost = false
        paused = false
        createLevel()
    }

    private fun createLevel() {
        bricks.clear()
        bonuses.clear()
        blast = null
        wideSeconds = 0f
        paddleX = width / 2f
        val rows = if (challenge) 2 * level + 1 else 5
        val brickWidth = 66f
        for (row in 0 until rows) {
            for (col in 0 until 8) {
                bricks += Brick(12f + col * 72f, 115f + row * 28f, brickWidth, 22f, row)
            }
        }
        balls.clear()
        balls += Ball(paddleX, paddleY - ballRadius - 2f, 165f, -360f)
        waiting = true
    }

    fun movePaddle(x: Float) {
        if (paused || won || lost) return
        val half = paddleWidth / 2f
        paddleX = x.coerceIn(half, width - half)
        if (waiting) balls.firstOrNull()?.x = paddleX
    }

    fun launch() {
        if (!paused && !won && !lost) waiting = false
    }

    fun switchPause(): Boolean {
        if (!won && !lost) paused = !paused
        return paused
    }

    fun tick(seconds: Float) {
        if (paused || waiting || won || lost || seconds <= 0f) return
        val elapsed = min(seconds, 0.05f)
        val steps = kotlin.math.ceil(elapsed / (1f / 120f)).toInt().coerceAtLeast(1)
        repeat(steps) {
            if (!paused && !waiting && !won && !lost) update(elapsed / steps)
        }
    }

    private fun update(dt: Float) {
        if (wideSeconds > 0f) wideSeconds = max(0f, wideSeconds - dt)
        blast?.let { it.secondsLeft -= dt; if (it.secondsLeft <= 0f) blast = null }
        val moving = balls.iterator()
        while (moving.hasNext()) {
            val ball = moving.next()
            moveBall(ball, dt)
            if (ball.y - ballRadius > height) moving.remove()
        }
        if (balls.isEmpty()) { lost = true; return }

        val falling = bonuses.iterator()
        while (falling.hasNext()) {
            val bonus = falling.next()
            bonus.y += 230f * dt
            if (bonus.y + 10f >= paddleY && bonus.y - 10f <= paddleY + paddleHeight &&
                abs(bonus.x - paddleX) <= paddleWidth / 2f + 10f) {
                falling.remove()
                applyBonus(bonus)
            } else if (bonus.y > height + 12f) falling.remove()
        }

        if (bricks.isEmpty()) {
            if (challenge && level < 3) {
                level++
                createLevel()
            } else {
                won = true
            }
        }
    }

    private fun moveBall(ball: Ball, dt: Float) {
        val oldX = ball.x
        val oldY = ball.y
        ball.x += ball.vx * dt
        ball.y += ball.vy * dt
        if (ball.x < ballRadius) { ball.x = ballRadius; ball.vx = abs(ball.vx) }
        if (ball.x > width - ballRadius) { ball.x = width - ballRadius; ball.vx = -abs(ball.vx) }
        if (ball.y < 76f + ballRadius) { ball.y = 76f + ballRadius; ball.vy = abs(ball.vy) }

        if (ball.vy > 0f && oldY + ballRadius <= paddleY && ball.y + ballRadius >= paddleY &&
            abs(ball.x - paddleX) <= paddleWidth / 2f + ballRadius) {
            val offset = ((ball.x - paddleX) / (paddleWidth / 2f)).coerceIn(-1f, 1f)
            val speed = sqrt(ball.vx * ball.vx + ball.vy * ball.vy).coerceIn(390f, 510f)
            ball.vx = offset * speed * 0.78f
            ball.vy = -sqrt(speed * speed - ball.vx * ball.vx)
            ball.y = paddleY - ballRadius
        }

        val hit = bricks.firstOrNull { touches(ball, it) } ?: return
        if (oldY + ballRadius <= hit.y || oldY - ballRadius >= hit.bottom) {
            ball.y = oldY
            ball.vy = -ball.vy
        } else if (oldX + ballRadius <= hit.x || oldX - ballRadius >= hit.right) {
            ball.x = oldX
            ball.vx = -ball.vx
        } else {
            ball.y = oldY
            ball.vy = -ball.vy
        }
        // Небольшое ускорение, но дальше лимита скорость не растёт.
        val total = sqrt(ball.vx * ball.vx + ball.vy * ball.vy)
        if (total in 1f..<510f) {
            val boost = min(1.025f, 510f / total)
            ball.vx *= boost
            ball.vy *= boost
        }
        bricks.remove(hit)
        score++
        if (score % 5 == 0) {
            val type = bonusTypes[(score / 5 - 1) % bonusTypes.size]
            val source = bricks.randomOrNull() ?: hit
            bonuses += Bonus(type, source.centerX, source.centerY, source.centerY)
        }
    }

    private fun touches(ball: Ball, brick: Brick): Boolean {
        val dx = ball.x - ball.x.coerceIn(brick.x, brick.right)
        val dy = ball.y - ball.y.coerceIn(brick.y, brick.bottom)
        return dx * dx + dy * dy <= ballRadius * ballRadius
    }

    internal fun applyBonus(bonus: Bonus) {
        when (bonus.type) {
            BonusType.SECOND_BALL -> {
                val first = balls.firstOrNull() ?: return
                val direction = if (first.vx == 0f) 1f else -sign(first.vx)
                if (balls.size < 6) balls += Ball(first.x, first.y, max(120f, abs(first.vx)) * direction, first.vy)
            }
            BonusType.WIDE_PADDLE -> {
                wideSeconds = 10f
                movePaddle(paddleX)
            }
            BonusType.BOMB -> {
                val it = bricks.iterator()
                while (it.hasNext()) {
                    val brick = it.next()
                    val dx = brick.centerX - bonus.x
                    val dy = brick.centerY - bonus.brickY
                    if (dx * dx + dy * dy <= 10_000f) { it.remove(); score++ }
                }
                blast = Blast(bonus.x, bonus.brickY)
            }
        }
    }
}
