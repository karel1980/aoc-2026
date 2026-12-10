package info.vervaeke.aoc2026.day10

import info.vervaeke.aoc2026.readLines

data class Coord(val row: Int, val col: Int) {
    operator fun plus(direction: Direction): Coord {
        return Coord(row + direction.row, col + direction.col)
    }
}

enum class Direction(val row: Int, val col: Int) {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1)
}

data class Region(val robots: Set<Coord>, val shelters: Set<Coord>) {
    fun isSafe(): Boolean {
        return robots.isEmpty() || shelters.isNotEmpty()
    }
}

data class Graph(
    val nodes: Set<Coord>,
    val edges: Map<Coord, Set<Coord>>,
    val regions: List<Region>,
) {
    fun getNeighbors(coord: Coord): Set<Coord> {
        return edges[coord] ?: emptySet()
    }

    fun findShelterDistances(region: Region): Long {
        return region.robots.sumOf { findShelterDistance(region, it) }
    }

    fun findShelterDistance(region: Region, coord: Coord): Long {
        val visited = mutableSetOf<Coord>()
        val queue = ArrayDeque<Pair<Coord, Long>>()
        queue.add(coord to 0)

        while (queue.isNotEmpty()) {
            val (current, distance) = queue.removeFirst()

            if (current in region.shelters) {
//                println("Found shelter at $current with distance $distance")
                return distance
            }

            if (current !in visited) {
                visited.add(current)
                getNeighbors(current).forEach { neighbor ->
                    queue.add(neighbor to distance + 1)
                }
            }
        }

        println("No shelter found from $coord")
        TODO("fix me")
    }
}

fun part1(graph: Graph): Long {
    return graph.regions.fold(1) { acc, region -> acc * graph.findShelterDistances(region) }
}

fun part2(graph: Graph): Int {
    TODO()
}

fun readGraph(resourceName: String): Graph {
    val lines = readLines(resourceName)
    val robots = mutableSetOf<Coord>()
    val shelters = mutableSetOf<Coord>()
    val nodes = mutableSetOf<Coord>()

    lines.flatMapIndexed { row, line ->
        line.mapIndexed { col, char ->
            if (char != '#') {
                nodes.add(Coord(row, col))
            }
            if (char == '@') {
                robots.add(Coord(row, col))
            }
            if (char == 'S') {
                shelters.add(Coord(row, col))
            }
            Coord(row, col)
        }
    }

    val emptyLines = listOf(0) + lines.indices.filter { lines[it].trim().isEmpty() } + listOf(lines.size + 1)
    val regionRows = emptyLines.zipWithNext().map { (start, end) -> start  until end }

    val regions = regionRows.map { range ->
        Region(
            robots.filter { it.row in range }.toSet(),
            shelters.filter { it.row in range }.toSet()
        )
    }

    return Graph(nodes, buildEdges(nodes), regions)
}

fun buildEdges(nodes: MutableSet<Coord>): Map<Coord, Set<Coord>> {
    return nodes.associateWith { node ->
        Direction.entries.map<Direction, Coord> { node + it }
            .filter { it in nodes }
            .toSet()
    }
}

fun main() {
    val graph = readGraph("inputs/day10.input")
    println("part 1: ${part1(graph)}")
}