package ru.tochchka.androidcourse.game2048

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
        findViewById<Button>(R.id.newGame).setOnClickListener { game.newGame() }
        // Android 15+ рисует экран под системными панелями при targetSdk 35.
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

    override fun onPause() {
        game.saveGame()
        super.onPause()
    }
}
