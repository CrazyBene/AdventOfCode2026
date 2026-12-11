package days

import adventofcode.AdventDay
import java.util.PriorityQueue
import utils.splitBy

object Day10 : AdventDay() {
    override val expectedTestSolutionPart1 = 48384L
    override val expectedTestSolutionPart2 = 11424L

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Long {
        val regions = input.toRegions()

        return regions.productOf { region ->
            region.robotStartPositions.sumOf { robotStart ->
                val [shelterPosition, distances] =
                    findShortestPath(region, listOf(robotStart)) { region[it] == Tile.SHELTER }

                distances.getValue(shelterPosition ?: error("No shelter reachable from $robotStart."))
            }
        }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Long {
        val regions = input.toRegions()

        return regions.productOf { region ->
            val distancesToShelter = findShortestPath(region, region.shelterPositions).second

            findShortestCombinedPath(region, region.robotStartPositions, distancesToShelter)
        }
    }

    private fun List<String>.toRegions(): List<Region> {
        return this.splitBy { it.isBlank() }.toList().map { it.toRegion() }
    }

    private fun List<String>.toRegion(): Region {
        val robotPositions = mutableListOf<Position>()
        val shelterPositions = mutableListOf<Position>()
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
                            'S' -> {
                                shelterPositions += Position(x, y)
                                Tile.SHELTER
                            }
                            else -> error("Unknown char $char.")
                        }
                    }
                }
                .toTypedArray()

        return Region(this.first().length, this.size, tiles, robotPositions, shelterPositions)
    }

    private val directions = listOf(Position(0, -1), Position(1, 0), Position(0, 1), Position(-1, 0))

    private fun findShortestPath(
        region: Region,
        startPositions: List<Position>,
        shouldStop: (Position) -> Boolean = { false },
    ): Pair<Position?, Map<Position, Long>> {
        val distances = mutableMapOf<Position, Long>()
        fun distanceOf(position: Position) = distances.getOrElse(position) { Long.MAX_VALUE }

        val queue = PriorityQueue<Pair<Position, Long>>(compareBy { it.second })
        startPositions.forEach { startPosition ->
            distances[startPosition] = 0
            queue += startPosition to 0
        }

        while (queue.isNotEmpty()) {
            val [currentPosition, currentDistance] = queue.poll()

            if (currentDistance > distanceOf(currentPosition)) continue

            if (shouldStop(currentPosition)) return currentPosition to distances

            directions.forEach { direction ->
                val neighborPosition = currentPosition + direction

                if (region[neighborPosition] == Tile.CRYSTAL) return@forEach

                val newDistance = currentDistance + 1
                if (newDistance < distanceOf(neighborPosition)) {
                    distances[neighborPosition] = newDistance
                    queue += neighborPosition to newDistance
                }
            }
        }

        return null to distances
    }

    private fun findShortestCombinedPath(
        region: Region,
        startPositions: List<Position>,
        distancesToShelter: Map<Position, Long>,
    ): Long {
        val distances = mutableMapOf<List<Position>, Long>()
        fun distanceOf(positions: List<Position>) = distances.getOrElse(positions) { Long.MAX_VALUE }

        fun heuristic(positions: List<Position>) = positions.maxOf { distancesToShelter.getValue(it) }

        val queue = PriorityQueue<Triple<List<Position>, Long, Long>>(compareBy { it.second + it.third })
        distances[startPositions] = 0
        queue += Triple(startPositions, 0, heuristic(startPositions))

        while (queue.isNotEmpty()) {
            val [currentPositions, currentDistance, _] = queue.poll()

            if (currentDistance > distanceOf(currentPositions)) continue

            if (currentPositions.all { region[it] == Tile.SHELTER }) return currentDistance

            directions.forEach { direction ->
                val neighborPositions = currentPositions.map { currentPosition ->
                    val neighborPosition = currentPosition + direction
                    if (region[neighborPosition] == Tile.CRYSTAL) currentPosition else neighborPosition
                }

                val newDistance = currentDistance + 1
                if (newDistance < distanceOf(neighborPositions)) {
                    distances[neighborPositions] = newDistance
                    queue += Triple(neighborPositions, newDistance, heuristic(neighborPositions))
                }
            }
        }

        error("Could not find a path.")
    }

    private inline fun <T> Iterable<T>.productOf(selector: (T) -> Long): Long {
        return this.fold(1L) { acc, element -> Math.multiplyExact(acc, selector(element)) }
    }

    private data class Position(val x: Int, val y: Int) {
        operator fun plus(other: Position) = Position(x + other.x, y + other.y)
    }

    private enum class Tile {
        PATH,
        CRYSTAL,
        SHELTER;

        override fun toString() =
            when (this) {
                PATH -> "."
                CRYSTAL -> "#"
                SHELTER -> "S"
            }
    }

    private class Region(
        val width: Int,
        val height: Int,
        private val tiles: Array<Tile>,
        val robotStartPositions: List<Position>,
        val shelterPositions: List<Position>,
    ) {
        operator fun get(position: Position) =
            if (position.x in 0..<width && position.y in 0..<height)
                tiles[position.y * width + position.x]
            else null

        override fun toString() =
            "$robotStartPositions\n${tiles.joinToString("").chunked(width).joinToString("\n")}"
    }
}
