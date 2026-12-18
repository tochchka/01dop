package ru.tochchka.androidcourse.arkanoid

data class Brick(val x: Float, val y: Float, val width: Float, val height: Float, val row: Int) {
    val right get() = x + width
    val bottom get() = y + height
    val centerX get() = x + width / 2f
    val centerY get() = y + height / 2f
}
