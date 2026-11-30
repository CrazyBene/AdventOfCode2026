package adventofcode.output

import adventofcode.BenchmarkPartResult
import adventofcode.BenchmarkResult
import adventofcode.PartResult
import adventofcode.YEAR
import adventofcode.formatDayNumber

private const val MEASURED_TEXT = "%10s ms (mean of %4d runs)"
private val MEASURED_WIDTH = MEASURED_TEXT.format("", 0).length

/** Print the benchmark of a single day as a few lines. */
fun printBenchmarkDay(result: BenchmarkResult) {
    val title = "Advent of Code $YEAR - Day ${formatDayNumber(result.dayNumber)} - Benchmark"
    println(title)
    println("-".repeat(title.length))

    val parts =
        listOf(1 to result.part1Result, 2 to result.part2Result).filterNot { (_, partResult) ->
            partResult is BenchmarkPartResult.NotMeasured &&
                partResult.partResult is PartResult.Skipped
        }

    parts.forEach { (partNumber, partResult) ->
        val text =
            when (partResult) {
                is BenchmarkPartResult.Measured ->
                    MEASURED_TEXT.format(formatMillis(partResult.mean), partResult.runs)
                is BenchmarkPartResult.Unstable,
                is BenchmarkPartResult.NotMeasured -> partResult.toTableString()
            }
        val marker = if (partResult.hasPrint) " *" else ""
        println("Part $partNumber:${text.padStart(MEASURED_WIDTH)}$marker")
    }

    val partsWithPrint = parts.filter { (_, partResult) -> partResult.hasPrint }
    if (partsWithPrint.isNotEmpty()) {
        println()
        println(
            "* ${partsWithPrint.joinToString(" and ") { "Part ${it.first}" }} has a print, which makes it slower.",
        )
    }
}
