package info.vervaeke.aoc2026

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class Day5Test {

    val day5 = Day5()

    @Nested
    inner class NumberButtonTest {
        @Test
        fun `apply number button replaces 0 with number`() {
            assertThat(NumberButton(1).press(0))
                .isEqualTo(1)
            assertThat(NumberButton(5).press(0))
                .isEqualTo(5)
        }

        @Test
        fun `apply number button appends to non-zero`() {
            assertThat(NumberButton(1).press(5))
                .isEqualTo(51)
            assertThat(NumberButton(5).press(2))
                .isEqualTo(25)
        }
    }

    @Nested
    inner class MultiplyButtonTest {
        @Test
        fun `multiplies by its factor`() {
            assertThat(MultiplyButton(2).press(5))
                .isEqualTo(10)
            assertThat(MultiplyButton(3).press(4))
                .isEqualTo(12)
        }
    }

    @Nested
    inner class DivideButtonTest {
        @Test
        fun `divides by its factor`() {
            assertThat(DivideButton(2).press(40))
                .isEqualTo(20)
            assertThat(DivideButton(2).press(41))
                .isEqualTo(20)
        }
    }

    @Nested
    inner class OctButtonTest {
        @Test
        fun `converts to octal`() {
            assertThat(OctButton().press(9))
                .isEqualTo(11)
        }
    }

    @Nested
    inner class BackspaceButtonTest {
        @Test
        fun `removes last digit`() {
            assertThat(BackspaceButton().press(123))
                .isEqualTo(12)
            assertThat(BackspaceButton().press(1))
                .isEqualTo(0)
            assertThat(BackspaceButton().press(0))
                .isEqualTo(0)
        }
    }

    @Nested
    inner class ReplaceButtonTest {
        @Test
        fun `replaces a number with another number`() {
            assertThat(ReplaceButton(3, 9).press(555))
                .isEqualTo(555)
            assertThat(ReplaceButton(5, 9).press(555))
                .isEqualTo(999)
            assertThat(ReplaceButton(2, 7).press(123))
                .isEqualTo(173)
        }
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


