package ru.tochchka.androidcourse.game2048

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.abs
import kotlin.math.min

class GameView(context: Context, attrs: AttributeSet?) : SurfaceView(context, attrs), SurfaceHolder.Callback {
    private val game = Board2048()
    private val prefs = context.getSharedPreferences("game2048", Context.MODE_PRIVATE)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private var startX = 0f
    private var startY = 0f
    private var ready = false

    init {
        val values = prefs.getString("board", null)?.split(',')?.mapNotNull { it.toIntOrNull() }
        if (values?.size == 16 && values.any { it > 0 }) {
            game.restore(values.toIntArray(), prefs.getInt("score", 0), prefs.getBoolean("won", false), prefs.getBoolean("lost", false))
        } else {
            game.reset()
            saveGame()
        }
        holder.addCallback(this)
    }

    fun saveGame() {
        prefs.edit().putString("board", game.cells.joinToString(","))
            .putInt("score", game.score).putBoolean("won", game.won)
            .putBoolean("lost", game.lost).apply()
    }

    fun newGame() {
        game.reset()
        saveGame()
        drawBoard()
    }

    override fun surfaceCreated(holder: SurfaceHolder) { ready = true; drawBoard() }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) { drawBoard() }
    override fun surfaceDestroyed(holder: SurfaceHolder) { ready = false }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { startX = event.x; startY = event.y; return true }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - startX
                val dy = event.y - startY
                if (maxOf(abs(dx), abs(dy)) < 22f * density) {
                    performClick()
                    return true
                }
                val direction = if (abs(dx) > abs(dy)) {
                    if (dx > 0f) Direction.RIGHT else Direction.LEFT
                } else {
                    if (dy > 0f) Direction.DOWN else Direction.UP
                }
                game.move(direction)
                saveGame()
                drawBoard()
                return true
            }
            else -> return true
        }
    }

    private fun drawBoard() {
        if (!ready || !holder.surface.isValid) return
        val canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.rgb(17, 24, 39))
            val w = canvas.width.toFloat()
            val h = canvas.height.toFloat()
            val size = min(w - 26f * density, h - 78f * density).coerceAtLeast(4f)
            val left = (w - size) / 2f
            val top = maxOf(54f * density, (h - size) / 2f)
            val cell = size / 4
            val gap = min(3.2f * density, cell / 5f)
            paint.color = Color.rgb(55, 65, 81)
            canvas.drawRoundRect(left, top, left + size, top + size, 10f * density, 10f * density, paint)
            write(canvas, "Счёт: ${game.score}", w / 2, 36f * density, 24f * density, Color.WHITE)
            for (i in game.cells.indices) {
                val x = left + i % 4 * cell
                val y = top + i / 4 * cell
                val value = game.cells[i]
                paint.color = tileColor(value)
                canvas.drawRoundRect(x + gap, y + gap, x + cell - gap, y + cell - gap, gap * 2, gap * 2, paint)
                if (value > 0) {
                    val textSize = min(cell * if (value >= 1024) 0.37f else 0.48f, 35f * density)
                    write(canvas, value.toString(), x + cell / 2, y + cell / 2 + textSize * 0.34f, textSize, Color.rgb(17, 24, 39))
                }
            }
            if (game.won || game.lost) {
                paint.color = Color.argb(220, 17, 24, 39)
                val center = top + size / 2
                canvas.drawRect(left, center - 31f * density, left + size, center + 31f * density, paint)
                val label = if (game.won) "ПОБЕДА!" else "ИГРА ОКОНЧЕНА"
                write(canvas, label, w / 2, center + 8f * density, min(25f * density, size / 10f), Color.WHITE)
            }
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun write(canvas: Canvas, value: String, x: Float, y: Float, size: Float, color: Int) {
        paint.color = color
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(value, x, y, paint)
    }

    private fun tileColor(value: Int): Int = when (value) {
        0 -> Color.rgb(75, 85, 99)
        2 -> Color.rgb(241, 238, 220)
        4 -> Color.rgb(250, 225, 175)
        8 -> Color.rgb(255, 197, 138)
        16 -> Color.rgb(255, 172, 119)
        32 -> Color.rgb(249, 146, 117)
        64 -> Color.rgb(253, 132, 118)
        128 -> Color.rgb(245, 204, 104)
        256 -> Color.rgb(237, 191, 89)
        512 -> Color.rgb(227, 181, 84)
        1024 -> Color.rgb(230, 202, 95)
        else -> Color.rgb(128, 203, 196)
    }
}
