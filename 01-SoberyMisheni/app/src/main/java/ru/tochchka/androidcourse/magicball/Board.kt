package ru.tochchka.androidcourse.magicball

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

internal data class Target(val x: Float, val y: Float)

internal class Board(private val random: Random = Random.Default) {
    var x = 0f
        private set
    var y = 0f
        private set
    private var speedX = 0f
    private var speedY = 0f
    private var width = 0f
    private var height = 0f
    var radius = 0f
        private set
    var targetRadius = 0f
        private set
    val targets = mutableListOf<Target>()
    val score get() = TARGET_COUNT - targets.size
    val won get() = width > 0 && targets.isEmpty()

    fun reset(width: Float, height: Float) {
        this.width = width
        this.height = height
        targets.clear()
        speedX = 0f
        speedY = 0f
        if (width <= 0 || height <= 0) return
        radius = min(BALL_RADIUS, min(width, height) / 2f)
        targetRadius = min(30f, radius * 0.75f)
        // Начальная точка указана в задании в пикселях, а не в dp.
        x = START.coerceIn(radius, width - radius)
        y = START.coerceIn(radius, height - radius)

        // Сетка задаёт разные места, небольшой случайный сдвиг меняет расклад.
        val points = (0 until 16).map { cell ->
            Target((cell % 4 + 0.4f + random.nextFloat() * 0.2f) * width / 4f,
                (cell / 4 + 0.4f + random.nextFloat() * 0.2f) * height / 4f)
        }.shuffled(random)
        val safeDistance = radius + targetRadius
        val outside = points.filter {
            val dx = it.x - x
            val dy = it.y - y
            dx * dx + dy * dy > safeDistance * safeDistance
        }
        // На обычном экране все выбранные мишени вне стартовой зоны.
        targets.addAll((outside + points).distinct().take(TARGET_COUNT))
    }

    fun move(dx: Float, dy: Float, time: Float) {
        if (width <= 0 || height <= 0 || won) return
        val frames = time * 60f
        val friction = 0.98f.pow(frames)
        speedX = ((speedX + dx * SENSITIVITY * frames) * friction).coerceIn(-16f, 16f)
        speedY = ((speedY + dy * SENSITIVITY * frames) * friction).coerceIn(-16f, 16f)
        x += speedX * frames
        y += speedY * frames
        if (x < radius) {
            x = radius
            speedX = abs(speedX) * 0.72f
        } else if (x > width - radius) {
            x = width - radius
            speedX = -abs(speedX) * 0.72f
        }
        if (y < radius) {
            y = radius
            speedY = abs(speedY) * 0.72f
        } else if (y > height - radius) {
            y = height - radius
            speedY = -abs(speedY) * 0.72f
        }
        val hitRadius = radius + targetRadius
        targets.removeAll {
            (x - it.x) * (x - it.x) + (y - it.y) * (y - it.y) <= hitRadius * hitRadius
        }
    }

    companion object {
        const val TARGET_COUNT = 5
        private const val BALL_RADIUS = 40f
        private const val START = 100f
        private const val SENSITIVITY = 0.3f
    }
}
