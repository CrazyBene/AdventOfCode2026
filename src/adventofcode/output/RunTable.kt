package adventofcode.output

import adventofcode.AdventDayResult
import adventofcode.PartResult
import adventofcode.PuzzleResult
import adventofcode.YEAR
import adventofcode.formatDayNumber

private val columns =
    listOf(
        Column("Day", dayColumnWidth, alignRight = true),
        Column("Part 1", partColumnWidth),
        Column("Part 2", partColumnWidth),
    )

/**
 * Print the [results] as a table with one row per day and the result of each part, with the number
 * of solved parts in the footer.
 */
fun printRunTable(results: List<AdventDayResult>) {
    var part1SolvedCount = 0
    var part2SolvedCount = 0

    val rows = results.map { (dayNumber, part1Result, part2Result) ->
        if (part1Result.countsAsSolved()) part1SolvedCount++
        if (part2Result.countsAsSolved()) part2SolvedCount++

        listOf(
            formatDayNumber(dayNumber),
            part1Result.toTableString(),
            part2Result.toTableString(),
        )
    }

    val footer =
        listOf(
            "Total",
            countOrSkipped(results.map { it.part1Result }) {
                "Solved: $part1SolvedCount/${results.size}"
            },
            countOrSkipped(results.map { it.part2Result }) {
                "Solved: $part2SolvedCount/${results.size}"
            },
        )

    printTable(
        "Advent of Code $YEAR",
        columns,
        rows,
        footer,
    )
}

private fun PartResult.countsAsSolved() =
    this is PartResult.FreePart ||
        (this is PartResult.Executed && this.puzzleResult is PuzzleResult.Succeeded)
