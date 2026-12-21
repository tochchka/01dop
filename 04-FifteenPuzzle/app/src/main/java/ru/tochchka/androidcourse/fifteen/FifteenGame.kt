package ru.tochchka.androidcourse.fifteen

import kotlin.math.abs
import kotlin.random.Random

class FifteenGame(private val random: Random = Random.Default) {
    companion object {
        const val SIZE = 4
        const val CELLS = SIZE * SIZE
    }
    private val tiles = IntArray(CELLS)
    private var blank = CELLS - 1
    var moves = 0
        private set
    val won: Boolean get() = (0 until CELLS - 1).all { tiles[it] == it + 1 } && blank == CELLS - 1

    init { shuffle() }

    fun tileAt(index: Int): Int = tiles[index]

    fun shuffle() {
        for (i in 0 until CELLS - 1) tiles[i] = i + 1
        blank = CELLS - 1
        tiles[blank] = 0
        var previousBlank = -1
        // The puzzle remains solvable because it is shuffled only by legal moves.
        repeat(121) {
            val choices = (0 until CELLS).filter { isAdjacent(it) && it != previousBlank }
            val chosen = choices.random(random)
            previousBlank = blank
            swap(chosen)
        }
        if (won) swap(blank - 1)
        moves = 0
    }

    fun move(index: Int): Boolean {
        if (index !in 0 until CELLS || !isAdjacent(index) || won) return false
        swap(index)
        moves++
        return true
    }

    private fun isAdjacent(index: Int): Boolean =
        abs(index / SIZE - blank / SIZE) + abs(index % SIZE - blank % SIZE) == 1

    private fun swap(index: Int) {
        tiles[blank] = tiles[index]
        tiles[index] = 0
        blank = index
    }
}
