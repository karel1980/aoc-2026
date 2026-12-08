package info.vervaeke.aoc2026.day8

import kotlin.math.sqrt

data class Day8Problem(val seed: String, val start: Int, val length: Int) {
    val end = start + length

    fun part1(): String {
        return (start until start + length).joinToString("") { charAt(it) }
    }

    fun charAt(position: Int): String {
        return seed[getOriginalPosition(position - 1)].toString()
    }

    fun getOriginalPosition(position: Int): Int {
        var p = position
        while (p >= seed.length) {
            p = getPreviousPosition(p)
        }

        return p
    }

    fun getPreviousPosition(p: Int): Int {
        if (p < seed.length) {
            throw IllegalArgumentException("Position $p is already in the seed range")
        }

        // 0         1         2         3         4         5         6         7         8
        // 01234567890123456789012345678901234567890123456789012345678901234567890123456789
        // abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc
        // 000001223334444555556666667777777

        //      0123
        // abcdeacb
        //   ^^^   vvv
        // abcdeacbedc
        // 01234567890
        //      011222 (step)

        val relativePosition = p - seed.length
        val step = stepNumber(p)

        val positionInStepRange = relativePosition - sumOfDigits(step)
        val sourceRange = (step..step * 2)
        val relativePositionInStepRange = sourceRange.last - positionInStepRange

        return relativePositionInStepRange
    }

    fun stepNumber(position: Int) = inverseSumOfDigits(position - seed.length)


    fun sumOfDigits(n: Int): Int {
        return n * (n + 1) / 2
    }

    fun inverseSumOfDigits(sum: Int): Int {
        return ((sqrt(1.0 + 8.0 * sum) - 1) / 2).toInt()
    }
}

fun main() {
    val day8 = Day8Problem("grbnkwpq", 1349, 16)
//    val day8 = Day8Problem("grbnkwpq", 1349L + 100000000000000L, 16)

    println("Part 1: ${day8.part1()}")
}