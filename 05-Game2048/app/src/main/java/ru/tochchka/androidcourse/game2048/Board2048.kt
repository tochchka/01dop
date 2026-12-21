package ru.tochchka.androidcourse.game2048

import kotlin.random.Random

enum class Direction { LEFT, RIGHT, UP, DOWN }

class Board2048(private val random: Random = Random.Default) {
    val cells = IntArray(16)
    var score = 0
        private set
    var won = false
        private set
    var lost = false
        private set

    fun reset() {
        cells.fill(0)
        score = 0
        won = false
        lost = false
        addRandomTile()
        addRandomTile()
    }

    fun restore(values: IntArray, savedScore: Int, savedWon: Boolean, savedLost: Boolean) {
        require(values.size == 16)
        values.copyInto(cells)
        score = savedScore
        won = savedWon || cells.any { it >= 2048 }
        lost = savedLost || (!won && !canMove())
    }

    private fun addRandomTile() {
        val empty = cells.indices.filter { cells[it] == 0 }
        if (empty.isNotEmpty()) {
            val position = empty[random.nextInt(empty.size)]
            cells[position] = if (random.nextInt(10) == 0) 4 else 2
        }
    }

    private fun position(direction: Direction, line: Int, offset: Int): Int =
        when (direction) {
            Direction.LEFT -> line * 4 + offset
            Direction.RIGHT -> line * 4 + (3 - offset)
            Direction.UP -> offset * 4 + line
            Direction.DOWN -> (3 - offset) * 4 + line
        }

    fun move(direction: Direction): Boolean {
        if (won || lost) return false
        val before = cells.copyOf()
        for (line in 0 until 4) {
            val positions = IntArray(4) { position(direction, line, it) }
            val numbers = positions.map { cells[it] }.filter { it != 0 }
            val output = IntArray(4)
            var i = 0
            var out = 0
            while (i < numbers.size) {
                val value = numbers[i]
                if (i + 1 < numbers.size && value == numbers[i + 1]) {
                    output[out++] = 2 * value
                    score += 2 * value
                    i += 2 // Обе плитки уже использованы в этом ходе.
                } else {
                    output[out++] = value
                    i++
                }
            }
            for (p in positions.indices) cells[positions[p]] = output[p]
        }
        val changed = !before.contentEquals(cells)
        if (changed) addRandomTile()
        won = cells.any { it >= 2048 }
        lost = !won && !canMove()
        return changed
    }

    fun canMove(): Boolean {
        for (row in 0 until 4) {
            for (col in 0 until 4) {
                val i = row * 4 + col
                if (cells[i] == 0) return true
                if (col < 3 && cells[i] == cells[i + 1]) return true
                if (row < 3 && cells[i] == cells[i + 4]) return true
            }
        }
        return false
    }
}
