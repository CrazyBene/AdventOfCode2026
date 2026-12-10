package days

import adventofcode.AdventDay
import adventofcode.TestCases

object Day09 : AdventDay() {
    override val expectedTestSolutionPart1 = TestCases(290521L, 50104L, 1853455L)
    override val expectedTestSolutionPart2 = TestCases(662985L, 50104L, 2663193L)

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Long {
        val damagedMainboard = input.toMainboard()

        val halfRepairedMainboard = repairUnambiguousTiles(damagedMainboard)
        return halfRepairedMainboard.calculatePrintTime()
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Long {
        val damagedMainboard = input.toMainboard()

        val halfRepairedMainboard = repairUnambiguousTiles(damagedMainboard)

        val maxTraces = damagedMainboard.count { it != Tile.OBSTRUCTION }
        val fullyRepairedMainboard = repairAmbiguousTiles(halfRepairedMainboard, maxTraces)

        return fullyRepairedMainboard?.calculatePrintTime() ?: error("Could not repair mainboard.")
    }

    private fun List<String>.toMainboard() =
        Mainboard(
            this.first().length,
            this.size,
            this.flatMap { line -> line.map { Tile.fromChar(it) } }.toTypedArray(),
        )

    private tailrec fun repairUnambiguousTiles(mainboard: Mainboard): Mainboard {
        val repaired = mainboard.mapIndexed { x, y, tile ->
            if (tile != Tile.DAMAGED_TRACE) tile
            else possibleTiles(mainboard, x, y).singleOrNull() ?: tile
        }

        return if (repaired.damagedCount == mainboard.damagedCount) mainboard
        else repairUnambiguousTiles(repaired)
    }

    private fun repairAmbiguousTiles(mainboard: Mainboard, maxTraces: Int): Mainboard? {
        fun inner(mainboard: Mainboard): Mainboard? {
            if (mainboard.damagedCount == 0) return mainboard

            val [x, y] =
                mainboard.positionOfFirst { tile ->
                    tile == Tile.DAMAGED_TRACE
                }

            return possibleTiles(mainboard, x, y).firstNotNullOfOrNull { possibility ->
                val repaired = mainboard.copy()
                repaired[x, y] = possibility

                val placed = mutableListOf(x to y)
                if (!repairForcedTiles(repaired, placed)) return@firstNotNullOfOrNull null
                val closesTooSmallLoop = placed.any { [placedX, placedY] ->
                    val loop = checkLoop(repaired, placedX, placedY)
                    loop != null && loop != maxTraces
                }
                if (closesTooSmallLoop) null else inner(repaired)
            }
        }

        return inner(mainboard)
    }

    private fun repairForcedTiles(
        mainboard: Mainboard,
        placed: MutableList<Pair<Int, Int>>,
    ): Boolean {
        do {
            var changed = false
            (0..<mainboard.height).forEach { y ->
                (0..<mainboard.width).forEach { x ->
                    if (mainboard[x, y] != Tile.DAMAGED_TRACE) return@forEach

                    val options = possibleTiles(mainboard, x, y)
                    when (options.size) {
                        0 -> return false
                        1 -> {
                            mainboard[x, y] = options.single()
                            placed += x to y
                            changed = true
                        }
                    }
                }
            }
        } while (changed)
        return true
    }

    private fun checkLoop(mainboard: Mainboard, x: Int, y: Int): Int? {
        val seen = mutableSetOf<Pair<Int, Int>>()

        tailrec fun inner(x: Int, y: Int, direction: Direction?): Int? {
            if (x to y in seen) return seen.size
            seen += x to y

            val tile = mainboard[x, y]
            if (tile == Tile.DAMAGED_TRACE) return null

            val nextDir = tile.dir(direction)

            return inner(x + nextDir.dx, y + nextDir.dy, nextDir)
        }

        return inner(x, y, null)
    }

    private val traceTiles =
        Tile.entries.filter { it != Tile.OBSTRUCTION && it != Tile.DAMAGED_TRACE }

    private fun possibleTiles(mainboard: Mainboard, x: Int, y: Int): List<Tile> {
        return traceTiles.filter { tile ->
            Direction.entries.all { direction ->
                val neighbour = mainboard[x + direction.dx, y + direction.dy]
                neighbour == Tile.DAMAGED_TRACE ||
                    tile.isOpen(direction) == neighbour.isOpen(direction.opposite)
            }
        }
    }

    private enum class Direction(val dx: Int, val dy: Int) {
        UP(0, -1),
        RIGHT(1, 0),
        DOWN(0, 1),
        LEFT(-1, 0);

        val opposite
            get() =
                when (this) {
                    UP -> DOWN
                    RIGHT -> LEFT
                    DOWN -> UP
                    LEFT -> RIGHT
                }
    }

    private enum class Tile(
        val char: Char,
        val openTop: Boolean,
        val openRight: Boolean,
        val openBottom: Boolean,
        val openLeft: Boolean,
        val printTime: Int,
    ) {
        OBSTRUCTION('#', false, false, false, false, 0),
        DAMAGED_TRACE('.', true, true, true, true, 0),
        VERTICAL_TRACE('|', true, false, true, false, 2),
        HORIZONTAL_TRACE('-', false, true, false, true, 3),
        TOP_LEFT_TRACE('F', false, true, true, false, 5),
        TOP_RIGHT_TRACE('7', false, false, true, true, 7),
        BOTTOM_LEFT_TRACE('L', true, true, false, false, 11),
        BOTTOM_RIGHT_TRACE('J', true, false, false, true, 13);

        fun isOpen(direction: Direction) =
            when (direction) {
                Direction.UP -> openTop
                Direction.RIGHT -> openRight
                Direction.DOWN -> openBottom
                Direction.LEFT -> openLeft
            }

        fun dir(direction: Direction?): Direction {
            return when (this) {
                OBSTRUCTION -> error("Should not happen")
                DAMAGED_TRACE -> error("Should not happen")
                VERTICAL_TRACE -> if (direction == Direction.DOWN) Direction.DOWN else Direction.UP
                HORIZONTAL_TRACE ->
                    if (direction == Direction.RIGHT) Direction.RIGHT else Direction.LEFT
                TOP_LEFT_TRACE -> if (direction == Direction.UP) Direction.RIGHT else Direction.DOWN
                TOP_RIGHT_TRACE -> if (direction == Direction.UP) Direction.LEFT else Direction.DOWN
                BOTTOM_LEFT_TRACE ->
                    if (direction == Direction.DOWN) Direction.RIGHT else Direction.UP
                BOTTOM_RIGHT_TRACE ->
                    if (direction == Direction.DOWN) Direction.LEFT else Direction.UP
            }
        }

        override fun toString() = char.toString()

        companion object {
            fun fromChar(char: Char) = entries.first { it.char == char }
        }
    }

    private class Mainboard(val width: Int, val height: Int, private val grid: Array<Tile>) {
        val damagedCount
            get() = count { it == Tile.DAMAGED_TRACE }

        operator fun get(x: Int, y: Int) =
            if (x in 0..<width && y in 0..<height) grid[y * width + x] else Tile.OBSTRUCTION

        operator fun set(x: Int, y: Int, tile: Tile) {
            grid[y * width + x] = tile
        }

        inline fun count(predicate: (Tile) -> Boolean) = grid.count(predicate)

        inline fun mapIndexed(transform: (x: Int, y: Int, tile: Tile) -> Tile) =
            Mainboard(
                width,
                height,
                Array(width * height) { index ->
                    transform(index % width, index / width, grid[index])
                },
            )

        inline fun positionOfFirst(predicate: (Tile) -> Boolean) =
            grid.indexOfFirst(predicate).let { it % width to it / width }

        fun calculatePrintTime() =
            grid.indices.sumOf { index ->
                val x = index % width
                val y = index / width
                (1 + y + x * 1000L) * grid[index].printTime
            }

        fun copy() = Mainboard(width, height, grid.copyOf())

        override fun toString() = grid.joinToString("").chunked(width).joinToString("\n")
    }
}
