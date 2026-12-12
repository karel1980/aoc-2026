package info.vervaeke.aoc2026.day11

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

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

    @Test
    fun `part2 example`() {
        val instructions = readInstructions("examples/day11.input")
        val result = part2(instructions)

        assertThat(result)
            .isEqualTo(40L)
    }

    @Test
    fun intersect() {
        val range1 = Range.of(100L to 200L)
        val range2 = Range.of(150L to 250L)

        assertThat(range1.intersect(range2))
            .isEqualTo(Range.of(150L to 200L))
    }

    @Test
    fun simplify() {
        val ranges = setOf(
            Range.of(100L to 200L),
            Range.of(150L to 250L),
            Range.of(300L to 400L),
            Range.of(200L to 100L),
        )

        assertThat(simplify(ranges))
            .isEqualTo(setOf(Range.of(100L to 250L), Range.of(300L to 400L)))
    }

    @ParameterizedTest
    @MethodSource
    fun updateRanges(spec: String, inputRange: Range, outputRanges: Set<Range>, simplified: Set<Range>) {
        val instruction = parseInstruction(spec)

        val actual = instruction.updateRanges(setOf(inputRange))

        assertThat(actual)
            .isEqualTo(outputRanges)
        assertThat(simplify(actual))
            .isEqualTo(simplified)
    }

    companion object {
        @JvmStatic
        fun updateRanges() = listOf(
//            arrayOf(
//                "acc = acc + 100",
//                Range.of(500L to 1500L),
//                setOf(Range.of(400L to 1400L)),
//                setOf(Range.of(400L to 1400L)),
//            ),
//            arrayOf(
//                "acc = 100 - acc",
//                Range.of(500L to 1500L),
//                setOf(Range.of(-1400L to -400L)),
//                setOf(Range.of(-1400L to -400L)),
//            ),
//            arrayOf(
//                "acc = acc + 100 if acc > 1000",
//                Range.of(500L to 1500L),
//                setOf(Range.of(500L to 1000L), Range.of(901L to 1400L)),
//                setOf(Range.of(500L to 1400L)),
//            ),
            arrayOf(
                "acc = acc + 100 if acc > 50",
                Range.of(0L to 1500L),
                setOf(Range.of(0L to 50L), Range.of(-49L to 1400L)),
                setOf(Range.of(-49L to 1400L)),
            ),
//            arrayOf(
//                "acc = acc + 100 if acc < 1000",
//                Range.of(500L to 1500L),
//                setOf(Range.of(400L to 899L), Range.of(1000L to 1500L)),
//                setOf(Range.of(400L to 899L), Range.of(1000L to 1500L)),
//            ),
//            arrayOf(
//                "acc = 100 - acc if acc > 1000",
//                Range.of(500L to 1500L),
//                setOf(Range.of(500L to 1000L), Range.of(-1400L to -901L)),
//                setOf(Range.of(500L to 1000L), Range.of(-1400L to -901L)),
//            ),
//            arrayOf(
//                "acc = 100 - acc if acc < 1000",
//                Range.of(500L to 1500L),
//                setOf(Range.of(1000L to 1500L), Range.of(-899L to -400L)),
//                setOf(Range.of(1000L to 1500L), Range.of(-899L to -400L)),
//            ),

        )
    }
}