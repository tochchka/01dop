package ru.tochchka.androidcourse.magicball

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context),
    SurfaceHolder.Callback, SensorEventListener, Runnable {

    private val density = resources.displayMetrics.density
    private val board = Board()
    private val lock = Any()
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var usesSensor = false
    private var tiltX = 0f
    private var tiltY = 0f
    private var touchX: Float? = null
    private var touchY: Float? = null

    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.RED }
    private val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.GREEN }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    // Поток работает только пока Activity активна и поверхность создана.
    private var thread: Thread? = null
    @Volatile private var running = false
    private var surfaceReady = false
    private var activityReady = false

    init {
        holder.addCallback(this)
        isClickable = true
    }

    fun resumeGame() {
        usesSensor = accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        } ?: false
        activityReady = true
        startGame()
    }

    fun pauseGame() {
        activityReady = false
        stopGame()
        sensorManager.unregisterListener(this)
        synchronized(lock) {
            tiltX = 0f
            tiltY = 0f
            touchX = null
            touchY = null
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        synchronized(lock) { board.reset(width.toFloat(), height.toFloat()) }
        startGame()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        stopGame()
    }

    private fun startGame() {
        if (!surfaceReady || !activityReady || thread != null) return
        running = true
        thread = Thread(this, "MagicBall").also { it.start() }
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
                    synchronized(lock) {
                        val tx = touchX
                        val ty = touchY
                        val ax = if (tx != null) ((tx - board.x) / (20f * density)).coerceIn(-7f, 7f) else tiltX
                        val ay = if (ty != null) ((ty - board.y) / (20f * density)).coerceIn(-7f, 7f) else tiltY
                        board.move(ax, ay, seconds)
                        render(canvas)
                    }
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
            SystemClock.sleep(16)
        }
    }

    private fun render(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)
        for (target in board.targets) {
            canvas.drawCircle(target.x, target.y, board.targetRadius, targetPaint)
        }
        canvas.drawCircle(board.x, board.y, board.radius, ballPaint)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.textSize = 21f * density
        canvas.drawText("Счёт: ${board.score} / ${Board.TARGET_COUNT}", canvas.width - 14f * density, 25f * density, textPaint)
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 13f * density
        val hint = if (usesSensor) "Наклоняй телефон или веди пальцем" else "Веди пальцем по экрану"
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(hint, canvas.width / 2f, canvas.height - 13f * density, textPaint)
        if (board.won) {
            canvas.drawColor(Color.argb(200, 8, 24, 35))
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = Typeface.DEFAULT_BOLD
            textPaint.textSize = 34f * density
            canvas.drawText("ПОБЕДА!", canvas.width / 2f, canvas.height / 2f, textPaint)
            textPaint.textSize = 15f * density
            canvas.drawText("Нажми для новой игры", canvas.width / 2f, canvas.height / 2f + 32f * density, textPaint)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        synchronized(lock) {
            tiltX = -event.values[0]
            tiltY = event.values[1]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onTouchEvent(event: MotionEvent): Boolean {
        synchronized(lock) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    if (board.won) {
                        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                            board.reset(width.toFloat(), height.toFloat())
                            touchX = null
                            touchY = null
                        }
                    } else {
                        touchX = event.x
                        touchY = event.y
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    touchX = null
                    touchY = null
                }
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
