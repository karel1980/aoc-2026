package info.vervaeke.aoc2026

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day5Test {

    val day5 = Day5()

    @Test
    fun `apply number button replaces 0 with number`() {
        assertThat(NumberButton(1).apply(0))
            .isEqualTo(1)
        assertThat(NumberButton(5).apply(0))
            .isEqualTo(5)
    }

    @Disabled("part 2 not implemented yet")
    @Test
    fun part1() {
        assertEquals(133, day5.part1())
    }

    @Disabled("part 2 not implemented yet")
    @Test
    fun part2() {
        assertEquals(204, day5.part2())
    }
}

