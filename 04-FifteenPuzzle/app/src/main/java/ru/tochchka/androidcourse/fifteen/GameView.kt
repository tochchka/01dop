package ru.tochchka.androidcourse.fifteen

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.min

class GameView(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), SurfaceHolder.Callback {
    private val game = FifteenGame()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private var ready = false
    private var boardX = 0f
    private var boardY = 0f
    private var cellSize = 0f
    var onScoreChanged: (Int) -> Unit = {}

    init { holder.addCallback(this); isClickable = true }

    override fun surfaceCreated(holder: SurfaceHolder) { ready = true; drawGame() }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) { drawGame() }
    override fun surfaceDestroyed(holder: SurfaceHolder) { ready = false; cellSize = 0f }

    fun newGame() {
        game.shuffle()
        onScoreChanged(0)
        drawGame()
    }

    private fun drawGame() {
        if (!ready) return
        val canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.rgb(12, 24, 48))
            val boardSize = min(canvas.width, canvas.height) - 24 * density
            if (boardSize <= 0f) return
            boardX = (canvas.width - boardSize) / 2f
            boardY = (canvas.height - boardSize) / 2f
            cellSize = boardSize / FifteenGame.SIZE
            val inset = min(5 * density, cellSize * .14f)
            val curve = 8 * density
            paint.color = Color.rgb(16, 34, 64)
            canvas.drawRoundRect(boardX, boardY, boardX + boardSize, boardY + boardSize, curve, curve, paint)
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = cellSize * .44f
            val textOffset = -(paint.ascent() + paint.descent()) / 2f
            for (i in 0 until FifteenGame.CELLS) {
                val tile = game.tileAt(i)
                if (tile == 0) continue
                val x = boardX + i % FifteenGame.SIZE * cellSize
                val y = boardY + i / FifteenGame.SIZE * cellSize
                paint.color = Color.rgb(129, 210, 253)
                canvas.drawRoundRect(x + inset, y + inset, x + cellSize - inset, y + cellSize - inset, curve, curve, paint)
                paint.color = Color.rgb(12, 24, 48)
                canvas.drawText(tile.toString(), x + cellSize / 2, y + cellSize / 2 + textOffset, paint)
            }
            if (game.won) {
                val cy = boardY + boardSize / 2
                val left = boardX + boardSize * .08f
                val right = boardX + boardSize * .92f
                paint.color = Color.rgb(13, 30, 48)
                canvas.drawRoundRect(left, cy - 44 * density, right, cy + 44 * density, curve, curve, paint)
                paint.color = Color.rgb(172, 240, 137)
                paint.textSize = min(25 * density, boardSize * .08f)
                canvas.drawText("Победа!", (left + right) / 2, cy - 4 * density, paint)
                paint.color = Color.WHITE
                paint.textSize = min(15 * density, boardSize * .05f)
                canvas.drawText("Ходов: " + game.moves, (left + right) / 2, cy + 24 * density, paint)
            }
        } finally { holder.unlockCanvasAndPost(canvas) }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean = when (event.actionMasked) {
        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_CANCEL -> true
        MotionEvent.ACTION_UP -> {
            val x = event.x - boardX
            val y = event.y - boardY
            val size = cellSize * FifteenGame.SIZE
            if (ready && x >= 0f && x < size && y >= 0f && y < size) {
                val col = (x / cellSize).toInt()
                val row = (y / cellSize).toInt()
                if (game.move(row * FifteenGame.SIZE + col)) {
                    onScoreChanged(game.moves)
                    drawGame()
                }
            }
            performClick()
            true
        }
        else -> super.onTouchEvent(event)
    }

    override fun performClick(): Boolean { super.performClick(); return true }
}
