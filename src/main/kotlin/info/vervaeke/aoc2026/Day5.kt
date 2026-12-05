package info.vervaeke.aoc2026

sealed interface Button {
    fun apply(displayValue: Int): Int
}

data class NumberButton(val number: Int) : Button {
    override fun apply(displayValue: Int): Int =
        if (displayValue == 0) number
        else {
            "{displayValue}{number}".toInt()
        }
}

class Day5() {
    fun part1(): Int = 0

    fun part2(): Int = 0
}

fun main() {
    val day4 = Day4("inputs/day4.input")

    println("Part 1: ${day4.part1()}")

    println("Part 2: ${day4.part2()}")
}