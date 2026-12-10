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
                Region(
                    robots = setOf(Coord(1, 1), Coord(1, 9), Coord(1, 17), Coord(1, 25)),
                    shelters = setOf(Coord(7, 7), Coord(7, 15), Coord(7, 23), Coord(7, 31))
                )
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

    @Test
    fun findBroadcastShelterDistance() {
        val graph = readGraph("examples/day10.input")
        assertThat(graph.regions)
            .hasSize(3)

        val distance = graph.findBroadcastShelterDistance(graph.regions[0])

        assertThat(distance)
            .isEqualTo(21)

    }

    @Test
    fun `broadcast search finds shortest path when greedy search takes a detour`() {
        val rows = listOf(
            "#############",
            "##....#..@#.#",
            "##..S.#.###.#",
            "#..#..#..#.##",
            "##..@##S.#..#",
            "#############"
        )
        val nodes = rows.flatMapIndexed { row, line ->
            line.mapIndexedNotNull { col, char -> if (char != '#') Coord(row, col) else null }
        }.toMutableSet()
        val region = Region(
            robots = setOf(Coord(1, 9), Coord(4, 4)),
            shelters = setOf(Coord(2, 4), Coord(4, 7))
        )
        val graph = Graph(nodes, buildEdges(nodes), listOf(region))

        assertThat(graph.findBroadcastShelterDistance(region)).isEqualTo(10L)
    }

    @Test
    fun precalculateShelterDistances() {
        val graph = readGraph("examples/day10.input")
        assertThat(graph.regions)
            .hasSize(3)

        val distances = graph.precalculateShelterDistances(graph.regions[0])

        assertThat(distances)
            .containsEntry(Coord(1, 1), 8L)
            .containsEntry(Coord(2, 1), 7L)
            .containsEntry(Coord(1, 9), 6L)
            .containsEntry(Coord(1, 17), 16L)
    }

    @Test
    fun part2() {
        val graph = readGraph("examples/day10.input")
        assertThat(graph.regions)
            .hasSize(3)

        val actual = part2(graph)

        assertThat(actual)
            .isEqualTo(21L * 16 * 34)

        // real: 61157184 is too low
        // real: 1883215712 is too high
    }


}