package info.vervaeke.aoc2026.day9

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class Day9Test {

    @Test
    fun `direction between coordinates requires an adjacent cell`() {
        val point = Coord(2, 3)

        assertThat(point.directionTo(Coord(1, 3))).isEqualTo(Direction.UP)
        assertThat(point.directionTo(Coord(2, 4))).isEqualTo(Direction.RIGHT)
        assertThat(point.directionTo(Coord(2, 3))).isNull()
        assertThat(point.directionTo(Coord(3, 4))).isNull()
        assertThat(point.directionTo(Coord(4, 3))).isNull()
    }

    @Test
    fun `graph finds a cycle from its edges without consulting a grid`() {
        val a = Coord(0, 0)
        val b = Coord(10, 0)
        val c = Coord(10, 10)
        val d = Coord(0, 10)
        val graph = Graph(
            listOf(a, b, c, d),
            mapOf(a to listOf(b, d), b to listOf(a, c), c to listOf(b, d), d to listOf(c, a)),
        )

        assertThat(graph.findCycle(a)).containsExactly(a, b, c, d)
    }

    @Test
    fun `dfs can revisit a cell after backtracking`() {
        val grid = readGrid(listOf("....", "....", "##.."))

        val result = grid.toGraph().findCycle(Coord(0, 0))

        assertThat(result).hasSize(10).doesNotHaveDuplicates()
    }

    @Test
    fun `unknown destination must be reachable from the source`() {
        val grid = readGrid(listOf("7."))

        assertThat(grid.canConnect(Coord(0, 0), Direction.RIGHT)).isFalse()
    }

    @Test
    fun `forced move must be allowed by the current symbol`() {
        val grid = readGrid(listOf("..", "JJ"))

        assertThat(grid.toGraph().findCycle(Coord(0, 0))).isNull()
    }

    @Test
    fun `loop endpoints must connect to each other`() {
        val grid = readGrid(listOf("F7", "FJ"))

        assertThat(grid.toGraph().findCycle(Coord(0, 0))).isNull()
    }

    @Test
    fun `prunes disconnected regions even when every cell has two neighbours`() {
        val grid = readGrid("""
            ..#..
            ..#..
        """.trimIndent().lines())

        val graph = grid.toGraph()
        assertThat(graph.findCycle(Coord(0, 0))).isNull()
        assertThat(graph.maxDepth).isZero()
    }

    @Test
    fun `prunes a connected region with a dead end`() {
        val grid = readGrid(listOf("...", "..#"))

        val graph = grid.toGraph()
        assertThat(graph.findCycle(Coord(0, 0))).isNull()
        assertThat(graph.maxDepth).isZero()
    }

    @Test
    fun upperLeft() {
        val grid = readGrid(
            """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent().lines()
        )

        grid.populate(Coord(0, 0))

        assertThat(grid.toString()).isEqualTo(
            """
            F..#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent()
        )
    }

    @Test
    fun populateSingle() {
        val grid = readGrid(
            """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent().lines()
        )

        grid.populate(Coord(0, 0))
        grid.populate(Coord(0, 2))
        grid.populate(Coord(0, 4))
        grid.populate(Coord(0, 5))

        assertThat(grid.toString()).isEqualTo(
            """
            F.7#F7
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent()
        )
    }

    @Test
    fun testPart1() {
        val grid = readGrid("examples/day9.example")

        part1(grid)
        grid.populate()

        assertThat(grid.toString()).isEqualTo(
            """
                F7F-.....7
                |||F..|L..
                ..||FJL-..
                ...LJF-..J
                L..7#L..-7
                F..JF-.F7|
                |F7#L..|||
                |||F...JLJ
                ||||..---7
                LJLJL----J
            """.trimIndent()
        )
    }

    @Test
    fun populateOneRound() {
        val grid = readGrid(
            """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent().lines()
        )

        println(grid.toString())
        println()
        part1(grid)
        grid.populateOneRound()

        assertThat(grid.toString()).isEqualTo(
            """
                F7F-.....7
                |||F..|L..
                ..||FJL-..
                ...LJF-..J
                L..7#L..-7
                F..JF-.F7|
                |F7#L..|||
                |||F...JLJ
                ||||..---7
                LJLJL----J
            """.trimIndent()
        )
    }

    @Test
    fun bug1() {
        val grid = readGrid(
            """
            F..-FF...7
            .|.FF.|L.7
            .7|....-..
            LF.L.F-F.J
            LF.7#..7-.
            FFL..-.-.|
            .77#LF||.7
            |F.-FF...7
            F.||F.-|-.
            ..-.-L.-.J
        """.trimIndent().lines()
        )

        assertThat(grid.canConnect(Coord(4, 9), Direction.LEFT))
            .isEqualTo(true)
    }

    @Test
    fun populateSingleAgain() {
        val grid = readGrid(
            """
            F..-FF...7
            .|.FF.|L.7
            .7|....-..
            LF.L.F-F.J
            LF.7#..7-.
            FFL..-.-.|
            .77#LF||.7
            |F.-FF...7
            F.||F.-|-.
            ..-.-L.-.J
        """.trimIndent().lines()
        )

        grid.populate(Coord(1, 0))

        assertThat(grid.toString())
            .isEqualTo(
                """
            F..-FF...7
            ||.FF.|L.7
            .7|....-..
            LF.L.F-F.J
            LF.7#..7-.
            FFL..-.-.|
            .77#LF||.7
            |F.-FF...7
            F.||F.-|-.
            ..-.-L.-.J
        """.trimIndent()
            )
    }

    @Test
    fun populate3() {
        val grid = readGrid(
            """
            F..-.....7
            |||F..|L..
            ..|....-..
            ...L.F-..J
            L..7#L..-7
            F....-..7|
            ..7#L..|..
            |.........
            ..||..-.-.
            L.....-.-J
        """.trimIndent().lines()
        )

        grid.populate(Coord(8, 0))

        assertThat(grid.toString())
            .isEqualTo(
                """
                F..-.....7
                |||F..|L..
                ..|....-..
                ...L.F-..J
                L..7#L..-7
                F....-..7|
                ..7#L..|..
                |.........
                |.||..-.-.
                L.....-.-J
            """.trimIndent()
            )
    }

    @Test
    fun scoring() {
        val grid = readGrid("examples/day9.example")

        grid.populate()

        println(grid.toString())
        assertThat(grid.score())
            .isEqualTo(1853455)
    }

    @Test
    fun `score is correct for tiny grid`() {
        val grid = readGrid(
            """
            F-7
            |#|
            L-J
        """.trimIndent().lines()
        )

        assertThat(grid.score())
            .isEqualTo(50104)
    }

    @Test
    fun `score is correct for completed medium grid`() {
        val grid = readGrid("""
            F-7#F7
            L7|FJ|
            FJLJFJ
            L7F7L7
            FJ|L7|
            L-J#LJ
        """.trimIndent().lines())

        assertThat(grid.score())
            .isEqualTo(662985)
    }

    @Test
    fun `score is correct for larger completed grid`() {
        val grid = readGrid(
            """
            F7F-7F7F-7
            |||FJ||L7|
            ||||FJL-J|
            |LJLJF---J
            L--7#L---7
            F--JF-7F7|
            |F7#L7||||
            |||F7|LJLJ
            |||||L---7
            LJLJL----J
        """.trimIndent().lines()
        )

        assertThat(grid.score()).isEqualTo(2663193)
    }

    @Test
    fun `part 2 on example is correct`() {
        val grid = readGrid(
            """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent().lines())

        grid.populate()

        println("Populated")
        grid.complete()
        println(grid)
        val score = part2(grid)


        assertThat(grid.toString()).isEqualTo(
        """
            F-7#F7
            L7|FJ|
            FJLJFJ
            L7F7L7
            FJ|L7|
            L-J#LJ
        """.trimIndent()
        )

        println(grid.toString())
        assertThat(score)
            .isEqualTo(662985)
    }

    @Test
    fun `part 2 completes the unsolved example using the graph`() {
        val grid = readGrid(listOf("...#..", "......", "F...F.", "L..7..", "......", "...#.."))

        assertThat(part2(grid)).isEqualTo(662985)
    }

}