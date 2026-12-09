package info.vervaeke.aoc2026.day9

import info.vervaeke.aoc2026.readLines
import java.nio.charset.StandardCharsets
import kotlin.math.abs

fun part1(grid: Grid): Long {
    grid.populate()
    return grid.score()
}

fun part2(grid: Grid): Long {
    grid.populate()
    grid.complete()
    return grid.score()
}

fun part2Again(grid: Grid): Long {
    val graph = grid.toGraph()
    TODO()
}

data class Coord(val row: Int, val col: Int) {
    val reversed
        get() = Coord(-row, -col)

    operator fun plus(other: Coord) = Coord(row + other.row, col + other.col)
    operator fun minus(other: Coord) = Coord(row - other.row, col - other.col)
    fun l1Distance(other: Coord): Int {
        return abs(row - other.row) + abs(col - other.col)
    }
}

val UP = Coord(-1, 0)
val DOWN = Coord(1, 0)
val LEFT = Coord(0, -1)
val RIGHT = Coord(0, 1)

val directions = setOf(UP, DOWN, LEFT, RIGHT)

enum class Symbol(val value: Char, val links: Set<Coord>, val baseScore: Int) {
    DOWN_LEFT('7', setOf(DOWN, LEFT), 7),
    DOWN_RIGHT('F', setOf(DOWN, RIGHT), 5),
    UP_LEFT('J', setOf(UP, LEFT), 13),
    UP_RIGHT('L', setOf(UP, RIGHT), 11),
    HORIZONTAL('-', setOf(LEFT, RIGHT), 3),
    VERTICAL('|', setOf(UP, DOWN), 2),
    BLOCKED('#', emptySet(), 0);

    companion object {
        fun of(char: Char): Symbol? {
            return entries.find { it.value == char }
                ?: if (char == '.') null else throw IllegalArgumentException("Unknown symbol: $char")
        }

        fun of(links: Set<Coord>): Symbol {
            return entries.find { it.links == links }
                ?: throw IllegalArgumentException("Unknown links: $links")
        }
    }

}

data class Graph(val nodes: List<Coord>, val edges: Map<Coord, MutableList<Coord>>) {

}

data class Grid(val symbols: List<MutableList<Symbol?>>) {
    val originalSymbols = symbols.map { it.toMutableList() }
    val rows = symbols.size
    val cols = symbols[0].size

    val coords = (0 until rows).flatMap { row -> (0 until cols).map { col -> Coord(row, col) } }

    operator fun get(coord: Coord) = symbols[coord.row][coord.col]
    operator fun get(row: Int, col: Int) = symbols[row][col]
    operator fun set(coord: Coord, value: Symbol?) {
        symbols[coord.row][coord.col] = value
    }

    operator fun set(row: Int, col: Int, value: Symbol?) {
        symbols[row][col] = value
    }

    private fun isInBounds(coord: Coord) = coord.row in 0 until rows && coord.col in 0 until cols

    fun populate() {
        var updated = true
        while (updated) {
            updated = populateOneRound()
        }
    }

    fun populateOneRound(): Boolean {
        var updated = false
        coords
            .filter { get(it) == null }
            .forEach { coord ->
                updated = populate(coord) || updated
            }
        return updated
    }

    fun populate(coord: Coord): Boolean {
        val certain = directions
            .filter { isInBounds(coord + it) } // in bounds
            .filter { it.reversed in (get(coord + it)?.links ?: emptySet()) } // known connection

        val available = directions
            .filter { isInBounds(coord + it) } // in bounds
            .filter { get(coord + it) == null } // unknown connection

        if (certain.size == 2) {
            set(coord, Symbol.of(certain.toSet()))
            return true
        }

        if (certain.size + available.size == 2) {
            set(coord, Symbol.of(certain.toSet() + available.toSet()))
            return true
        }

        return false
    }

    fun canConnect(source: Coord, direction: Coord): Boolean {
        val target = Coord(source.row + direction.row, source.col + direction.col)

        if (target.row !in 0 until rows || target.col !in 0 until cols) {
            return false
        }

        val sourceLinks = get(source)?.links ?: directions
        val targetLinks = get(target)?.links ?: directions
        return direction in sourceLinks && direction.reversed in targetLinks
    }

    fun neighbours(coord: Coord): List<Coord> {
        return listOf(RIGHT, UP, LEFT, DOWN)
            .map { Coord(coord.row + it.row, coord.col + it.col) }
            .filter { isInBounds(it) }
    }

    fun print() {
        symbols.forEach { row ->
            println(row.joinToString("") { it?.value?.toString() ?: "." })
        }
        println()
    }

    override fun toString(): String {
        return symbols.joinToString("\n") { row ->
            row.joinToString("") { it?.value?.toString() ?: "." }
        }
    }

    fun score(): Long {
        return score(
            coords
                .filter { get(it) != null }
                .map { it to get(it)!! }
        )
    }

    fun score(pairs: List<Pair<Coord, Symbol>>) = pairs.fold(0L) { acc, (coord, symbol) ->
        acc + scoreSymbolAtPosition(coord, symbol)
    }

    fun scoreSymbolAtPosition(coord: Coord, symbol: Symbol): Long {
        val printTime = (coord.row + 1) + (coord.col * 1000)
        return 1L * symbol.baseScore * printTime
    }

    fun complete() {
        val start = Coord(0, 0)
        val targetLength = coords.count { get(it) != Symbol.BLOCKED }
//        println("target length = $targetLength")
        val result: List<Coord> = dfs(mutableListOf(start), targetLength)!!

//        println("targetLength = ${result.size}")
        val coordsAndSymbols: List<Pair<Coord, Symbol>> = result.mapIndexed { index: Int, current: Coord ->
            val previous: Coord = result[(index - 1 + result.size) % result.size]
            val next: Coord = result[(index + 1) % result.size]
            current to Symbol.of(setOf(previous - current, next - current))
        }

        coordsAndSymbols.forEach { (coord, symbol) -> set(coord, symbol) }
    }

    var maxDepth = 0
    val reader = System.`in`.bufferedReader(StandardCharsets.UTF_8)

    fun dfs(path: MutableList<Coord>, targetLength: Int): List<Coord>? {
        val visited = path.toMutableSet()
        val graph = toGraph().takeIf { it.nodes.size == targetLength }
        if (graph != null && path.size < targetLength && !remainingGraphIsValid(path, visited, graph)) {
            return null
        }
        return dfs(path, targetLength, visited, graph)
    }

    private fun dfs(
        path: MutableList<Coord>,
        targetLength: Int,
        visited: MutableSet<Coord>,
        graph: Graph?,
    ): List<Coord>? {
//        println("DFS: ${path.size} / $targetLength")
//        reader.readLine()
        val last = path.last()

        if (path.size >= targetLength) {
            if (last.l1Distance(path.first()) == 1 && canConnect(last, path.first() - last)) {
                return path
            }
            return null
        }
        if (graph != null && path.size > 1 && !canStillComplete(path, visited, graph)) {
            return null
        }
        if (path.size > maxDepth) {
            maxDepth = path.size
//            println(renderWithPath(path))
            println("Max depth: $maxDepth")
        }

        val forcedNext = checkForcedNext(path, visited)
        if (forcedNext != null) {
            path.add(forcedNext)
            visited.add(forcedNext)
            val result = dfs(path, targetLength, visited, graph)
            if (result != null) {
                return result
            }
            path.removeLast()
            visited.remove(forcedNext)
        } else {

            // neighbours, not out of bounds
            neighbours(last)
                // not already in path
                .filter { it !in visited }
                // not blocked
                .filter { get(it) != Symbol.BLOCKED }
                // can connect to last
                .filter { canConnect(last, it - last) }
                .forEach { next ->
                    path.add(next)
                    visited.add(next)
                    val result = dfs(path, targetLength, visited, graph)
                    if (result != null) {
                        return result
                    }
                    path.removeLast()
                    visited.remove(next)
                }

        }
        return null
    }

    private fun canStillComplete(path: List<Coord>, visited: Set<Coord>, graph: Graph): Boolean {
        val start = path.first()
        val head = path.last()
        val previous = path[path.lastIndex - 1]
        if (previous == start) return true

        fun isAvailable(point: Coord) = point !in visited || point == start || point == head

        val affected = graph.edges.getValue(previous).filter(::isAvailable)
        for (point in affected) {
            val requiredLinks = if (point == start || point == head) 1 else 2
            if (graph.edges.getValue(point).count(::isAvailable) < requiredLinks) return false
        }

        // Removing the previous head can only disconnect the graph if it had multiple remaining neighbours.
        return affected.size < 2 || remainingGraphIsValid(path, visited, graph)
    }

    private fun remainingGraphIsValid(path: List<Coord>, visited: Set<Coord>, graph: Graph): Boolean {
        val start = path.first()
        val head = path.last()
        fun isAvailable(point: Coord) = point !in visited || point == start || point == head

        val reached = mutableSetOf(head)
        val pending = ArrayDeque<Coord>()
        pending.addLast(head)
        while (pending.isNotEmpty()) {
            val point = pending.removeFirst()
            val availableNeighbours = graph.edges.getValue(point).filter(::isAvailable)
            val requiredLinks = if (point == start && point == head) 2
                else if (point == start || point == head) 1 else 2
            if (availableNeighbours.size < requiredLinks) return false
            for (neighbour in availableNeighbours) {
                if (reached.add(neighbour)) pending.addLast(neighbour)
            }
        }

        return reached.size == graph.nodes.count(::isAvailable)
    }

    private fun checkForcedNext(path: List<Coord>, visited: Set<Coord>): Coord? {
        val head = path.last()
        directions.filter { isInBounds(head + it) }
            .forEach { dir ->
                val candidate = head + dir
                val n: Symbol? = get(candidate)
                if (n != null && candidate !in visited && dir.reversed in n.links && canConnect(head, dir)) {
                    return candidate
                }
            }
        return null
    }

    private fun renderWithPath(path: MutableList<Coord>): String {
        val render = symbols.map { row -> row.map { it?.value ?: '.' }.toMutableList() }
        path.forEachIndexed { index, coord ->
            render[coord.row][coord.col] = (index % 10).digitToChar()
        }
        println(symbols.size * symbols[0].size)
        return render.take(40).joinToString("\n") { row -> row.joinToString("") }
    }

    fun toGraph(): Graph {
        val nodes = coords.filter { get(it) != Symbol.BLOCKED }
        val edges = nodes.associateWith { node ->
            neighbours(node)
                .filter { get(it) != Symbol.BLOCKED }
                .filter { canConnect(node, it - node) }
                .toMutableList()
        }
        return Graph(nodes, edges)
    }

}

fun readGrid(resource: String) = readGrid(readLines(resource))

fun readGrid(lines: List<String>) = Grid(
    lines
        .map { line -> line.map { Symbol.of(it) }.toMutableList() })

fun analyse(grid: Grid) {
    grid.populate()
    println(grid)
}

fun main() {
    val grid = readGrid("inputs/day9.input")

//    analyse(grid)
//    println("Part 1: ${part1(grid)}")
    println("Part 2: ${part2(grid)}")


}