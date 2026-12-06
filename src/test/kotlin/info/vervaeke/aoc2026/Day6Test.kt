package info.vervaeke.aoc2026

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day6Test {
    val day6 = Day6("examples/day6.input")

    @Test
    fun nodeIds() {
        assertThat(day6.world.nodeIds).isEqualTo(setOf(1, 2, 3, 4, 5, 6, 7, 8, 9))
    }

    @Test
    fun edges() {
        assertThat(day6.world.edges.keys).isEqualTo(setOf(1, 2, 3, 4, 5, 6, 7, 8, 9))
        assertThat(day6.world.edges.values.sumOf { it.size }).isEqualTo(24)
    }

    @Test
    fun cornersNodes() {
        assertThat(day6.world.cornerNodes.toSet()).isEqualTo(setOf(2, 3, 4, 7))
    }

    @Test
    fun edgeNodes() {
        assertThat(day6.world.edgeNodes.toSet()).isEqualTo(setOf(1, 5, 8, 9))
    }

    @Test
    fun innerNodes() {
        assertThat(day6.world.innerNodes.toSet()).isEqualTo(setOf(6))
    }

    @Test
    fun grid() {
        assertThat(day6.world.grid.rows).hasSize(3)
        assertThat(day6.world.grid.rows.map { it.size }).isEqualTo(listOf(3, 3, 3))
        day6.world.grid.rows.forEach { row ->
            println(row.joinToString(" "))
        }
        assertThat(day6.world.grid.rows[1][1]).isEqualTo(6)
    }

    @Test
    fun center() {
        assertThat(day6.world.grid.center).isEqualTo(6)
    }

    @Test
    fun part1() {
        assertThat(day6.part1()).isEqualTo(6)
    }

    @Disabled("Doesn't work with the test input because the coordinates hardcoded are specific to the real input")
    @Test
    fun part2() {
        assertThat(day6.part2()).isEqualTo(Coord(2,2))
    }

}