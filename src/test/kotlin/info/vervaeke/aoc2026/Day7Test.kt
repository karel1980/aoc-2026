package info.vervaeke.aoc2026

import info.vervaeke.aoc2026.day7.AtInstruction
import info.vervaeke.aoc2026.day7.Coord
import info.vervaeke.aoc2026.day7.Day7
import info.vervaeke.aoc2026.day7.HalfwayInstruction
import info.vervaeke.aoc2026.day7.RelativeToInstruction
import info.vervaeke.aoc2026.day7.World
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class Day7Test {
    @Test
    fun `solves relative references backwards`() {
        val world = World(listOf(
            RelativeToInstruction("B", "A", Coord(4, -6)),
            AtInstruction("B", Coord(12, 17)),
        ))

        assertThat(world.points["A"]).isEqualTo(Coord(8, 23))
    }

    @Test
    fun `solves either endpoint from a midpoint`() {
        for (endpoint in listOf("A", "B")) {
            val world = World(listOf(
                HalfwayInstruction("M", "A", "B"),
                AtInstruction("M", Coord(10, 20)),
                AtInstruction(endpoint, Coord(12, 23)),
            ))

            val other = if (endpoint == "A") "B" else "A"
            assertThat(world.points[other]).isEqualTo(Coord(8, 17))
        }
    }

    @Test
    fun `combines equations when neither can be solved alone`() {
        val instructions = listOf(
            AtInstruction("M", Coord(10, 20)),
            HalfwayInstruction("M", "A", "B"),
            RelativeToInstruction("B", "A", Coord(4, 6)),
        )

        for (ordered in listOf(instructions, instructions.reversed())) {
            val world = World(ordered)

            assertThat(world.points).containsEntry("A", Coord(8, 17))
                .containsEntry("B", Coord(12, 23))
                .containsEntry("M", Coord(10, 20))
        }
    }

    @Test
    fun `finds determined points even when free variables cancel`() {
        val world = World(listOf(
            HalfwayInstruction("A", "B", "C"),
            HalfwayInstruction("D", "B", "C"),
            AtInstruction("D", Coord(10, 20)),
        ))

        assertThat(world.points).containsOnly(
            java.util.Map.entry("A", Coord(10, 20)),
            java.util.Map.entry("D", Coord(10, 20)),
        )
    }

    @Test
    fun `combines repeated variables in an instruction`() {
        val world = World(listOf(
            HalfwayInstruction("M", "A", "A"),
            AtInstruction("M", Coord(10, 20)),
        ))

        assertThat(world.points["A"]).isEqualTo(Coord(10, 20))
    }

    @Test
    fun `rejects contradictory constraints`() {
        assertThatThrownBy {
            World(listOf(
                AtInstruction("A", Coord(1, 2)),
                AtInstruction("A", Coord(3, 4)),
            ))
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Contradictory")
    }

    @Test
    fun `does not round fractional coordinates`() {
        assertThatThrownBy {
            World(listOf(
                AtInstruction("A", Coord(0, 0)),
                AtInstruction("B", Coord(1, 1)),
                HalfwayInstruction("M", "A", "B"),
            ))
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Non-integral")
    }

    @Test
    fun `finds X in the puzzle input`() {
        assertThat(Day7().part2()).isEqualTo("Coord(row=14327, col=13754)")
    }
}
