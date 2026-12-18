package ru.tochchka.androidcourse.snake

import kotlin.random.Random

data class Cell(val x: Int, val y: Int)

class SnakeGame(private val random: Random = Random.Default) {
    companion object {
        const val GRID = 20
    }

    private val body = mutableListOf<Cell>()
    val segments: List<Cell> get() = body
    var food: Cell? = null
        private set
    var direction = Direction.RIGHT
        private set
    private var nextDirection = Direction.RIGHT
    var score = 0
        private set
    var gameOver = false
        private set
    val won: Boolean get() = food == null

    init { reset() }

    fun reset() {
        body.clear()
        body.addAll(listOf(Cell(10, 10), Cell(9, 10), Cell(8, 10)))
        direction = Direction.RIGHT
        nextDirection = direction
        score = 0
        gameOver = false
        food = placeFood()
    }

    fun turn(direction: Direction) {
        // Only one turn per step, so two rapid swipes cannot bypass the reversal check.
        if (!gameOver && !won && nextDirection == this.direction &&
            !direction.isOpposite(this.direction)
        ) nextDirection = direction
    }

    fun step() {
        if (gameOver || won) return
        direction = nextDirection
        val head = body.first()
        val next = Cell(head.x + direction.dx, head.y + direction.dy)
        val eating = next == food
        // The last cell is free after a regular step because the tail moves away.
        val collision = body.indices.any { (eating || it != body.lastIndex) && body[it] == next }
        if (next.x !in 0 until GRID || next.y !in 0 until GRID || collision) {
            gameOver = true
            return
        }
        body.add(0, next)
        if (eating) {
            score++
            food = placeFood()
        } else {
            body.removeAt(body.lastIndex)
        }
    }

    private fun placeFood(): Cell? {
        val occupied = body.toHashSet()
        val empty = mutableListOf<Cell>()
        for (y in 0 until GRID) for (x in 0 until GRID) {
            val cell = Cell(x, y)
            if (cell !in occupied) empty.add(cell)
        }
        return if (empty.isEmpty()) null else empty.random(random)
    }
}
