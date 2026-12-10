package info.vervaeke.aoc2026.day10

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class Day10Test {

    @Test
    fun readGraph() {
        val graph = readGraph("inputs/day10.input")

        assertThat(graph.nodes)
            .contains(Coord(1, 1))

        assertThat(graph.edges)
            .containsEntry(Coord(1, 1), setOf(Coord(1, 2), Coord(2, 1)))

        assertThat(graph.regions)
            .contains(
                Region(robots=setOf(Coord(1, 1), Coord(1, 9), Coord(1, 17), Coord(1, 25)), shelters=setOf(Coord(7, 7), Coord(7, 15), Coord(7, 23), Coord(7, 31)))
            )
        assertThat(graph.regions[0].robots)
            .contains(Coord(1, 1))

        assertThat(graph.regions[0].shelters)
            .contains(Coord(7, 7))
    }

    @Test
    fun findShelterDistance() {
        val graph = readGraph("examples/day10.input")
        assertThat(graph.regions)
            .hasSize(3)

        val distance = graph.findShelterDistance(graph.regions[0], Coord(1, 1))

        assertThat(distance)
            .isEqualTo(8)

    }

    @Test
    fun findShelterDistances() {
        val graph = readGraph("examples/day10.input")
        assertThat(graph.regions)
            .hasSize(3)

        val regionTotal = graph.findShelterDistances(graph.regions[0])
        assertThat(regionTotal)
            .isEqualTo(28)
    }

 @Test
    fun part1() {
        val graph = readGraph("examples/day10.input")
        assertThat(graph.regions)
            .hasSize(3)

        val actual = part1(graph)

        assertThat(actual)
            .isEqualTo(48384)
    }



}