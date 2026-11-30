package adventofcode.output

import adventofcode.DayEvent
import adventofcode.PartResult
import adventofcode.PuzzleResult
import adventofcode.TestResult
import adventofcode.YEAR
import adventofcode.formatDayNumber
import utils.ConsoleColor
import utils.println

/**
 * Print each step of [adventofcode.AdventDay.run] while a day is running, used as its `onEvent`.
 */
fun livePrinter(event: DayEvent) {
    when (event) {
        is DayEvent.DayStarted -> {
            val title = "Advent of Code $YEAR - Day ${formatDayNumber(event.dayNumber)}"
            println(title)
            println("-".repeat(title.length))
        }
        is DayEvent.PartStarted -> {
            println()
            if (event.partNumber == 2) {
                println("-".repeat(16))
                println()
            }
            println("Running part ${event.partNumber}...")
        }
        is DayEvent.TestCompleted -> printTestResult(event.partNumber, event.testResult)
        is DayEvent.PuzzleStarted -> {
            println()
            println("Running puzzle input...")
        }
        is DayEvent.PartCompleted -> printPartCompleted(event.partResult)
        is DayEvent.DayFinished -> println()
    }
}

private fun printTestResult(partNumber: Int, testResult: TestResult) {
    when (testResult) {
        is TestResult.Skipped -> println("» Test runs disabled, skipping test.", ConsoleColor.CYAN)
        is TestResult.MissingInput ->
            println("» Missing test input file, skipping test.", ConsoleColor.CYAN)
        is TestResult.MissingExpectedSolution ->
            println(
                "» No expected test solution, test returned ${testResult.result.value} - took ${testResult.result.duration.toHumanReadable()}",
                ConsoleColor.YELLOW,
            )
        is TestResult.Failed -> {
            val actual = testResult.result.value
            val expected = testResult.expectedSolution
            println(
                "[FAIL] Part $partNumber test returned ${describe(actual, expected)}, expected ${
                    describe(
                        expected,
                        actual,
                    )
                } - took ${testResult.result.duration.toHumanReadable()}",
                ConsoleColor.RED,
            )
        }
        is TestResult.Crashed ->
            println(
                "[CRASH] Part $partNumber test crashed after ${testResult.duration.toHumanReadable()}:\n${
                    testResult.exception.stackTraceToString().trimEnd()
                }",
                ConsoleColor.RED,
            )
        is TestResult.Succeeded ->
            println(
                "[OK] Passed part $partNumber test - took ${testResult.result.duration.toHumanReadable()}",
                ConsoleColor.GREEN,
            )
    }
}

private fun printPartCompleted(part: PartResult) {
    when (part) {
        is PartResult.FreePart ->
            println("» Part ${part.partNumber} is free, no solution needed.", ConsoleColor.GREEN)
        is PartResult.NotImplemented ->
            println(
                "» Part ${part.partNumber} not implemented yet, skipping part.",
                ConsoleColor.YELLOW,
            )
        is PartResult.Skipped -> println("» Part ${part.partNumber} skipped", ConsoleColor.CYAN)
        is PartResult.Executed ->
            when (val puzzleResult = part.puzzleResult) {
                is PuzzleResult.MissingInput ->
                    println("» Missing puzzle input file, skipping run.", ConsoleColor.YELLOW)
                is PuzzleResult.Skipped -> {
                    println()
                    println("» Test run failed, skipping puzzle run.", ConsoleColor.CYAN)
                }
                is PuzzleResult.Crashed ->
                    println(
                        "[CRASH] Part ${part.partNumber} crashed after ${puzzleResult.duration.toHumanReadable()}:\n${
                            puzzleResult.exception.stackTraceToString().trimEnd()
                        }",
                        ConsoleColor.RED,
                    )
                is PuzzleResult.Succeeded ->
                    println(
                        "> Solution for part ${part.partNumber}: ${puzzleResult.solution.value} - took ${puzzleResult.solution.duration.toHumanReadable()}",
                        ConsoleColor.MAGENTA,
                    )
            }
    }
}

/**
 * Describe [value] for an error message. Adds the type when [value] looks the same as [other], as
 * e.g. `3` (Int) and `3` (Long) are not equal.
 */
private fun describe(value: Any, other: Any): String =
    if (value.toString() == other.toString()) "$value (${value.javaClass.simpleName})" else "$value"
