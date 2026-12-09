package days

import adventofcode.AdventDay
import adventofcode.TestCases

object Day09 : AdventDay() {
    override val expectedTestSolutionPart1 = TestCases(290521L, 50104L, 1853455L)

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Long {
        val damagedMainboard = input.toMainboard()

        val halfRepairedMainboard = repairUnambiguousTiles(damagedMainboard)
        return halfRepairedMainboard.calculatePrintTime()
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

        override fun toString() = char.toString()

        companion object {
            fun fromChar(char: Char) = entries.first { it.char == char }
        }
    }

    private class Mainboard(val width: Int, val height: Int, private val grid: Array<Tile>) {
        val damagedCount
            get() = grid.count { it == Tile.DAMAGED_TRACE }

        operator fun get(x: Int, y: Int) =
            if (x in 0..<width && y in 0..<height) grid[y * width + x] else Tile.OBSTRUCTION

        inline fun mapIndexed(transform: (x: Int, y: Int, tile: Tile) -> Tile) =
            Mainboard(
                width,
                height,
                Array(width * height) { index ->
                    transform(index % width, index / width, grid[index])
                },
            )

        fun calculatePrintTime() =
            grid.indices.sumOf { index ->
                val x = index % width
                val y = index / width
                (1 + y + x * 1000L) * this[x, y].printTime
            }

        override fun toString() = grid.joinToString("").chunked(width).joinToString("\n")
    }
}
