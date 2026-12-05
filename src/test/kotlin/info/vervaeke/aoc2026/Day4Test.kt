package info.vervaeke.aoc2026

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day4Test {
    val day4 = Day4("examples/day4.input")

    @Test
    fun `reads and trims input lines from a resource`() {
        assertThat(day4.input)
            .hasSize(6)
    }

    @Test
    fun `reports a missing input resource`() {
        assertThatIllegalArgumentException()
            .isThrownBy { Day4("examples/missing.input") }
            .withMessage("Resource not found: examples/missing.input")
    }

    @Test
    fun `solves part 1`() {
        assertThat(day4.part1()).isEqualTo(16)
    }

    @Disabled("Day 4 part 1 is not implemented")
    @Test
    fun `reprint cost of a line`() {
        assertThat(day4.reprintCost(day4.input[0]))
            .isEqualTo(3)
        assertThat(day4.reprintCost(day4.input[1]))
            .isEqualTo(2)
        assertThat(day4.reprintCost(day4.input[2]))
            .isEqualTo(5)
        assertThat(day4.reprintCost(day4.input[3]))
            .isEqualTo(4)
    }

    @Disabled("Day 4 part 2 is not implemented")
    @Test
    fun `solves part 2`() {
        TODO("Add a part 2 example")
    }
}
