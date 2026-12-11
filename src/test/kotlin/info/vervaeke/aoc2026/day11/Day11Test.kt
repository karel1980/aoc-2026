package info.vervaeke.aoc2026.day11

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class Day11Test {
    @Test
    fun testPart1() {
        val instructions = readInstructions("examples/day11.input")
        val result = part1(instructions)

        assertThat(result)
            .isEqualTo(3545L)
    }

    @Test
    fun producing2026() {
        val instructions = readInstructions("examples/day11.input")
        assertThat(executeInstructions(instructions, 412L))
            .isEqualTo(2026L)
        assertThat(executeInstructions(instructions, 424L))
            .isEqualTo(2026L)
    }


}