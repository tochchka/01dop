package ru.tochchka.androidcourse.cosmicshooter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    private val lock = Any()
    private val game = SpaceGame()
    private val density = resources.displayMetrics.density
    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(78, 162, 255) }
    private val cockpitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(183, 234, 250) }
    private val enemyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(248, 95, 114) }
    private val bulletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 227, 119) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val ship = Path()
    private var pointer = -1
    private var touchX: Float? = null
    private var touchY: Float? = null

    private var activityReady = false
    private var surfaceReady = false
    @Volatile private var running = false
    private var thread: Thread? = null
    private val motor: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    init {
        holder.addCallback(this)
        isClickable = true
    }

    fun resumeGame() {
        activityReady = true
        startGame()
    }

    fun pauseGame() {
        activityReady = false
        stopGame()
        synchronized(lock) { clearTouch() }
    }

    override fun surfaceCreated(holder: SurfaceHolder) { surfaceReady = true }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        synchronized(lock) { game.reset(width.toFloat(), height.toFloat(), density) }
        startGame()
    }
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        stopGame()
    }

    private fun startGame() {
        if (!surfaceReady || !activityReady || thread != null) return
        running = true
        thread = Thread(this, "CosmicShooter").also { it.start() }
    }

    private fun stopGame() {
        running = false
        try {
            thread?.join()
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        thread = null
    }

    override fun run() {
        var previous = SystemClock.uptimeMillis()
        while (running) {
            val now = SystemClock.uptimeMillis()
            val seconds = ((now - previous) / 1000f).coerceIn(0f, 0.045f)
            previous = now
            val canvas = try { holder.lockCanvas() } catch (_: IllegalStateException) { null }
            if (canvas != null) {
                try {
                    val hits = synchronized(lock) {
                        val count = game.update(seconds, touchX, touchY)
                        render(canvas)
                        count
                    }
                    if (hits > 0) vibrate()
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
            SystemClock.sleep(16)
        }
    }

    private fun render(canvas: Canvas) {
        canvas.drawColor(Color.rgb(8, 12, 24))
        for (bullet in game.bullets) canvas.drawCircle(bullet.x, bullet.y, game.bulletRadius, bulletPaint)
        for (enemy in game.enemies) canvas.drawCircle(enemy.x, enemy.y, enemy.radius, enemyPaint)
        val player = game.player
        val r = game.radius
        ship.reset()
        ship.moveTo(player.x, player.y - r)
        ship.lineTo(player.x + r, player.y + r)
        ship.lineTo(player.x, player.y + r * 0.60f)
        ship.lineTo(player.x - r, player.y + r)
        ship.close()
        canvas.drawPath(ship, playerPaint)
        canvas.drawCircle(player.x, player.y, r / 3.8f, cockpitPaint)

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.textSize = 21f * density
        canvas.drawText("Счёт: ${game.score}", 14f * density, 27f * density, textPaint)
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 13f * density
        canvas.drawText("Первый палец — движение, второй — выстрел", 14f * density, 47f * density, textPaint)

        if (game.gameOver) {
            canvas.drawColor(Color.argb(210, 8, 12, 24))
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = Typeface.DEFAULT_BOLD
            textPaint.textSize = 33f * density
            canvas.drawText("GAME OVER", canvas.width / 2f, canvas.height / 2f, textPaint)
            textPaint.textSize = 16f * density
            canvas.drawText("Счёт: ${game.score} · Нажми для перезапуска",
                canvas.width / 2f, canvas.height / 2f + 32f * density, textPaint)
        }
    }

    private fun vibrate() {
        val vibrator = motor ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(38, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(38)
        }
    }

    private fun clearTouch() {
        pointer = -1
        touchX = null
        touchY = null
    }

    private fun moveTo(event: MotionEvent, index: Int) {
        touchX = event.getX(index)
        touchY = event.getY(index)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        synchronized(lock) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (game.gameOver) {
                        game.reset(width.toFloat(), height.toFloat(), density)
                        clearTouch()
                    } else {
                        pointer = event.getPointerId(0)
                        moveTo(event, 0)
                    }
                }
                MotionEvent.ACTION_MOVE -> {
                    val index = event.findPointerIndex(pointer)
                    if (index >= 0) moveTo(event, index)
                }
                // ID главного пальца не меняется при появлении второго.
                MotionEvent.ACTION_POINTER_DOWN -> if (pointer != -1) game.shoot()
                MotionEvent.ACTION_POINTER_UP -> {
                    if (event.getPointerId(event.actionIndex) == pointer) clearTouch()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> clearTouch()
            }
        }
        if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
