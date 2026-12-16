package days

import adventofcode.AdventDay
import adventofcode.FreePart
import java.util.PriorityQueue

// I expect that there will only ever be real connections through rooms at the middle of an edge.
// So every room only has 4 doors (top, right, bottom, left) and 6 possible paths through it.
// Next to each other, the door of one room leads directly to the door of the next room.
// That way I only need the distances between the doors of each room, level by level.

object Day12 : AdventDay() {
    override val expectedTestSolutionPart1 = 19472200L
    override val expectedTestSolutionPart2 = FreePart

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Long {
        val roomsByName = input.toRooms().associateBy { it.name }

        var distances = roomsByName.mapValues { [_, room] ->
            val size = room.mundaneMap.size
            RoomDistances.of { from, to ->
                findShortestDistanceInRoom(room, from.doorPosition(size), to.doorPosition(size))
            }
        }

        repeat(9) {
            distances = roomsByName.mapValues { [_, room] -> nextLevelDistances(room, distances) }
        }

        return distances.getValue('T')[PathThroughRoom.HORIZONTAL]
            ?: error("No path through room T.")
    }

    private fun List<String>.toRooms() =
        this.joinToString("\n").split("\n\n\n").map { it.split("\n").toRoom() }

    private fun List<String>.toRoom(): Room {
        val name = this[0][6]

        val recursiveMap = this.drop(2).takeWhile { it.isNotBlank() }.map { it.map { it } }
        val mundaneMap = this.takeLastWhile { it.isNotBlank() }.map { it.map { it } }

        return Room(name, recursiveMap, mundaneMap)
    }

    private val directions =
        listOf(Position(-1, 0), Position(1, 0), Position(0, -1), Position(0, 1))

    private fun findShortestDistanceInRoom(room: Room, start: Position, end: Position): Long? {
        val distances = mutableMapOf(start to 0L)
        val queue = PriorityQueue<Pair<Position, Long>>(compareBy { it.second })
        queue += start to 0L

        while (queue.isNotEmpty()) {
            val [current, currentDistance] = queue.poll()
            if (currentDistance > distances.getValue(current)) continue
            if (current == end) return currentDistance

            for (direction in directions) {
                val neighbor = current + direction
                if (room.mundaneMap.getOrNull(neighbor.y)?.getOrNull(neighbor.x) != '.') continue

                val newDistance = currentDistance + 1
                if (newDistance < (distances[neighbor] ?: Long.MAX_VALUE)) {
                    distances[neighbor] = newDistance
                    queue += neighbor to newDistance
                }
            }
        }
        return null
    }

    private fun nextLevelDistances(room: Room, previous: Map<Char, RoomDistances>): RoomDistances {
        val map = room.recursiveMap
        val size = map.size

        val graph = mutableMapOf<Node, MutableList<Pair<Long, Node>>>()
        fun connect(a: Node, b: Node, cost: Long) {
            graph.getOrPut(a) { mutableListOf() } += cost to b
            graph.getOrPut(b) { mutableListOf() } += cost to a
        }

        for (y in 0..<size) {
            for (x in 0..<size) {
                val position = Position(x, y)

                val tileDistances = previous.getValue(map[y][x])
                for (path in PathThroughRoom.entries) {
                    val cost = tileDistances[path] ?: continue
                    connect(Node(position, path.from), Node(position, path.to), cost)
                }

                if (x + 1 < size)
                    connect(Node(position, Side.RIGHT), Node(Position(x + 1, y), Side.LEFT), 1)
                if (y + 1 < size)
                    connect(Node(position, Side.BOTTOM), Node(Position(x, y + 1), Side.TOP), 1)
            }
        }

        return RoomDistances.of { from, to ->
            findShortestDistance(
                graph,
                Node(from.doorPosition(size), from),
                Node(to.doorPosition(size), to),
            )
        }
    }

    private fun findShortestDistance(
        graph: Map<Node, List<Pair<Long, Node>>>,
        start: Node,
        end: Node,
    ): Long? {
        val distances = mutableMapOf(start to 0L)
        val queue = PriorityQueue<Pair<Node, Long>>(compareBy { it.second })
        queue += start to 0L

        while (queue.isNotEmpty()) {
            val [current, currentDistance] = queue.poll()
            if (currentDistance > distances.getValue(current)) continue
            if (current == end) return currentDistance

            for ([cost, neighbor] in graph[current].orEmpty()) {
                val newDistance = currentDistance + cost
                if (newDistance < (distances[neighbor] ?: Long.MAX_VALUE)) {
                    distances[neighbor] = newDistance
                    queue += neighbor to newDistance
                }
            }
        }
        return null
    }

    private enum class Side {
        TOP,
        RIGHT,
        BOTTOM,
        LEFT;

        fun doorPosition(size: Int) =
            when (this) {
                TOP -> Position(size / 2, 0)
                RIGHT -> Position(size - 1, size / 2)
                BOTTOM -> Position(size / 2, size - 1)
                LEFT -> Position(0, size / 2)
            }
    }

    private enum class PathThroughRoom(val from: Side, val to: Side) {
        HORIZONTAL(Side.RIGHT, Side.LEFT),
        VERTICAL(Side.TOP, Side.BOTTOM),
        LEFT_BOTTOM(Side.LEFT, Side.BOTTOM),
        TOP_RIGHT(Side.TOP, Side.RIGHT),
        TOP_LEFT(Side.TOP, Side.LEFT),
        RIGHT_BOTTOM(Side.RIGHT, Side.BOTTOM),
    }

    private class RoomDistances(private val distances: Map<PathThroughRoom, Long?>) {
        operator fun get(pathThroughRoom: PathThroughRoom) = distances[pathThroughRoom]

        companion object {
            fun of(distance: (from: Side, to: Side) -> Long?) =
                RoomDistances(PathThroughRoom.entries.associateWith { distance(it.from, it.to) })
        }
    }

    private data class Node(val position: Position, val side: Side)

    private data class Position(val x: Int, val y: Int) {
        operator fun plus(other: Position) = Position(x + other.x, y + other.y)
    }

    private data class Room(
        val name: Char,
        val recursiveMap: List<List<Char>>,
        val mundaneMap: List<List<Char>>,
    )
}
