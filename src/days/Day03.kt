package days

import adventofcode.AdventDay
import adventofcode.TestCases

object Day03 : AdventDay() {
    override val expectedTestSolutionPart1 = TestCases(1, 1, 1, 1, 2, 2, 2, 2, 5, 30)
    override val expectedTestSolutionPart2 = TestCases(1, 1, 1, 1, 6, 6, 5, 196)

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        val treePositions = input.getTreePositions()

        return treePositions.sumOf { topLeftCorner ->
            val topRightCorners = treePositions.filter {
                it.x > topLeftCorner.x && it.y == topLeftCorner.y
            }

            topRightCorners.sumOf { topRightCorner ->
                if (
                    treePositions.contains(
                        Position(
                            topLeftCorner.x,
                            topLeftCorner.y + topRightCorner.x - topLeftCorner.x,
                        ),
                    ) &&
                        treePositions.contains(
                            Position(
                                topRightCorner.x,
                                topLeftCorner.y + topRightCorner.x - topLeftCorner.x,
                            ),
                        )
                ) {
                    1
                } else 0
            }
        }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Int {
        val treePositions = input.getTreePositions()

        return treePositions.sumOf { topLeftCorner ->
            val topRightCorners = treePositions.filter {
                it.x > topLeftCorner.x && it.y >= topLeftCorner.y
            }

            topRightCorners.sumOf { topRightCorner ->
                val xDiff = topLeftCorner.x - topRightCorner.x
                val yDiff = topLeftCorner.y - topRightCorner.y

                if (
                    treePositions.contains(
                        Position(topLeftCorner.x + yDiff, topLeftCorner.y - xDiff),
                    ) &&
                        treePositions.contains(
                            Position(topRightCorner.x + yDiff, topRightCorner.y - xDiff),
                        )
                ) {
                    1
                } else 0
            }
        }
    }

    private data class Position(val x: Int, val y: Int)

    private fun List<String>.getTreePositions() =
        this.flatMapIndexed { y, line ->
            line.mapIndexedNotNull { x, char ->
                if (char == '#') Position(x, y) else null
            }
        }.toSet()
}
