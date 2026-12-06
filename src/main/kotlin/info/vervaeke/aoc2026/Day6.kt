package info.vervaeke.aoc2026

import kotlin.math.sqrt

data class Coord(val row: Int, val col: Int) {
    operator fun plus(other: Coord) = Coord(row + other.row, col + other.col)
    operator fun minus(other: Coord) = Coord(row - other.row, col - other.col)
}

data class Grid(val rows: List<List<Int>>) {
    fun coordinatesOf(nodeId: Int): Coord {
        val row = rows.indexOfFirst { it.contains(nodeId) }
        val col = rows[row].indexOf(nodeId)
        return Coord(row, col)
    }

    val center = rows[rows.size / 2][rows[0].size / 2]

    fun mirrorHorizontal() = Grid(rows.map { it.reversed() })

    fun rotate() = Grid(
        rows[0].indices.map { c ->
            rows.indices.reversed().map { r ->
                rows[r][c]
            }
        }
    )

    fun allOrientations(): List<Grid> {
        return listOf(
            this,
            this.rotate(),
            this.rotate().rotate(),
            this.rotate().rotate().rotate(),
            this.mirrorHorizontal(),
            this.mirrorHorizontal().rotate(),
            this.mirrorHorizontal().rotate().rotate(),
            this.mirrorHorizontal().rotate().rotate().rotate(),
        )
    }

    fun isCorrectlyOriented(): Boolean {
        val offset = this.offset

        return Coord(29, 59) == offset + coordinatesOf(2)
                && Coord(56, 35) == offset + coordinatesOf(3)
    }

    val offset = Coord(47, 30) - coordinatesOf(1)
}

data class World(val connections: List<Pair<Int, Int>>) {
    val nodeIds: Set<Int> = connections.flatMap { listOf(it.first, it.second) }.toSet()
    val edges: Map<Int, List<Int>> = connections
        .flatMap { listOf(it.first to it.second, it.second to it.first) }
        .groupBy { it.first }
        .mapValues { it.value.map { it.second } }
    val cornerNodes = edges.filter { it.value.size == 2 }.keys.toList()
    val edgeNodes = edges.filter { it.value.size == 3 }.keys.toList()
    val innerNodes = edges.filter { it.value.size == 4 }.keys.toList()

    val grid = buildGrid()

    fun neighboursOf(nodeId: Int) = edges[nodeId] ?: emptyList()

    fun buildGrid(): Grid {
        val nodeCount = nodeIds.size
        val sideLength = sqrt(nodeCount.toDouble()).toInt()

        // start at the corner
        val result = mutableListOf(cornerNodes.first())
        val remaining = nodeIds.filter { it != result.first() }.toMutableList()

        while (remaining.isNotEmpty()) {
            val nextNode = determineNextNodeId(sideLength, result, remaining)
            result.add(nextNode)
//            result.chunked(sideLength)
//                .forEach { println(it.joinToString("   ")) }
            remaining.remove(nextNode)
        }

        // convert result to a square list of lists
        return Grid(result.chunked(sideLength))
    }

    fun isCorner(nodeId: Int) = cornerNodes.contains(nodeId)

    fun isEdge(nodeId: Int) = edgeNodes.contains(nodeId)

    fun isInner(nodeId: Int) = innerNodes.contains(nodeId)

    private fun determineNextNodeId(
        sideLength: Int,
        result: MutableList<Int>,
        remaining: MutableList<Int>,
    ): Int {
        val row = result.size / sideLength
        val col = result.size % sideLength

        val neighbours = listOfNotNull(
            if (col > 0) result.last() else null, // left neighbour
            if (row > 0) result[result.size - sideLength] else null // top neighbour
        )

        val top = row == 0
        val bottom = row == sideLength - 1
        val left = col == 0
        val right = col == sideLength - 1

        val isCorner = (top || bottom) && (left || right)
        val isEdge = (top || bottom || left || right) && !isCorner

//        println("now we are at (${row}, ${col})")
//        println("My known neighbours are: ${neighbours.joinToString(", ")}")
        val candidates = when {
            isCorner -> {
//                println("this is a corner position")
                cornerNodes
            }

            isEdge -> {
//                println("this is an edge position")
                edgeNodes
            }

            else -> {
//                println("this is an innner element")
                innerNodes
            }
        }
//        println("There are ${candidates.size} candidates: ${candidates.joinToString(", ")}")

        val result = candidates
            .filter { it in remaining }
            .first { candidate ->
                neighbours.all { it in neighboursOf(candidate) }
            }
//        println("I have selected $result as the next node. It has the following neighbours: ${neighboursOf(result).joinToString(", ")}")
        return result
    }


}

class Day6(inputResource: String = "inputs/day6.input") {
    val input = readLines(inputResource)
    val connections = getConnections(input)
    val world = World(connections)

    fun part1() = world.grid.center

    fun part2(): Coord {
        return world.grid.allOrientations().first {
            it.isCorrectlyOriented()
        }.let {
            it.offset + it.coordinatesOf(2026)
        }
    }

    fun getConnections(input: List<String>): List<Pair<Int, Int>> {
        return input.flatMap {
            val parts = it.split("-")
            val sourceId = parts[0].toInt()
            parts[1].split(",").map {
                sourceId to it.toInt()
            }.toList()
        }
    }
}

fun main() {
    val day6 = Day6()

    println(
        "Part 1: ${
            day6.part1()
        }"
    )

    println(
        "Part 2: ${
            day6.part2()
        }"
    )
}