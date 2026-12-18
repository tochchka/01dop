package ru.tochchka.androidcourse.cosmicshooter

import android.app.Activity
import android.os.Bundle
import android.widget.FrameLayout

class MainActivity : Activity() {
    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = GameView(this)
        val frame = FrameLayout(this)
        frame.setOnApplyWindowInsetsListener { view, insets ->
            @Suppress("DEPRECATION")
            view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        frame.addView(game)
        setContentView(frame)
    }

    override fun onResume() {
        super.onResume()
        game.resumeGame()
    }

    override fun onPause() {
        game.pauseGame()
        super.onPause()
    }
}
