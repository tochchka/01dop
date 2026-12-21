package ru.tochchka.androidcourse.arkanoid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.SystemClock
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.min

class GameView(context: Context, attrs: AttributeSet?) : SurfaceView(context, attrs), SurfaceHolder.Callback {
    private val game = ArkanoidGame()
    private val prefs = context.getSharedPreferences("arkanoid", Context.MODE_PRIVATE)
    private var best = prefs.getInt("best", 0)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val brickColors = intArrayOf(
        0xFFFF827A.toInt(), 0xFFFFAF68.toInt(), 0xFFFFD466.toInt(),
        0xFF9BDB9A.toInt(), 0xFF69C9DD.toInt(), 0xFF96A6EE.toInt(), 0xFFD49EE7.toInt()
    )
    private var running = false
    private var visibleScreen = false
    private var surfaceReady = false
    private var lastTime = 0L
    private var scale = 1f
    private var left = 0f
    private var top = 0f

    // Один цикл на главном потоке: касания и отрисовка не меняют модель одновременно.
    private val frame = object : Runnable {
        override fun run() {
            if (!running) return
            val now = SystemClock.uptimeMillis()
            game.tick((now - lastTime) / 1000f)
            lastTime = now
            checkBest()
            drawBoard()
            if (running) postOnAnimation(this)
        }
    }

    init { holder.addCallback(this) }

    fun newGame(challenge: Boolean) { game.reset(challenge); drawBoard() }

    fun changePause(): Boolean {
        val result = game.switchPause()
        drawBoard()
        return result
    }

    fun resumeDrawing() { visibleScreen = true; startLoop() }
    fun pauseDrawing() { visibleScreen = false; stopLoop(); checkBest() }

    override fun surfaceCreated(holder: SurfaceHolder) { surfaceReady = true; startLoop() }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        scale = min(width / game.width, height / game.height).coerceAtLeast(0.01f)
        left = (width - game.width * scale) / 2f
        top = (height - game.height * scale) / 2f
        drawBoard()
    }
    override fun surfaceDestroyed(holder: SurfaceHolder) { surfaceReady = false; stopLoop() }

    private fun startLoop() {
        if (!visibleScreen || !surfaceReady || running) return
        running = true
        lastTime = SystemClock.uptimeMillis()
        postOnAnimation(frame)
    }

    private fun stopLoop() {
        running = false
        removeCallbacks(frame)
    }

    private fun checkBest() {
        if (game.score <= best) return
        best = game.score
        prefs.edit().putInt("best", best).apply()
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                game.movePaddle((event.x - left) / scale)
            MotionEvent.ACTION_UP -> {
                game.movePaddle((event.x - left) / scale)
                game.launch()
                performClick()
            }
        }
        return true
    }

    private fun drawBoard() {
        if (!surfaceReady || !holder.surface.isValid) return
        val canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.rgb(17, 24, 39))
            canvas.save()
            canvas.translate(left, top)
            canvas.scale(scale, scale)
            canvas.clipRect(0f, 0f, game.width, game.height)
            val mode = if (game.challenge) "Уровень ${game.level}/3" else "Классика"
            write(canvas, "$mode    Счёт: ${game.score}    Рекорд: $best", 300f, 41f, 23f)
            paint.color = Color.rgb(55, 65, 81)
            paint.strokeWidth = 1.5f
            canvas.drawLine(0f, 76f, game.width, 76f, paint)
            for (brick in game.bricks) {
                paint.color = brickColors[brick.row % brickColors.size]
                canvas.drawRoundRect(brick.x, brick.y, brick.right, brick.bottom, 4f, 4f, paint)
            }
            for (bonus in game.bonuses) {
                paint.color = when (bonus.type) {
                    BonusType.SECOND_BALL -> Color.rgb(85, 188, 255)
                    BonusType.WIDE_PADDLE -> Color.rgb(100, 235, 143)
                    BonusType.BOMB -> Color.rgb(255, 104, 104)
                }
                canvas.drawCircle(bonus.x, bonus.y, 11f, paint)
            }
            game.blast?.let { blast ->
                paint.color = Color.rgb(255, 104, 104)
                paint.alpha = (blast.secondsLeft / 0.35f * 255f).toInt().coerceIn(0, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 4f
                canvas.drawCircle(blast.x, blast.y, 100f * (1f - blast.secondsLeft / 0.35f), paint)
                paint.style = Paint.Style.FILL
                paint.alpha = 255
            }
            paint.color = Color.WHITE
            for (ball in game.balls) canvas.drawCircle(ball.x, ball.y, game.ballRadius, paint)
            val half = game.paddleWidth / 2
            canvas.drawRoundRect(game.paddleX - half, game.paddleY, game.paddleX + half,
                game.paddleY + game.paddleHeight, 7f, 7f, paint)
            val message = when {
                game.won -> "ПОБЕДА!"
                game.lost -> "ИГРА ОКОНЧЕНА"
                game.paused -> "ПАУЗА"
                game.waiting -> "Коснись экрана для старта"
                else -> ""
            }
            if (message.isNotEmpty()) {
                paint.color = Color.argb(230, 31, 41, 55)
                canvas.drawRoundRect(47f, 377f, 553f, 461f, 16f, 16f, paint)
                write(canvas, message, 300f, 428f, 29f)
            }
            canvas.restore()
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun write(canvas: Canvas, value: String, x: Float, y: Float, size: Float) {
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = size
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(value, x, y, paint)
    }
}
