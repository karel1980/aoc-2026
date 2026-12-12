package info.vervaeke.aoc2026.day11

import info.vervaeke.aoc2026.readLines
import kotlin.math.max
import kotlin.math.min

fun part1(instructions: List<Instruction>): Long {
    return executeInstructions(instructions, 2026)
}

fun part2(instructions: List<Instruction>): Long {
    val ranges = simplify(instructions.asReversed().fold(setOf(Range(2026, 2026))) { acc, instruction ->
        println("Instruction: $instruction")
        val outputRanges = simplify(instruction.updateRanges(acc))
        println("output ranges")
        acc.sortedBy { it.low }.forEach {
            println("     $it")
        }
        println("input ranges")
        outputRanges.sortedBy { it.low }.forEach {
            println("     $it")
        }
        println()
        outputRanges
    })
    ranges.sortedBy { it.low }.forEach {
        println(it)
    }
    return ranges.sumOf { it.high - it.low + 1 }
}

fun executeInstructions(instructions: List<Instruction>, lng: Long): Long =
    instructions.fold(lng) { acc, instruction -> instruction.execute(acc) }

data class Range(val low: Long, val high: Long) {
    fun intersect(other: Range): Range {
        return Range(max(low, other.low), min(high, other.high))
    }

    operator fun contains(value: Long): Boolean {
        return value in low..high
    }

    companion object {
        fun of(pair: Pair<Long, Long>) = Range(pair.first, pair.second)
    }
}

sealed interface Instruction {
    fun execute(value: Long): Long
    fun updateRanges(ranges: Set<Range>): Set<Range>
}

data class IfGreaterThan(val threshold: Long, val body: Instruction) : Instruction {
    override fun execute(value: Long): Long {
        return if (value > threshold) body.execute(value) else value
    }

    override fun updateRanges(ranges: Set<Range>): Set<Range> {
        val conditionRange = Range.of(threshold + 1 to Long.MAX_VALUE)
        val notConditionRange = Range.of(Long.MIN_VALUE to threshold)

        val notMatchingCondition = ranges.map {
            notConditionRange.intersect(it)
        }
        val matchingCondition = body.updateRanges(ranges.map {
            conditionRange.intersect(it)
        }.toSet())

        return (notMatchingCondition + matchingCondition).toSet()
    }
}

fun simplify(actual: Set<Range>): Set<Range> {
    val sorted = actual.sortedBy { it.low }
    val result = mutableListOf<Range>()
    for (range in sorted) {
        if (result.isEmpty()) {
            result.add(range)
        } else {
            val last = result.last()
            if (last.high >= range.low - 1) {
                result[result.lastIndex] = Range(last.low, max(last.high, range.high))
            } else {
                result.add(range)
            }
        }
    }
    return result.filter { it.high >= it.low }.toSet()
}


data class IfLessThan(val threshold: Long, val body: Instruction) : Instruction {
    override fun execute(value: Long): Long {
        return if (value < threshold) body.execute(value) else value
    }

    override fun updateRanges(ranges: Set<Range>): Set<Range> {
        val conditionRange = Range.of(Long.MIN_VALUE to threshold - 1)
        val notConditionRange = Range.of(threshold to Long.MAX_VALUE)

        val notMatchingCondition = ranges.map {
            notConditionRange.intersect(it)
        }
        val matchingCondition = ranges.map {
            conditionRange.intersect(it)
        }.toSet()

        return (notMatchingCondition + body.updateRanges(matchingCondition)).toSet()
    }
}

data class Add(val amount: Long) : Instruction {
    override fun execute(value: Long): Long {
        return value + amount
    }

    override fun updateRanges(ranges: Set<Range>): Set<Range> {
        return ranges.map { Range(it.low - amount, it.high - amount) }.toSet()
    }
}

data class SubtractFrom(val amount: Long) : Instruction {
    override fun execute(value: Long): Long {
        return amount - value
    }

    override fun updateRanges(ranges: Set<Range>): Set<Range> {
        return ranges.map { Range(amount - it.high, amount - it.low) }.toSet()
    }
}

fun readInstructions(resource: String): List<Instruction> {
    return readLines(resource).map { parseInstruction(it) }
}

/*
examples
acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
 */
fun parseInstruction(line: String): Instruction {
    val parts = line.split(" ")
    if (parts.size == 5) {
        return toOperation(parts)
    }
    if (parts.size == 9) {
        return toConditionalInstruction(parts)
    }
    TODO("fix me")
}

private fun toOperation(parts: List<String>): Instruction {
    val op = parts[3]
    return when (op) {
        "+" -> Add(parts[4].toLong())
        "-" -> SubtractFrom(parts[2].toLong())
        else -> throw IllegalArgumentException("Unknown instruction: ${parts[3]}")
    }
}

private fun toConditionalInstruction(parts: List<String>): Instruction {
    val condition = parts[7]
    val threshold = parts[8].toLong()
    val body = toOperation(parts)
    return when (condition) {
        ">" -> IfGreaterThan(threshold, body)
        "<" -> IfLessThan(threshold, body)
        else -> throw IllegalArgumentException("Unknown condition: $condition")
    }
}

fun main() {
    println("Part 1: ${part1(readInstructions("inputs/day11.input"))}")
    println("Part 2: ${part2(readInstructions("inputs/day11.input"))}")
}