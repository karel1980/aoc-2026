package info.vervaeke.aoc2026.day9

import info.vervaeke.aoc2026.readLines
import info.vervaeke.aoc2026.day9.Direction.*

fun part1(grid: Grid): Long {
    grid.populate()
    return grid.score()
}

fun part2(grid: Grid): Long {
    grid.populate()
    grid.complete()
    return grid.score()
}

val rows = 0 until 99

data class Coord(val row: Int, val col: Int) {
    fun move(direction: Direction) = Coord(row + direction.rowOffset, col + direction.colOffset)

    fun directionTo(other: Coord): Direction? = Direction.entries.firstOrNull { move(it) == other }
}

enum class Direction(val rowOffset: Int, val colOffset: Int) {
    UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);

    val opposite: Direction
        get() = when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }
}

private val allDirections = Direction.entries.toSet()

enum class Symbol(val value: Char, val links: Set<Direction>, val baseScore: Int) {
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

        fun of(links: Set<Direction>): Symbol {
            return entries.find { it.links == links }
                ?: throw IllegalArgumentException("Unknown links: $links")
        }
    }
}

data class Graph(
    val nodes: List<Coord>,
    val edges: Map<Coord, List<Coord>>,
    val requiredNeighbours: Map<Coord, List<Coord>> = emptyMap(),
) {
    fun findCycle(start: Coord): List<Coord>? {
        require(start in edges) { "Start point is not in the graph: $start" }
        val path = mutableListOf(start)
        val visited = mutableSetOf(start)
        if (!remainingPointsCanFormCycle(path, visited)) return null

        return findCycle(path, visited)
    }

    private fun findCycle(path: MutableList<Coord>, visited: MutableSet<Coord>): List<Coord>? {
        val head = path.last()
        if (path.size == nodes.size) {
            return if (path.first() in edges.getValue(head)) path else null
        }
        if (path.size > 1 && !canCompleteCycleAfterLastMove(path, visited)) return null

        val requiredNext = requiredNeighbours[head]?.firstOrNull { it !in visited }
        val candidates = if (requiredNext != null) listOf(requiredNext)
            else edges.getValue(head).filter { it !in visited }

        for (next in candidates) {
            path.add(next)
            visited.add(next)
            val result = findCycle(path, visited)
            if (result != null) return result
            path.removeLast()
            visited.remove(next)
        }
        return null
    }

    private fun canCompleteCycleAfterLastMove(path: List<Coord>, visited: Set<Coord>): Boolean {
        val start = path.first()
        val head = path.last()
        val previousHead = path[path.lastIndex - 1]
        if (previousHead == start) return true

        fun isAvailable(point: Coord) = point !in visited || point == start || point == head

        val remainingNeighbours = edges.getValue(previousHead).filter(::isAvailable)
        for (point in remainingNeighbours) {
            if (!hasEnoughRemainingConnections(point, start, head, visited)) return false
        }

        val couldDisconnectRemainingPoints = remainingNeighbours.size >= 2
        return !couldDisconnectRemainingPoints || remainingPointsCanFormCycle(path, visited)
    }

    private fun remainingPointsCanFormCycle(path: List<Coord>, visited: Set<Coord>): Boolean {
        val start = path.first()
        val head = path.last()
        fun isAvailable(point: Coord) = point !in visited || point == start || point == head

        val reached = mutableSetOf(head)
        val pointsToCheck = ArrayDeque<Coord>()
        pointsToCheck.addLast(head)
        while (pointsToCheck.isNotEmpty()) {
            val point = pointsToCheck.removeFirst()
            if (!hasEnoughRemainingConnections(point, start, head, visited)) return false
            for (neighbour in edges.getValue(point).filter(::isAvailable)) {
                if (reached.add(neighbour)) pointsToCheck.addLast(neighbour)
            }
        }

        return reached.size == nodes.count(::isAvailable)
    }

    private fun hasEnoughRemainingConnections(
        point: Coord,
        start: Coord,
        head: Coord,
        visited: Set<Coord>,
    ): Boolean {
        val minimumConnections = if (start != head && (point == start || point == head)) 1 else 2
        val availableConnections = edges.getValue(point).count {
            it !in visited || it == start || it == head
        }
        return availableConnections >= minimumConnections
    }
}

data class Grid(val symbols: List<MutableList<Symbol?>>) {
    val rows = symbols.size
    val cols = symbols[0].size

    val coords = (0 until rows).flatMap { row -> (0 until cols).map { col -> Coord(row, col) } }

    operator fun get(coord: Coord) = symbols[coord.row][coord.col]
    operator fun set(coord: Coord, value: Symbol?) {
        symbols[coord.row][coord.col] = value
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
        for (coord in coords) {
            if (get(coord) == null && populate(coord)) updated = true
        }
        return updated
    }

    fun populate(coord: Coord): Boolean {
        val connectedDirections = allDirections
            .filter { isInBounds(coord.move(it)) }
            .filter { it.opposite in (get(coord.move(it))?.links ?: emptySet()) }

        val unknownDirections = allDirections
            .filter { isInBounds(coord.move(it)) }
            .filter { get(coord.move(it)) == null }

        val connections = when {
            connectedDirections.size == 2 -> connectedDirections.toSet()
            connectedDirections.size + unknownDirections.size == 2 ->
                connectedDirections.toSet() + unknownDirections
            else -> return false
        }
        set(coord, Symbol.of(connections))
        return true
    }

    fun canConnect(source: Coord, direction: Direction): Boolean {
        val target = source.move(direction)

        if (target.row !in 0 until rows || target.col !in 0 until cols) {
            return false
        }

        val sourceLinks = get(source)?.links ?: allDirections
        val targetLinks = get(target)?.links ?: allDirections
        return direction in sourceLinks && direction.opposite in targetLinks
    }

    private fun neighbours(coord: Coord): List<Coord> {
        return listOf(RIGHT, UP, LEFT, DOWN)
            .map { coord.move(it) }
            .filter { isInBounds(it) }
    }

    override fun toString(): String {
        return symbols.joinToString("\n") { row ->
            row.joinToString("") { it?.value?.toString() ?: "." }
        }
    }

    fun score(): Long {
        return coords.sumOf { coord ->
            val symbol = get(coord)
            if (symbol == null) 0L else scoreSymbolAtPosition(coord, symbol)
        }
    }

    private fun scoreSymbolAtPosition(coord: Coord, symbol: Symbol): Long {
        val printTime = (coord.row + 1) + (coord.col * 1000)
        return 1L * symbol.baseScore * printTime
    }

    fun complete() {
        val start = Coord(0, 0)
        val result = checkNotNull(toGraph().findCycle(start)) { "No complete loop found" }

        val coordsAndSymbols: List<Pair<Coord, Symbol>> = result.mapIndexed { index: Int, current: Coord ->
            val previous: Coord = result[(index - 1 + result.size) % result.size]
            val next: Coord = result[(index + 1) % result.size]
            current to Symbol.of(setOf(
                requireNotNull(current.directionTo(previous)),
                requireNotNull(current.directionTo(next)),
            ))
        }

        coordsAndSymbols.forEach { (coord, symbol) -> set(coord, symbol) }
    }

    fun toGraph(): Graph {
        val nodes = coords.filter { get(it) != Symbol.BLOCKED }
        val edges = nodes.associateWith { node ->
            neighbours(node)
                .filter { get(it) != Symbol.BLOCKED }
                .filter { canConnect(node, checkNotNull(node.directionTo(it))) }
        }
        val requiredNeighbours = nodes.associateWith { node ->
            allDirections.map { node.move(it) }
                .filter { it in edges.getValue(node) && get(it) != null }
        }
        return Graph(nodes, edges, requiredNeighbours)
    }
}

fun readGrid(resource: String) = readGrid(readLines(resource))

fun readGrid(lines: List<String>) = Grid(lines.map { line ->
    line.map { Symbol.of(it) }.toMutableList()
})

fun main() {
    val grid = readGrid("inputs/day9.input")
    println("Part 2: ${part2(grid)}")
}