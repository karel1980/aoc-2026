package info.vervaeke.aoc2026.day10

import info.vervaeke.aoc2026.readLines
import java.util.PriorityQueue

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

    fun findBroadcastShelterDistance(region: Region): Long {
        data class State(val positions: List<Coord>, val distance: Long, val estimatedTotal: Long)

        val robots = region.robots.toList()
        val shelterDistances = precalculateShelterDistances(region)

        fun heuristic(positions: List<Coord>): Long =
            positions.maxOfOrNull { coord ->
                checkNotNull(shelterDistances[coord]) { "No shelter reachable from $coord" }
            } ?: 0L

        // each 'node' is the combination of positions of robots in the region
        val visited = mutableSetOf<List<Coord>>()
        val queue = PriorityQueue(compareBy<State> { it.estimatedTotal })
        queue.add(State(robots, 0L, heuristic(robots)))

        while (queue.isNotEmpty()) {
            val (currentPositions, distance) = queue.remove()

            if (currentPositions.all { it in region.shelters }) {
                println("All robots reached shelters with distance $distance")
                return distance
            }

            if (currentPositions !in visited) {
                visited.add(currentPositions)
                Direction.entries.forEach { direction ->
                    val updatedRobots = currentPositions.map { if (it + direction in nodes) it + direction else it }
                    val nextDistance = distance + 1
                    queue.add(State(updatedRobots, nextDistance, nextDistance + heuristic(updatedRobots)))
                }
            }
        }
        TODO("no solution found")
    }

    fun precalculateShelterDistances(region: Region): Map<Coord, Long> {
        val visited = mutableSetOf<Coord>()
        val result = mutableMapOf<Coord, Long>()
        val queue = ArrayDeque(region.shelters.map { it to 0L })

        while (queue.isNotEmpty()) {
            val (node, distance) = queue.removeFirst()

            if (node !in visited) {
                visited.add(node)
                result[node] = distance
                getNeighbors(node).forEach { neighbor ->
                    queue.add(neighbor to (distance + 1))
                }
            }
        }
        return result
    }

}

fun part1(graph: Graph): Long {
    return graph.regions.fold(1L) { acc, region -> acc * graph.findShelterDistances(region) }
}

fun part2(graph: Graph): Long {
    return graph.regions.fold(1L) { acc, region -> acc * graph.findBroadcastShelterDistance(region) }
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
    val regionRows = emptyLines.zipWithNext().map { (start, end) -> start until end }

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
    println("part 2: ${part2(graph)}")
}