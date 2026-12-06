package info.vervaeke.aoc2026.day7

import info.vervaeke.aoc2026.readLines
import org.knowm.xchart.VectorGraphicsEncoder
import org.knowm.xchart.XYChartBuilder
import org.knowm.xchart.style.markers.SeriesMarkers
import java.io.File
import java.math.BigInteger

data class World(val instructions: List<Instruction>) {
    val points = mutableMapOf<String, Coord>()

    init {
        val relations = combineInstructions()
        simplifySharedUnknowns(relations)
        recordDeterminedPoints(relations)
    }

    private fun combineInstructions(): Map<String, Equation> {
        val relations = sortedMapOf<String, Equation>()
        for (instruction in instructions) {
            val equation = instruction.toEquation()
            simplifyUsingEarlierInstructions(equation, relations)
            require(equation.pointNames.isNotEmpty() || equation.isZero()) {
                "Contradictory instruction: $instruction"
            }
            equation.firstPoint()?.let { point ->
                relations[point] = equation
            }
        }
        return relations
    }

    private fun simplifyUsingEarlierInstructions(
        equation: Equation,
        earlierRelations: Map<String, Equation>,
    ) {
        while (true) {
            val point = equation.firstPoint() ?: return
            val earlierRelation = earlierRelations[point] ?: return
            equation.eliminate(point, earlierRelation)
        }
    }

    private fun simplifySharedUnknowns(relations: Map<String, Equation>) {
        for ((point, equation) in relations.entries.reversed()) {
            val otherPoints = equation.pointNames.sorted().filter { it != point }
            for (otherPoint in otherPoints) {
                val otherRelation = relations[otherPoint] ?: continue
                // Shared unknowns can cancel even when neither relation determines a point alone.
                equation.eliminate(otherPoint, otherRelation)
            }
        }
    }

    private fun recordDeterminedPoints(relations: Map<String, Equation>) {
        for ((point, equation) in relations) {
            equation.determinedCoordinate()?.let { coordinate ->
                points[point] = coordinate
            }
        }
    }
}

private class Equation(
    terms: List<Pair<String, Int>>,
    offset: Coord = Coord(0, 0),
) {
    private val coefficients = mutableMapOf<String, BigInteger>()
    private var row = offset.row.toBigInteger()
    private var col = offset.col.toBigInteger()
    val pointNames: Set<String>
        get() = coefficients.keys

    init {
        for ((variable, coefficient) in terms) {
            setCoefficient(variable, (coefficients[variable] ?: BigInteger.ZERO) + coefficient.toBigInteger())
        }
        removeCommonFactor()
    }

    private fun setCoefficient(variable: String, coefficient: BigInteger) {
        if (coefficient == BigInteger.ZERO) coefficients.remove(variable)
        else coefficients[variable] = coefficient
    }

    fun eliminate(point: String, other: Equation) {
        val commonFactor = coefficients.getValue(point).gcd(other.coefficients.getValue(point))
        val ownMultiplier = other.coefficients.getValue(point) / commonFactor
        val otherMultiplier = coefficients.getValue(point) / commonFactor

        // Match the point's coefficients before subtracting, so no fractions are needed.
        coefficients.replaceAll { _, coefficient -> coefficient * ownMultiplier }
        for ((name, coefficient) in other.coefficients) {
            setCoefficient(name, (coefficients[name] ?: BigInteger.ZERO) - otherMultiplier * coefficient)
        }
        row = row * ownMultiplier - other.row * otherMultiplier
        col = col * ownMultiplier - other.col * otherMultiplier
        removeCommonFactor()
    }

    private fun removeCommonFactor() {
        val divisor = coefficients.values.fold(row.gcd(col)) { commonFactor, coefficient ->
            commonFactor.gcd(coefficient)
        }
        if (divisor <= BigInteger.ONE) return
        coefficients.replaceAll { _, coefficient -> coefficient / divisor }
        row /= divisor
        col /= divisor
    }

    fun isZero() = row == BigInteger.ZERO && col == BigInteger.ZERO

    fun firstPoint(): String? = pointNames.minOrNull()

    fun determinedCoordinate(): Coord? {
        if (pointNames.size != 1) return null
        val divisor = coefficients.values.single()
        return Coord(divideExactly(row, divisor), divideExactly(col, divisor))
    }

    private fun divideExactly(value: BigInteger, divisor: BigInteger): Int {
        val (quotient, remainder) = value.divideAndRemainder(divisor)
        require(remainder == BigInteger.ZERO) { "Non-integral coordinate: $value/$divisor" }
        return quotient.intValueExact()
    }
}

private fun Instruction.toEquation(): Equation = when (this) {
    is AtInstruction -> Equation(listOf(id to 1), coord)
    is RelativeToInstruction -> Equation(listOf(id to 1, reference to -1), target)
    is HalfwayInstruction -> Equation(listOf(id to 2, a to -1, b to -1))
}

class Day7(inputResource: String = "inputs/day7.input") {
    val input = readLines(inputResource)

    fun part1(): String {
        val instructions = parseInstructions(input)
        val world = World(instructions)
        return world.points["SHOVEL"].toString()
    }

    fun part2(): String {
        val instructions = parseInstructions(input)
        val world = World(instructions)
        return world.points.getValue("X").toString()
    }

    private fun printVariableRelationsAsGraphViz(
        instructions: List<Instruction>,
        outputFile: String
    ) {
        val file = File(outputFile)
        file.writeText("graph G {\n")

        instructions.forEach { instruction ->
            instruction.variables.forEachIndexed { i, v1 ->
                instruction.variables
                    .forEachIndexed { j, v2 ->
                        if (i < j) {
                            file.appendText("    \"$v1\" -- \"$v2\";\n")
                        }
                    }
            }
        }
        file.appendText("}")
    }

    private fun instructionsFor(
        instructions: List<Instruction>,
        nodeId: String
    ) {
        instructions.filter { nodeId in it.variables }.forEach {
            println("Instruction for $nodeId: $it")
        }
    }

    private fun writeImagePlottingAllPoints(
        values: Collection<Coord>,
        filePath: String,
    ) {
        val xData = values.map { it.col }
        val yData = values.map { it.row }

        val chart = XYChartBuilder()
            .width(1200)
            .height(800)
            .title("Scatter Plot")
            .xAxisTitle("X")
            .yAxisTitle("Y")
            .build()

        val series = chart.addSeries("Points", xData, yData)
        series.marker = SeriesMarkers.CIRCLE
        series.lineStyle = org.knowm.xchart.style.lines.SeriesLines.NONE

        VectorGraphicsEncoder.saveVectorGraphic(
            chart,
            filePath.removeSuffix(".svg"),
            VectorGraphicsEncoder.VectorGraphicsFormat.SVG
        )
    }


    fun parseInstructions(input: List<String>): List<Instruction> {
        return input.map { line ->
            atPattern(line) ?: relativePattern(line) ?: halfwayPattern(line)
            ?: throw IllegalArgumentException("Invalid instruction: $line")
        }
    }

}

// patttern 1: "A is at 10606,13707"
fun atPattern(line: String) = Regex("(\\w+) is at (\\d+),(\\d+)").matchEntire(line)
    ?.let { match ->
        val (id, row, col) = match.destructured
        AtInstruction(id, Coord(row.toInt(), col.toInt()))
    }

// pattern 2: "B is +17,-161 from A
fun relativePattern(line: String) = Regex("(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)").matchEntire(line)
    ?.let { match ->
        val (id, rowOffset, colOffset, reference) = match.destructured
        RelativeToInstruction(id, reference, Coord(rowOffset.toInt(), colOffset.toInt()))
    }

// pattern 3: "C is between A and B"
fun halfwayPattern(line: String) = Regex("(\\w+) is between (\\w+) and (\\w+)").matchEntire(line)
    ?.let { match ->
        val (id, a, b) = match.destructured
        HalfwayInstruction(id, a, b)
    }

sealed interface Instruction {
    val id: String
    val variables: Set<String>
}

data class AtInstruction(override val id: String, val coord: Coord) : Instruction {
    override val variables: Set<String>
        get() = setOf(id)
}

data class HalfwayInstruction(override val id: String, val a: String, val b: String) : Instruction {
    override val variables: Set<String>
        get() = setOf(id, a, b)
}

data class RelativeToInstruction(override val id: String, val reference: String, val target: Coord) : Instruction {
    override val variables: Set<String>
        get() = setOf(id, reference)
}

data class Coord(val row: Int, val col: Int) {
    operator fun plus(other: Coord) = Coord(row + other.row, col + other.col)
    operator fun minus(other: Coord) = Coord(row - other.row, col - other.col)
    fun halfwayTo(other: Coord) = Coord((row + other.row) / 2, (col + other.col) / 2)
}

fun main() {
    val day7 = Day7()

    println(
        "Part 1: ${day7.part1()}"
    )

    println(
        "Part 2: ${day7.part2()}"
    )
}