package ru.tochchka.androidcourse.arkanoid

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button

class MainActivity : Activity() {
    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        game = findViewById(R.id.gameView)
        val pause = findViewById<Button>(R.id.pause)
        findViewById<Button>(R.id.newGame).setOnClickListener {
            game.newGame(false)
            pause.setText(R.string.pause)
        }
        findViewById<Button>(R.id.challenge).setOnClickListener {
            game.newGame(true)
            pause.setText(R.string.pause)
        }
        pause.setOnClickListener {
            pause.setText(if (game.changePause()) R.string.resume else R.string.pause)
        }
        if (android.os.Build.VERSION.SDK_INT >= 35) {
            val root = findViewById<View>(R.id.root)
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                insets
            }
            root.requestApplyInsets()
        }
    }

    override fun onResume() { super.onResume(); game.resumeDrawing() }
    override fun onPause() { game.pauseDrawing(); super.onPause() }
}
