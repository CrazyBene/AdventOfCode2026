package days

import adventofcode.AdventDay
import java.util.PriorityQueue
import kotlin.math.abs
import utils.splitBy

object Day10 : AdventDay() {
    override val expectedTestSolutionPart1 = 48384L
    override val expectedTestSolutionPart2 = 11424L

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Long {
        val regions = input.toRegions()

        return regions
            .map { region ->
                region.robotStartPositions.sumOf { robotStart ->
                    findShortestPath(region, robotStart).second
                }
            }
            .fold(1L) { acc, i ->
                Math.multiplyExact(acc, i)
            }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Long {
        val regions = input.toRegions()

        return regions
            .map { region ->
                val shelterPositions =
                    region.robotStartPositions.map { robotStartPosition ->
                        findShortestPath(region, robotStartPosition).first
                    }
                findShortestCombinedPath(
                    region,
                    region.robotStartPositions,
                    shelterPositions,
                )
            }
            .fold(1L) { acc, i ->
                Math.multiplyExact(acc, i)
            }
    }

    private fun List<String>.toRegions(): List<Region> {
        return this.splitBy { it.isBlank() }.toList().map { it.toRegion() }
    }

    private fun List<String>.toRegion(): Region {
        val robotPositions = mutableListOf<Position>()
        val tiles =
            this.flatMapIndexed { y, line ->
                line.mapIndexed { x, char ->
                    when (char) {
                        '.' -> Tile.PATH
                        '#' -> Tile.CRYSTAL
                        '@' -> {
                            robotPositions += Position(x, y)
                            Tile.PATH
                        }
                        'S' -> Tile.SHELTER
                        else -> error("Unknown char $char.")
                    }
                }
            }.toTypedArray()

        return Region(this.first().length, this.size, tiles, robotPositions)
    }

    private val directions = listOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)

    private fun findShortestPath(region: Region, startPosition: Position): Pair<Position, Long> {
        val distances = mutableMapOf<Position, Long>()
        fun distance(position: Position) = distances.getOrElse(position) { Long.MAX_VALUE }
        distances[startPosition] = 0

        val queue = PriorityQueue<Pair<Position, Long>>(compareBy { it.second })
        queue += startPosition to 0

        while (queue.isNotEmpty()) {
            val [currentPosition, currentDistance] = queue.poll()

            if (currentDistance > distance(currentPosition)) continue

            if (region[currentPosition] == Tile.SHELTER) return currentPosition to currentDistance

            directions.forEach { [dx, dy] ->
                val neighborPosition = Position(currentPosition.x + dx, currentPosition.y + dy)

                if (region[neighborPosition] == Tile.CRYSTAL) return@forEach

                val newDistance = currentDistance + 1
                if (newDistance < distance(neighborPosition)) {
                    distances[neighborPosition] = newDistance

                    queue += neighborPosition to newDistance
                }
            }
        }

        error("Could not find a path.")
    }

    private fun findShortestCombinedPath(
        region: Region,
        startPosition: List<Position>,
        endPositions: List<Position>,
    ): Long {
        val distances = mutableMapOf<List<Position>, Long>()
        fun distance(positions: List<Position>) = distances.getOrElse(positions) { Long.MAX_VALUE }
        distances[startPosition] = 0

        fun manhattanDistance(index: Int, currentPosition: Position): Int {
            val endPosition = endPositions[index]
            return abs(currentPosition.x - endPosition.x) + abs(currentPosition.y - endPosition.y)
        }

        val queue =
            PriorityQueue<Triple<List<Position>, Long, Long>>(compareBy { it.second + it.third })

        queue +=
            Triple(
                startPosition,
                0,
                startPosition
                    .mapIndexed { index, position -> manhattanDistance(index, position) }
                    .max()
                    .toLong(),
            )

        while (queue.isNotEmpty()) {
            val [currentPositions, currentDistance, _] = queue.poll()

            if (currentDistance > distance(currentPositions)) continue

            if (currentPositions.map { region[it] }.all { it == Tile.SHELTER })
                return currentDistance

            directions.forEach { [dx, dy] ->
                val neighborPositions = currentPositions.map { currentPosition ->
                    val neighborPosition = Position(currentPosition.x + dx, currentPosition.y + dy)
                    if (region[neighborPosition] == Tile.CRYSTAL) currentPosition
                    else neighborPosition
                }

                val newDistance = currentDistance + 1
                if (newDistance < distance(neighborPositions)) {
                    distances[neighborPositions] = newDistance

                    queue +=
                        Triple(
                            neighborPositions,
                            newDistance,
                            neighborPositions
                                .mapIndexed { index, position -> manhattanDistance(index, position) }
                                .max()
                                .toLong(),
                        )
                }
            }
        }

        error("Could not find a path.")
    }

    private data class Position(val x: Int, val y: Int)

    private enum class Tile {
        PATH,
        CRYSTAL,
        SHELTER;

        override fun toString(): String {
            return when (this) {
                PATH -> "."
                CRYSTAL -> "#"
                SHELTER -> "S"
            }
        }
    }

    private class Region(
        val width: Int,
        val height: Int,
        private val tiles: Array<Tile>,
        val robotStartPositions: List<Position>,
    ) {
        operator fun get(position: Position) = tiles[position.y * width + position.x]

        override fun toString(): String {
            return "$robotStartPositions\n${tiles.joinToString("").chunked(width).joinToString("\n")}"
        }
    }
}
