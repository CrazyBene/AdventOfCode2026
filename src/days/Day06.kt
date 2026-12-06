package days

import adventofcode.AdventDay
import java.util.*
import kotlin.math.abs
import kotlin.math.sqrt

object Day06 : AdventDay() {
    override val expectedTestSolutionPart1 = 6
    override val expectedTestSolutionPart2 = 12 to 22

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        var connections = input.toConnections()

        while (connections.size > 1) {
            val lightsAtEdge = connections.entries.filter { it.value.size < 4 }.map { it.key }

            connections =
                connections
                    .filter {
                        it.key !in lightsAtEdge
                    }
                    .map {
                        it.key to it.value.toMutableSet().apply { removeAll(lightsAtEdge) }
                    }
                    .toMap()
        }

        return connections.entries.single().key
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Pair<Int, Int> {
        val connections = input.toConnections()

        val lightSquareLength = sqrt(connections.size.toDouble()).toInt()

        val light1 = 1 to if (isTestRun) 11 to 20 else 47 to 30
        val light2 = 2 to if (isTestRun) 10 to 22 else 29 to 59
        val light3 = 3 to if (isTestRun) 12 to 20 else 56 to 35

        val cornerLightIds = connections.filter { it.value.size == 2 }.keys.toList()

        val cornerLight1Id = cornerLightIds[0]
        val cornerLight2Id = cornerLightIds.first {
            it != cornerLight1Id &&
                calculateDistanceWithDijkstra(connections, cornerLight1Id, it) ==
                    lightSquareLength - 1
        }

        val cornerLight1Candidates =
            findPossiblePositions(connections, listOf(light1, light2, light3), cornerLight1Id)
        val cornerLight2Candidates =
            findPossiblePositions(connections, listOf(light1, light2, light3), cornerLight2Id)

        val [cornerLight1Pos, cornerLight2Pos] =
            cornerLight1Candidates.firstNotNullOf { candidate1 ->
                cornerLight2Candidates
                    .firstOrNull { candidate2 ->
                        (abs(candidate1.first - candidate2.first) == lightSquareLength - 1 &&
                            candidate1.second == candidate2.second) ||
                            (candidate1.first == candidate2.first &&
                                abs(candidate1.second - candidate2.second) == lightSquareLength - 1)
                    }
                    ?.let { candidate1 to it }
            }

        val goalLightPosCandidates =
            findPossiblePositions(
                connections,
                listOf(
                    light1,
                    light2,
                    light3,
                    cornerLight1Id to cornerLight1Pos,
                    cornerLight2Id to cornerLight2Pos,
                ),
                if (isTestRun) 7 else 2026,
            )

        return goalLightPosCandidates.single()
    }

    private fun List<String>.toConnections(): Map<Int, Set<Int>> {
        val connections = mutableMapOf<Int, MutableSet<Int>>()
        this.forEach { line ->
            val [from, to] =
                line.split('-').let { it[0].toInt() to it[1].split(',').map { it.toInt() } }

            connections[from] =
                (connections.getOrElse(from) { mutableSetOf() }).apply {
                    addAll(to)
                }

            to.forEach {
                connections[it] =
                    (connections.getOrElse(it) { mutableSetOf() }).apply {
                        add(from)
                    }
            }
        }

        return connections
    }

    private fun findPossiblePositions(
        connections: Map<Int, Set<Int>>,
        knownPositions: List<Pair<Int, Pair<Int, Int>>>,
        find: Int,
    ): Set<Pair<Int, Int>> {
        val positionsWithDistances = knownPositions.map {
            it.second to calculateDistanceWithDijkstra(connections, it.first, find)
        }

        val manhattanCircles = positionsWithDistances.map { [position, distance] ->
            calculatePointsOnManhattanCircle(position, distance)
        }

        return manhattanCircles.reduce { acc, set -> acc intersect set }
    }

    private fun calculatePointsOnManhattanCircle(
        position: Pair<Int, Int>,
        distance: Int,
    ): Set<Pair<Int, Int>> {
        return (-distance..distance)
            .flatMap { x ->
                val diff = distance - abs(x)

                setOf(
                    position.first + x to position.second + diff,
                    position.first + x to position.second - diff,
                )
            }
            .toSet()
    }

    private fun calculateDistanceWithDijkstra(
        connections: Map<Int, Set<Int>>,
        from: Int,
        to: Int,
    ): Int {
        val distances = connections.keys.associateWith { Int.MAX_VALUE }.toMutableMap()
        distances[from] = 0

        val queue = PriorityQueue<Pair<Int, Int>>(compareBy { it.second })
        queue += from to 0

        while (queue.isNotEmpty()) {
            val [currentId, currentDistance] = queue.poll()

            if (currentId == to) {
                return distances[to]!!
            }

            connections[currentId]!!.forEach { neighborId ->
                val newDistance = currentDistance + 1
                if (newDistance < distances[neighborId]!!) {
                    distances[neighborId] = newDistance

                    queue.add(neighborId to newDistance)
                }
            }
        }

        error("Could not reach $to from $from.")
    }
}
