package ru.tochchka.androidcourse.snake

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (Build.VERSION.SDK_INT >= 35) {
            val root = findViewById<View>(R.id.root)
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                WindowInsets.CONSUMED
            }
            root.requestApplyInsets()
        }
        game = findViewById(R.id.game)
        val score = findViewById<TextView>(R.id.score)
        game.onScoreChanged = { score.text = getString(R.string.score, it) }
        findViewById<Button>(R.id.again).setOnClickListener { game.newGame() }
        game.newGame()
    }
    override fun onResume() { super.onResume(); game.resume() }
    override fun onPause() { game.pause(); super.onPause() }
}
