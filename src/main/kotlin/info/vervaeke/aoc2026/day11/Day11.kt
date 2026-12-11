package info.vervaeke.aoc2026.day11

import info.vervaeke.aoc2026.readLines

fun part1(instructions: List<Instruction>): Long {
    return executeInstructions(instructions, 2026)

}

fun executeInstructions(instructions: List<Instruction>, lng: Long): Long =
    instructions.fold(lng) { acc, instruction -> instruction.execute(acc) }

sealed interface Instruction {
    fun execute(value: Long): Long
}

data class IfGreaterThan(val threshold: Long, val body: Instruction) : Instruction {
    override fun execute(value: Long): Long {
        return if (value > threshold) body.execute(value) else value
    }
}

data class IfLessThan(val threshold: Long, val body: Instruction) : Instruction {
    override fun execute(value: Long): Long {
        return if (value < threshold) body.execute(value) else value
    }
}

data class Add(val amount: Long) : Instruction {
    override fun execute(value: Long): Long {
        return value + amount
    }
}

data class SubtractFrom(val amount: Long) : Instruction {
    override fun execute(value: Long): Long {
        return amount - value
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
    when (op) {
        "+" -> return Add(parts[4].toLong())
        "-" -> return SubtractFrom(parts[2].toLong())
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
}