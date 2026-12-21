package ru.tochchka.androidcourse.cosmicshooter

import kotlin.math.hypot
import kotlin.math.min
import kotlin.random.Random

internal class SpaceGame(private val random: Random = Random.Default) {
    val player = Player()
    val enemies = mutableListOf<Enemy>()
    val bullets = mutableListOf<Bullet>()
    var score = 0
        private set
    var gameOver = false
        private set
    var radius = 0f
        private set
    var bulletRadius = 0f
        private set

    private var width = 0f
    private var height = 0f
    private var scale = 1f
    private var spawnIn = 0.6f

    fun reset(width: Float, height: Float, density: Float) {
        this.width = width
        this.height = height
        scale = min(density, min(width, height) / 140f).coerceAtLeast(0.01f)
        radius = 18f * scale
        bulletRadius = 4f * scale
        player.x = width / 2f
        player.y = (height - 46f * scale).coerceAtLeast(radius)
        enemies.clear()
        bullets.clear()
        score = 0
        gameOver = false
        spawnIn = 0.6f
    }

    fun shoot() {
        if (width > 0 && !gameOver) bullets.add(Bullet(player.x, player.y - radius))
    }

    // Возвращаем число попаданий, чтобы отрисовка не зависела от вибрации.
    fun update(time: Float, touchX: Float?, touchY: Float?): Int {
        if (width <= 0 || gameOver) return 0
        if (touchX != null && touchY != null) {
            val dx = touchX - player.x
            val dy = touchY - player.y
            val size = hypot(dx, dy)
            if (size > 0) {
                val part = min(1f, 530f * scale * time / size)
                player.x = (player.x + dx * part).coerceIn(radius, width - radius)
                player.y = (player.y + dy * part).coerceIn(radius, height - radius)
            }
        }
        spawnIn -= time
        if (spawnIn <= 0f) {
            spawnEnemy()
            spawnIn = 0.65f + random.nextFloat() * 0.4f
        }

        for (bullet in bullets) bullet.y -= 630f * scale * time
        bullets.removeAll { it.y < -bulletRadius }
        for (enemy in enemies) enemy.y += enemy.speed * time

        var hits = 0
        val iterator = bullets.iterator()
        while (iterator.hasNext()) {
            val bullet = iterator.next()
            val hit = enemies.firstOrNull {
                hypot(it.x - bullet.x, it.y - bullet.y) <= it.radius + bulletRadius
            }
            if (hit != null) {
                iterator.remove()
                enemies.remove(hit)
                score++
                hits++
            }
        }
        if (enemies.any { it.y + it.radius >= height }) gameOver = true
        return hits
    }

    private fun spawnEnemy() {
        val r = (13f + random.nextFloat() * 4f) * scale
        val x = r + random.nextFloat() * (width - 2 * r)
        val speed = (75f + random.nextFloat() * 72f) * scale
        enemies.add(Enemy(x, -r, r, speed))
    }
}
