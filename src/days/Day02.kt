package days

import adventofcode.AdventDay

object Day02 : AdventDay() {
    override val expectedTestSolutionPart1 = listOf(16, 11, 30, 35)
    override val expectedTestSolutionPart2 = listOf(32, 33, 55, 103)

    private const val WAYPOINTS_PATTERN = "roygbv"
    private val WAYPOINTS_ORDER = WAYPOINTS_PATTERN.withIndex().associate { it.value to it.index }
    private val WAYPOINTS_LONGEST_PATH_ORDER =
        (WAYPOINTS_PATTERN.take(1) + WAYPOINTS_PATTERN.drop(1).reversed()).withIndex().associate {
            it.value to it.index
        }

    override fun solvePart1(input: List<String>, isTestRun: Boolean): List<Int> {
        return input.map { line ->
            val pathWithStart = "r$line".map { it }

            calculateRobotDistance(pathWithStart)
        }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): List<Int> {
        return input.map { line ->
            val pathWithStart = "r$line".map { it }
            val pathSortedForLongestDistance = pathWithStart.sortedBy {
                WAYPOINTS_LONGEST_PATH_ORDER.getValue(it)
            }

            calculateRobotDistance(pathSortedForLongestDistance)
        }
    }

    private fun calculateRobotDistance(path: List<Char>) =
        path.windowed(2).sumOf { (from, to) ->
            (WAYPOINTS_ORDER.getValue(to) - (WAYPOINTS_ORDER.getValue(from))).let {
                if (it <= 0) it + WAYPOINTS_PATTERN.length else it
            }
        }
}
