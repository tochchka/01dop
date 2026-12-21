package ru.tochchka.androidcourse.snake

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.abs
import kotlin.math.min

class GameView(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), SurfaceHolder.Callback {
    private val game = SnakeGame()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private var active = false
    private var ready = false
    private var waitedForSwipe = true
    private var downX = 0f
    private var downY = 0f
    private val density = resources.displayMetrics.density
    var onScoreChanged: (Int) -> Unit = {}

    private val tick = object : Runnable {
        override fun run() {
            if (!active || !ready || waitedForSwipe || game.gameOver || game.won) return
            val previousScore = game.score
            game.step()
            if (game.score != previousScore) onScoreChanged(game.score)
            drawGame()
            if (!game.gameOver && !game.won) handler.postDelayed(this, 166L)
        }
    }

    init {
        holder.addCallback(this)
        isClickable = true
    }

    fun newGame() {
        handler.removeCallbacks(tick)
        game.reset()
        waitedForSwipe = true
        onScoreChanged(0)
        drawGame()
    }

    fun resume() {
        active = true
        schedule()
    }

    fun pause() {
        active = false
        handler.removeCallbacks(tick)
    }

    private fun schedule() {
        handler.removeCallbacks(tick)
        if (active && ready && !waitedForSwipe && !game.gameOver && !game.won) {
            handler.postDelayed(tick, 166L)
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) { ready = true; drawGame(); schedule() }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) { drawGame() }
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        ready = false
        handler.removeCallbacks(tick)
    }

    private fun drawGame() {
        if (!ready) return
        val canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.rgb(12, 24, 48))
            val size = min(canvas.width, canvas.height) - 24 * density
            if (size <= 0f) return
            val cell = size / SnakeGame.GRID
            val x = (canvas.width - size) / 2f
            val y = (canvas.height - size) / 2f
            val edge = Color.rgb(131, 213, 255)
            paint.color = Color.rgb(21, 41, 79)
            canvas.drawRect(x, y, x + size, y + size, paint)
            paint.color = Color.rgb(75, 88, 112)
            paint.strokeWidth = density
            for (i in 1 until SnakeGame.GRID) {
                val offset = i * cell
                canvas.drawLine(x + offset, y, x + offset, y + size, paint)
                canvas.drawLine(x, y + offset, x + size, y + offset, paint)
            }
            paint.color = edge
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2 * density
            canvas.drawRect(x, y, x + size, y + size, paint)
            paint.style = Paint.Style.FILL
            game.food?.let {
                paint.color = Color.rgb(255, 68, 87)
                canvas.drawCircle(x + (it.x + .5f) * cell, y + (it.y + .5f) * cell, cell * .38f, paint)
            }
            game.segments.forEachIndexed { index, part ->
                paint.color = if (index == 0) Color.rgb(169, 246, 78) else Color.rgb(46, 187, 94)
                val cellX = x + part.x * cell
                val cellY = y + part.y * cell
                canvas.drawRect(cellX + 1, cellY + 1, cellX + cell - 1, cellY + cell - 1, paint)
            }
            if (game.gameOver || game.won || waitedForSwipe) {
                val border = if (game.gameOver) Color.rgb(255, 78, 93) else edge
                val headline = when {
                    game.gameOver -> "Game Over"
                    game.won -> "Победа!"
                    else -> "Свайп для старта"
                }
                val top = y + size * .5f - 43 * density
                val bottom = y + size * .5f + 43 * density
                val left = x + size * .08f
                val right = x + size * .92f
                paint.color = Color.rgb(11, 23, 45)
                canvas.drawRoundRect(left, top, right, bottom, 8 * density, 8 * density, paint)
                paint.color = border
                paint.style = Paint.Style.STROKE
                canvas.drawRoundRect(left, top, right, bottom, 8 * density, 8 * density, paint)
                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT_BOLD
                paint.textSize = min(23 * density, size * .073f)
                canvas.drawText(headline, (left + right) / 2, top + 36 * density, paint)
                if (game.gameOver || game.won) {
                    paint.color = Color.WHITE
                    paint.textSize = min(15 * density, size * .055f)
                    canvas.drawText("Нажми «Заново»", (left + right) / 2, top + 65 * density, paint)
                }
            }
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean = when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> { downX = event.x; downY = event.y; true }
        MotionEvent.ACTION_UP -> {
            val dx = event.x - downX
            val dy = event.y - downY
            if (abs(dx) > 16 * density || abs(dy) > 16 * density) {
                val direction = if (abs(dx) >= abs(dy)) {
                    if (dx > 0) Direction.RIGHT else Direction.LEFT
                } else {
                    if (dy > 0) Direction.DOWN else Direction.UP
                }
                game.turn(direction)
                if (waitedForSwipe && !game.gameOver && !game.won) {
                    waitedForSwipe = false
                    drawGame()
                    schedule()
                }
            } else performClick()
            true
        }
        MotionEvent.ACTION_MOVE, MotionEvent.ACTION_CANCEL -> true
        else -> super.onTouchEvent(event)
    }

    override fun performClick(): Boolean { super.performClick(); return true }
}
