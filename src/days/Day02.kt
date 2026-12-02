package days

import adventofcode.AdventDay
import adventofcode.TestCases

object Day02 : AdventDay() {
    override val expectedTestSolutionPart1 = TestCases(16, 11, 30, 35)
    override val expectedTestSolutionPart2 = TestCases(32, 33, 55, 103)

    private const val WAYPOINTS_PATTERN = "roygbv"
    private val WAYPOINTS_ORDER = WAYPOINTS_PATTERN.withIndex().associate { it.value to it.index }
    private val WAYPOINTS_LONGEST_PATH_ORDER =
        (WAYPOINTS_PATTERN.take(1) + WAYPOINTS_PATTERN.drop(1).reversed()).withIndex().associate {
            it.value to it.index
        }

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        val pathWithStart = "r${input.single()}".map { it }

        return calculateRobotDistance(pathWithStart)
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Int {
        val pathWithStart = "r${input.single()}".map { it }

        // Naive approach of sorting the complete path.
        //        val pathSortedForLongestDistance = pathWithStart.sortedBy {
        //            WAYPOINTS_LONGEST_PATH_ORDER.getValue(it)
        //        }
        //
        //        return calculateRobotDistance(pathSortedForLongestDistance)

        // A faster method which does not sort the whole path, but rather counts the number of
        // waypoint per color and only needs to sort a list of the length of different colors.
        val waypointsWithCount =
            pathWithStart
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedBy { WAYPOINTS_LONGEST_PATH_ORDER.getValue(it.key) }
        val distanceWhileSameColor =
            waypointsWithCount.sumOf { it.value - 1 } * WAYPOINTS_PATTERN.length
        val distanceBetweenDifferentColors =
            calculateRobotDistance(waypointsWithCount.map { it.key })

        return distanceBetweenDifferentColors + distanceWhileSameColor
    }

    private fun calculateRobotDistance(path: List<Char>) =
        path.windowed(2).sumOf { (from, to) ->
            (WAYPOINTS_ORDER.getValue(to) - (WAYPOINTS_ORDER.getValue(from))).let {
                if (it <= 0) it + WAYPOINTS_PATTERN.length else it
            }
        }
}
