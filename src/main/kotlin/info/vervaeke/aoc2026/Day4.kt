package info.vervaeke.aoc2026

class Day4(resourceName: String) {
    val input = readInput(resourceName)

    fun readInput(resourceName: String): List<String> {
        val stream = requireNotNull(javaClass.classLoader.getResourceAsStream(resourceName)) {
            "Resource not found: $resourceName"
        }
        return stream.bufferedReader().use { reader ->
            reader.readLines().map { it.trim() }
        }
    }

    fun part1(): Int =
        input.sumOf { reprintCost(it) }

    fun reprintCost(barcode: String): Int {
        val characters = barcode.toCharArray().toList()

        /*
        //
         */

        return 0
    }

    fun part2(): Int = 0
}

fun main() {
    val day4 = Day4("inputs/day4.input")

    println("Part 1: ${day4.part1()}")

    println("Part 2: ${day4.part2()}")
}