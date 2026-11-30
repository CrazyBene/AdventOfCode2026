package adventofcode

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimedValue
import utils.withoutOutput

private val WARMUP_TIME = 5.seconds

private const val MIN_MEASURED_RUNS = 10
private const val MAX_MEASURED_RUNS = 1000
private val MAX_MEASURE_TIME = 5.seconds

sealed interface BenchmarkPartResult {
    val hasPrint: Boolean
        get() = false

    data class NotMeasured(val partResult: PartResult) : BenchmarkPartResult

    data class Unstable(val firstAnswer: Any, val changedAnswer: Any) : BenchmarkPartResult

    data class Measured(
        val mean: Duration,
        val runs: Int,
        override val hasPrint: Boolean,
    ) : BenchmarkPartResult
}

data class BenchmarkResult(
    val dayNumber: Int,
    val part1Result: BenchmarkPartResult,
    val part2Result: BenchmarkPartResult,
)

/**
 * Benchmark the selected parts of [day] by running them repeatedly. [onPartStarted] is called
 * before a part gets benchmarked, e.g. to show the progress.
 */
fun benchmarkDay(
    day: AdventDay,
    runMode: RunMode = RunMode.BOTH,
    onPartStarted: (dayNumber: Int, partNumber: Int) -> Unit = { _, _ -> },
): BenchmarkResult {
    val part1 =
        if (runMode == RunMode.PART1 || runMode == RunMode.BOTH) {
            onPartStarted(day.dayNumber, 1)
            benchmarkPart { withoutOutput { day.run(RunMode.PART1, it).part1Result } }
        } else BenchmarkPartResult.NotMeasured(PartResult.Skipped(1))

    val part2 =
        if (runMode == RunMode.PART2 || runMode == RunMode.BOTH) {
            onPartStarted(day.dayNumber, 2)
            benchmarkPart { withoutOutput { day.run(RunMode.PART2, it).part2Result } }
        } else BenchmarkPartResult.NotMeasured(PartResult.Skipped(2))

    return BenchmarkResult(day.dayNumber, part1, part2)
}

/**
 * Run the part with [runPart] until the warmup time is over, then measure up to [MAX_MEASURED_RUNS]
 * runs. Tests only run on the first run, and every run has to return the same answer as the first
 * one.
 */
private fun benchmarkPart(
    runPart: (runTests: Boolean) -> Pair<PartResult, Boolean>,
): BenchmarkPartResult {
    val (baseLineResult, _) = runPart(true)
    val baseLineSolution =
        baseLineResult.solution() ?: return BenchmarkPartResult.NotMeasured(baseLineResult)

    var warmupTime = baseLineSolution.duration
    var measuredTime = Duration.ZERO
    val durations = mutableListOf<Duration>()
    var hasPrint = false

    while (
        durations.size < MAX_MEASURED_RUNS &&
            (durations.size < MIN_MEASURED_RUNS || measuredTime < MAX_MEASURE_TIME)
    ) {
        val (partResult, printed) = runPart(false)
        val solution = partResult.solution() ?: return BenchmarkPartResult.NotMeasured(partResult)
        if (solution.value != baseLineSolution.value) {
            return BenchmarkPartResult.Unstable(baseLineSolution.value, solution.value)
        }

        if (warmupTime < WARMUP_TIME) {
            warmupTime += solution.duration
        } else {
            durations += solution.duration
            measuredTime += solution.duration
            hasPrint = hasPrint || printed
        }
    }

    val mean = durations.reduce(Duration::plus) / durations.size
    return BenchmarkPartResult.Measured(mean, durations.size, hasPrint)
}

/** The answer and duration of the puzzle input run, or null when the puzzle was not solved. */
private fun PartResult.solution(): TimedValue<Any>? =
    ((this as? PartResult.Executed)?.puzzleResult as? PuzzleResult.Succeeded)?.solution
