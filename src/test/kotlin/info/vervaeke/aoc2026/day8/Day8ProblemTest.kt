package info.vervaeke.aoc2026.day8

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class Day8ProblemTest {

    val example = Day8Problem("abcde", 60, 8)

    @Test
    fun example() {
        assertThat(example.part1())
            .isEqualTo("dceacbed")
    }

    @Test
    fun charAt() {
        assertThat(example.charAt(60)).isEqualTo("d")
    }

    @Test
    fun getOriginalPosition() {
        // abcdeacb
        //   ^^^   vvv
        // abcdeacbedc
        // 01234567890
        //      011222
        assertThat(example.getOriginalPosition(8)).isEqualTo(4)
        assertThat(example.getOriginalPosition(9)).isEqualTo(3)
        assertThat(example.getOriginalPosition(10)).isEqualTo(2)
    }

    @Test
    fun stepNumber() {
        // 0         1         2         3         4         5         6         7         8
        // 01234567890123456789012345678901234567890123456789012345678901234567890123456789
        // abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc
        // 000001223334444555556666667777777
        assertThat(example.stepNumber(5)).isEqualTo(0)
        assertThat(example.stepNumber(6)).isEqualTo(1)
        assertThat(example.stepNumber(7)).isEqualTo(1)
        assertThat(example.stepNumber(8)).isEqualTo(2)
        assertThat(example.stepNumber(9)).isEqualTo(2)
        assertThat(example.stepNumber(10)).isEqualTo(2)
        assertThat(example.stepNumber(11)).isEqualTo(3)
        assertThat(example.stepNumber(12)).isEqualTo(3)
        assertThat(example.stepNumber(13)).isEqualTo(3)
        assertThat(example.stepNumber(14)).isEqualTo(3)
    }

}