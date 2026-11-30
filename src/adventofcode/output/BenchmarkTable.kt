package adventofcode.output

import adventofcode.BenchmarkPartResult
import adventofcode.BenchmarkResult
import adventofcode.PartResult
import adventofcode.YEAR
import adventofcode.formatDayNumber
import kotlin.time.Duration
import utils.ConsoleColor
import utils.println

private val columns =
    listOf(
        Column("Day", dayColumnWidth, alignRight = true),
        Column("Part 1 (mean, ms)", partColumnWidth, alignRight = true),
        Column("Part 2 (mean, ms)", partColumnWidth, alignRight = true),
        Column("Total (ms)", totalColumnWidth + 3, alignRight = true),
    )

/**
 * Print the [results] as a table with one row per day, the mean time of each part and the total per
 * day. The footer shows the number of measured parts and the total time of all days. Parts that
 * print are marked with `*`, with a note below the table.
 */
fun printBenchmarkTable(results: List<BenchmarkResult>) {
    var totalDuration = Duration.ZERO
    var part1MeasuredCount = 0
    var part2MeasuredCount = 0

    val rows = results.map { (dayNumber, part1Result, part2Result) ->
        if (part1Result.countsAsMeasured()) part1MeasuredCount++
        if (part2Result.countsAsMeasured()) part2MeasuredCount++

        val dayDuration = part1Result.meanOrZero() + part2Result.meanOrZero()
        totalDuration += dayDuration

        listOf(
            formatDayNumber(dayNumber),
            part1Result.toTableString(),
            part2Result.toTableString(),
            if (dayDuration > Duration.ZERO) formatMillis(dayDuration) else "-",
        )
    }

    val footer =
        listOf(
            "Total",
            countOrSkipped(results.map { it.part1Result.partResult() }) {
                "Measured: $part1MeasuredCount/${results.size}"
            },
            countOrSkipped(results.map { it.part2Result.partResult() }) {
                "Measured: $part2MeasuredCount/${results.size}"
            },
            formatMillis(totalDuration),
        )

    printTable("Advent of Code $YEAR - Benchmark", columns, rows, footer)

    val shouldDisplayPrintWarning = results.any { (_, part1Result, part2Result) ->
        part1Result.hasPrint || part2Result.hasPrint
    }

    if (shouldDisplayPrintWarning) {
        println(
            "* These parts have a print, which makes them slower.",
            ConsoleColor.YELLOW,
        )
    }
}

private fun BenchmarkPartResult.countsAsMeasured() =
    this is BenchmarkPartResult.Measured ||
        (this is BenchmarkPartResult.NotMeasured && partResult is PartResult.FreePart)

private fun BenchmarkPartResult.partResult() =
    (this as? BenchmarkPartResult.NotMeasured)?.partResult

private fun BenchmarkPartResult.meanOrZero() =
    if (this is BenchmarkPartResult.Measured) mean else Duration.ZERO
