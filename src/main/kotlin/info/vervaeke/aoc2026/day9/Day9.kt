package info.vervaeke.aoc2026.day9

import info.vervaeke.aoc2026.readLines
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

/*
| takes 2 microseconds to print.
- takes 3 microseconds to print.
F takes 5 microseconds to print.
7 takes 7 microseconds to print.
L takes 11 microseconds to print.
J takes 13 microseconds to print.
 */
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
            .filter { (coord + it) in coords } // in bounds
            .filter { it.reversed in (get(coord + it)?.links ?: emptySet()) } // known connection

        val available = directions
            .filter { (coord + it) in coords } // in bounds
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

        if (get(target) == null) {
            return true
        }

        val links = get(target)?.links ?: directions

        return links.any { target + it == source }
    }

    fun neighbours(coord: Coord): List<Coord> {
        return listOf(UP, DOWN, LEFT, RIGHT)
            .map { Coord(coord.row + it.row, coord.col + it.col) }
            .filter { it in coords }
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
        println("target length = $targetLength")
        val result: List<Coord> = dfs(mutableListOf(start), targetLength)!!

        println("targetLength = ${result.size}")
        val coordsAndSymbols: List<Pair<Coord, Symbol>> = result.mapIndexed { index: Int, current: Coord ->
            val previous: Coord = result[(index - 1 + result.size) % result.size]
            val next: Coord = result[(index + 1) % result.size]
            current to Symbol.of(setOf(previous - current, next - current))
        }

        coordsAndSymbols.forEach { (coord, symbol) -> set(coord, symbol) }
    }

    var maxDepth = 0

    fun dfs(path: MutableList<Coord>, targetLength: Int): List<Coord>? {
        val last = path.last()

        if (path.size >= targetLength) {
            if (last.l1Distance(path.first()) == 1) {
                return path
            }
            return null
        }
        if (path.size > maxDepth) {
            maxDepth = path.size
            println("Max depth: $maxDepth")
        }
        // neighbours, not out of bounds
        neighbours(last)
            // not already in path
            .filter { it !in path }
            // not blocked
            .filter { get(it) != Symbol.BLOCKED }
            // can connect to last
            .filter { canConnect(last, it - last) }
            .forEach { next ->
                path.add(next)
                val result = dfs(path, targetLength)
                if (result != null) {
                    return result
                }
                path.removeLast()
            }

        return null
    }

}

fun readGrid(resource: String) = readGrid(readLines(resource))

fun readGrid(lines: List<String>) = Grid(
    lines
        .map { line -> line.map { Symbol.of(it) }.toMutableList() })

fun main() {
    val grid = readGrid("inputs/day9.input")

    println("Part 1: ${part1(grid)}")

    println("Part 2: ${part2(grid)}")
}