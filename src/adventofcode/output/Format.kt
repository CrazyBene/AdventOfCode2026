package adventofcode.output

import adventofcode.BenchmarkPartResult
import adventofcode.PartResult
import adventofcode.PuzzleResult
import adventofcode.TestResult
import adventofcode.formatDayNumber
import kotlin.time.Duration
import kotlin.time.DurationUnit
import utils.ConsoleColor
import utils.fitTo
import utils.overwriteLine

const val dayColumnWidth = 7
const val partColumnWidth = 33
const val totalColumnWidth = 10

class Column(val header: String, val width: Int, val alignRight: Boolean = false)

/**
 * Print a box table with the [title] in its top border, a header, the [rows] and a [footer] row
 * below a separator.
 */
fun printTable(
    title: String,
    columns: List<Column>,
    rows: List<List<String>>,
    footer: List<String>,
) {
    fun border(left: String, middle: String, right: String) =
        columns.joinToString(middle, left, right) { "─".repeat(it.width) }

    fun row(cells: List<String>) =
        cells.zip(columns).joinToString(" │ ", "│ ", " │") { (cell, column) ->
            cell.fitTo(column.width - 2, column.alignRight)
        }

    val topBorder = border("┌", "┬", "┐")
    println(topBorder.take(2) + " $title " + topBorder.drop(title.length + 4))
    println(row(columns.map { it.header }))
    println(border("├", "┼", "┤"))
    rows.forEach { println(row(it)) }
    println(border("├", "┼", "┤"))
    println(row(footer))
    println(border("└", "┴", "┘"))
}

/** Print the progress of a running multi-day run on a single line, which gets overwritten. */
fun printRunProgress(dayNumber: Int) {
    overwriteLine(
        "Running day ${formatDayNumber(dayNumber)}...",
        ConsoleColor.CYAN,
    )
}

/** Print the progress of a running benchmark on a single line, which gets overwritten. */
fun printBenchmarkProgress(dayNumber: Int, partNumber: Int) {
    overwriteLine(
        "Benchmarking day ${formatDayNumber(dayNumber)} part $partNumber...",
        ConsoleColor.CYAN,
    )
}

/** Format [duration] in milliseconds with 3 decimals, so times in a column are comparable. */
fun formatMillis(duration: Duration): String {
    if (duration == Duration.ZERO) return "0.000"

    val millis = duration.toDouble(DurationUnit.MILLISECONDS)
    return if (millis < 0.001) "<0.001" else "%.3f".format(millis)
}

/** Format [Duration] to a human-readable string. */
fun Duration.toHumanReadable(): String {
    val nanos = inWholeNanoseconds
    if (nanos < 1000) {
        return "${nanos}ns"
    }
    val micros = inWholeMicroseconds
    if (micros < 1000) {
        return "${micros}µs"
    }
    val millis = toDouble(DurationUnit.MILLISECONDS)
    if (millis < 1000.0) {
        return "%.2fms".format(millis)
    }
    val seconds = toDouble(DurationUnit.SECONDS)
    return "%.2fs".format(seconds)
}

/**
 * The footer cell for a part column: `[SKIPPED]` when the part was skipped for all days, else
 * [count].
 */
fun countOrSkipped(partResults: List<PartResult?>, count: () -> String) =
    if (partResults.all { it is PartResult.Skipped }) "[Skipped]" else count()

fun PartResult.toTableString() =
    when (this) {
        is PartResult.FreePart -> "[Free]"
        is PartResult.NotImplemented -> "[Not Implemented]"
        is PartResult.Skipped -> "[Skipped]"
        is PartResult.Executed -> {
            when (testResult) {
                is TestResult.Failed -> "[FAIL] (Test)"
                is TestResult.Crashed ->
                    "[CRASH] (Test) ${testResult.exception.javaClass.simpleName}"

                is TestResult.Skipped,
                is TestResult.MissingInput,
                is TestResult.MissingExpectedSolution,
                is TestResult.Succeeded -> puzzleResult.toTableString()
            }
        }
    }

fun PuzzleResult.toTableString() =
    when (this) {
        is PuzzleResult.Succeeded -> {
            val prefix = "[OK]  "
            val duration = " (${solution.duration.toHumanReadable()})"

            val answer =
                solution.value
                    .toString()
                    .fitTo(partColumnWidth - 2 - prefix.length - duration.length)

            "$prefix${answer.trimEnd()}$duration"
        }
        is PuzzleResult.Crashed -> "[CRASH] ${exception.javaClass.simpleName}"
        is PuzzleResult.MissingInput -> "[Missing Puzzle Input]"
        is PuzzleResult.Skipped -> "[Skipped]"
    }

fun BenchmarkPartResult.toTableString() =
    when (this) {
        is BenchmarkPartResult.NotMeasured -> partResult.toTableString()
        is BenchmarkPartResult.Unstable -> "[UNSTABLE] $firstAnswer -> $changedAnswer"
        is BenchmarkPartResult.Measured -> (if (hasPrint) "* " else "") + formatMillis(mean)
    }
