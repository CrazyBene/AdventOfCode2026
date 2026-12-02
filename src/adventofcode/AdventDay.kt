package adventofcode

import kotlin.time.Duration
import kotlin.time.TimedValue
import kotlin.time.measureTimedValue
import utils.readFile
import utils.splitBy

const val YEAR = 2026
val EVENT_DAYS = 1..12

sealed interface TestResult {
    data object Skipped : TestResult

    data object MissingInput : TestResult

    data class MissingExpectedSolution(val result: TimedValue<Any>) : TestResult

    data class Failed(val expectedSolution: Any, val result: TimedValue<Any>) : TestResult

    data class Crashed(val exception: Throwable, val duration: Duration) : TestResult

    data class Succeeded(val result: TimedValue<Any>) : TestResult
}

sealed interface PuzzleResult {
    data object Skipped : PuzzleResult

    data object MissingInput : PuzzleResult

    data class Crashed(val exception: Throwable, val duration: Duration) : PuzzleResult

    data class Succeeded(val solution: TimedValue<Any>) : PuzzleResult
}

sealed interface PartResult {
    val partNumber: Int

    data class FreePart(override val partNumber: Int) : PartResult

    data class NotImplemented(override val partNumber: Int) : PartResult

    data class Skipped(override val partNumber: Int) : PartResult

    data class Executed(
        override val partNumber: Int,
        val testResult: TestResult,
        val puzzleResult: PuzzleResult,
    ) : PartResult
}

data class AdventDayResult(
    val dayNumber: Int,
    val part1Result: PartResult,
    val part2Result: PartResult,
)

sealed interface DayEvent {
    data class DayStarted(val dayNumber: Int) : DayEvent

    data class PartStarted(val partNumber: Int) : DayEvent

    data class TestCompleted(val partNumber: Int, val testResult: TestResult) : DayEvent

    data class PuzzleStarted(val partNumber: Int) : DayEvent

    data class PartCompleted(val partResult: PartResult) : DayEvent

    data class DayFinished(val dayNumber: Int) : DayEvent
}

enum class RunMode {
    PART1,
    PART2,
    BOTH,
}

object FreePart

data class TestCases(val solutions: List<Any>) {
    constructor(vararg solutions: Any) : this(solutions.toList())

    override fun toString() = "TestCases${solutions}"
}

fun formatDayNumber(dayNumber: Int) = dayNumber.toString().padStart(2, '0')

/**
 * Base class for the solution of a day. Each day is an `object DayXX : AdventDay()` in the `days`
 * package, the day number is taken from the name.
 *
 * The inputs are read from the `input` directory: `DayXXTestInput.txt` for the test and
 * `DayXXPuzzleInput.txt` for the puzzle. A part uses `DayXXTestInputPart1.txt` or
 * `DayXXTestInputPart2.txt` instead when that file exists. A day can override the inputs, e.g. to
 * use an example written in the code.
 */
abstract class AdventDay {
    val dayNumber =
        javaClass.simpleName.substringAfter("Day").toIntOrNull() ?: error("Day number missing")
    private val dayNumberString = formatDayNumber(dayNumber)

    protected open val testCaseSeparator = "--- example ---"

    protected open val testInput: List<String>? by lazy {
        readFile("input/Day${dayNumberString}TestInput.txt")
    }
    protected open val testInputPart1: List<String>? by lazy {
        readFile("input/Day${dayNumberString}TestInputPart1.txt") ?: testInput
    }
    protected open val testInputPart2: List<String>? by lazy {
        readFile("input/Day${dayNumberString}TestInputPart2.txt") ?: testInput
    }
    protected open val puzzleInput: List<String>? by lazy {
        readFile("input/Day${dayNumberString}PuzzleInput.txt")
    }

    protected open val expectedTestSolutionPart1: Any? = null
    protected open val expectedTestSolutionPart2: Any? = null

    protected open fun solvePart1(input: List<String>, isTestRun: Boolean): Any =
        throw NotImplementedError()

    protected open fun solvePart2(input: List<String>, isTestRun: Boolean): Any =
        throw NotImplementedError()

    /**
     * Run the parts selected by [runMode]. Each part first runs on the test input (unless
     * [runTests] is false), the puzzle input only runs when the test did not fail or crash.
     * [onEvent] is called for each step to print the progress live.
     */
    fun run(
        runMode: RunMode,
        runTests: Boolean = true,
        onEvent: (DayEvent) -> Unit = {},
    ): AdventDayResult {
        onEvent(DayEvent.DayStarted(dayNumber))

        val part1 =
            if (runMode == RunMode.PART1 || runMode == RunMode.BOTH) {
                runPart(
                    1,
                    ::solvePart1,
                    testInputPart1,
                    expectedTestSolutionPart1,
                    puzzleInput,
                    runTests,
                    onEvent,
                )
            } else skipped(1, onEvent)

        val part2 =
            if (runMode == RunMode.PART2 || runMode == RunMode.BOTH) {
                runPart(
                    2,
                    ::solvePart2,
                    testInputPart2,
                    expectedTestSolutionPart2,
                    puzzleInput,
                    runTests,
                    onEvent,
                )
            } else skipped(2, onEvent)

        onEvent(DayEvent.DayFinished(dayNumber))
        return AdventDayResult(dayNumber, part1, part2)
    }

    private fun runPart(
        partNumber: Int,
        solver: (List<String>, Boolean) -> Any,
        testInput: List<String>?,
        expectedTestSolutionPart: Any?,
        puzzleInput: List<String>?,
        runTests: Boolean,
        onEvent: (DayEvent) -> Unit,
    ): PartResult {
        onEvent(DayEvent.PartStarted(partNumber))

        if (expectedTestSolutionPart == FreePart) {
            val freePart = PartResult.FreePart(partNumber)
            onEvent(DayEvent.PartCompleted(freePart))
            return freePart
        }

        val testResult = runTestInput(solver, testInput, expectedTestSolutionPart, runTests)
        if (testResult is TestResult.Crashed && testResult.exception is NotImplementedError) {
            return notImplemented(partNumber, onEvent)
        }
        onEvent(DayEvent.TestCompleted(partNumber, testResult))

        val puzzleResult =
            if (testResult !is TestResult.Failed && testResult !is TestResult.Crashed) {
                onEvent(DayEvent.PuzzleStarted(partNumber))
                runPuzzleInput(solver, puzzleInput)
            } else PuzzleResult.Skipped
        if (puzzleResult is PuzzleResult.Crashed && puzzleResult.exception is NotImplementedError) {
            return notImplemented(partNumber, onEvent)
        }

        val finalPartResult = PartResult.Executed(partNumber, testResult, puzzleResult)
        onEvent(DayEvent.PartCompleted(finalPartResult))
        return finalPartResult
    }

    private fun skipped(partNumber: Int, onEvent: (DayEvent) -> Unit): PartResult {
        val result = PartResult.Skipped(partNumber)
        onEvent(DayEvent.PartStarted(partNumber))
        onEvent(DayEvent.PartCompleted(result))
        return result
    }

    private fun notImplemented(partNumber: Int, onEvent: (DayEvent) -> Unit): PartResult {
        val result = PartResult.NotImplemented(partNumber)
        onEvent(DayEvent.PartCompleted(result))
        return result
    }

    private fun runTestInput(
        solver: (List<String>, Boolean) -> Any,
        testInput: List<String>?,
        expectedTestSolution: Any?,
        runTests: Boolean,
    ): TestResult {
        if (!runTests) {
            return TestResult.Skipped
        }

        if (testInput == null) {
            return TestResult.MissingInput
        }

        val (result, duration) =
            measureTimedValue {
                runCatching {
                    if (expectedTestSolution is TestCases) {
                        val cases = testInput.splitBy { it == testCaseSeparator }
                        TestCases(cases.map { solver.invoke(it, true) }.toList())
                    } else {
                        solver.invoke(testInput, true)
                    }
                }
            }
        val value = result.getOrElse {
            return TestResult.Crashed(it, duration)
        }
        val testResult = TimedValue(value, duration)

        if (expectedTestSolution == null) {
            return TestResult.MissingExpectedSolution(testResult)
        }

        if (value != expectedTestSolution) {
            return TestResult.Failed(expectedTestSolution, testResult)
        }

        return TestResult.Succeeded(testResult)
    }

    private fun runPuzzleInput(
        solver: (List<String>, Boolean) -> Any,
        puzzleInput: List<String>?,
    ): PuzzleResult {
        if (puzzleInput == null) {
            return PuzzleResult.MissingInput
        }

        val (result, duration) =
            measureTimedValue { runCatching { solver.invoke(puzzleInput, false) } }
        val value = result.getOrElse {
            return PuzzleResult.Crashed(it, duration)
        }
        return PuzzleResult.Succeeded(TimedValue(value, duration))
    }
}
