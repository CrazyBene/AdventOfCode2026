package adventofcode

import adventofcode.output.livePrinter
import adventofcode.output.printBenchmarkDay
import adventofcode.output.printBenchmarkProgress
import adventofcode.output.printBenchmarkTable
import adventofcode.output.printRunProgress
import adventofcode.output.printRunTable
import kotlin.system.exitProcess
import utils.ConsoleColor
import utils.clearLine
import utils.contains
import utils.println
import utils.withoutOutput

private val DAY_REGEX = Regex("""(day)?[0-9]{1,2}""")

private sealed interface Command {
    data class Run(val days: DaySelection, val runMode: RunMode, val runTests: Boolean) : Command

    data class Benchmark(val days: DaySelection, val runMode: RunMode) : Command

    data class Invalid(val message: String) : Command

    data object Help : Command
}

private sealed interface DaySelection {
    val isSingleDay: Boolean
        get() = this is Latest || (this is Days && days.size == 1)

    data object Latest : DaySelection

    data class Days(val days: List<Int>) : DaySelection

    data object All : DaySelection
}

/** Parse the command line [args] and run the resulting command with the given [solvers]. */
fun runCli(args: Array<String>, solvers: Map<Int, AdventDay>) {
    when (val command = parseArgs(args)) {
        is Command.Run -> {
            val daySolvers = resolveSolvers(command.days, solvers)

            if (command.days.isSingleDay) {
                daySolvers.single().run(command.runMode, command.runTests, ::livePrinter)
            } else {
                val results = daySolvers.map { day ->
                    printRunProgress(day.dayNumber)
                    withoutOutput { day.run(command.runMode, command.runTests) }.first
                }
                clearLine()
                printRunTable(results)
            }
        }

        is Command.Benchmark -> {
            val daySolvers = resolveSolvers(command.days, solvers)

            if (command.days.isSingleDay) {
                val result =
                    benchmarkDay(daySolvers.single(), command.runMode, ::printBenchmarkProgress)
                clearLine()
                printBenchmarkDay(result)
            } else {
                val results = daySolvers.map {
                    benchmarkDay(it, command.runMode, ::printBenchmarkProgress)
                }
                clearLine()
                printBenchmarkTable(results)
            }
        }

        is Command.Help -> printHelp()

        is Command.Invalid -> failUsage(command.message)
    }
}

/**
 * Parse the command line [args] into a [Command]. Never prints or exits, invalid arguments return
 * [Command.Invalid] with the reason instead.
 */
private fun parseArgs(args: Array<String>): Command {
    var all = false
    val days = mutableSetOf<Int>()
    var runMode = RunMode.BOTH
    var runTests = true
    var benchmark = false
    var help = false

    for (arg in args) {
        when (val token = arg.lowercase()) {
            "all" -> all = true
            "part1",
            "part2",
            "both" -> runMode = RunMode.valueOf(token.uppercase())
            "notest" -> runTests = false
            "benchmark" -> benchmark = true
            "help" -> help = true
            in DAY_REGEX -> days.add(token.removePrefix("day").toInt())

            else -> return Command.Invalid("Unknown argument '$arg'")
        }
    }

    val selection =
        when {
            all -> DaySelection.All
            days.isNotEmpty() -> DaySelection.Days(days.sorted())
            else -> DaySelection.Latest
        }

    return when {
        help -> Command.Help

        benchmark && !runTests ->
            Command.Invalid(
                "'benchmark' always checks the test first, 'notest' cannot be combined with it",
            )

        benchmark -> Command.Benchmark(selection, runMode)
        else -> Command.Run(selection, runMode, runTests)
    }
}

private fun resolveSolvers(selection: DaySelection, solvers: Map<Int, AdventDay>): List<AdventDay> {
    if (solvers.isEmpty())
        fail(
            "No solvers found. Create e.g. src/days/Day01.kt (package days) with 'object Day01 : AdventDay()' to get started.",
        )

    return when (selection) {
        is DaySelection.Latest -> listOf(resolveSolver(solvers.keys.max(), solvers))
        is DaySelection.Days -> selection.days.map { resolveSolver(it, solvers) }
        is DaySelection.All -> solvers.values.toList()
    }
}

private fun resolveSolver(day: Int, solvers: Map<Int, AdventDay>): AdventDay {
    if (day !in EVENT_DAYS)
        fail(
            "Day $day does not exist, Advent of Code $YEAR has days ${EVENT_DAYS.first}-${EVENT_DAYS.last}",
        )

    return solvers[day]
        ?: fail(
            "No solver for day $day implemented yet. Available days: ${solvers.keys.joinToString(", ")}",
        )
}

private fun fail(message: String): Nothing {
    println("Error: $message", ConsoleColor.RED)
    exitProcess(0)
}

private fun failUsage(message: String): Nothing {
    println("Error: $message", ConsoleColor.RED)
    println()
    printHelp()
    exitProcess(0)
}

private fun printHelp() {
    println(
        """
        Advent of Code $YEAR

        Usage:
          kotlin run [day...|all] [part1|part2|both] [notest|benchmark]
          kotlin run help

        Arguments (any order, for several parts the last one wins):
          day        Day(s) to run, e.g. 5, 05, day5 or day05 (default: latest existing day),
                     several days print a summary table
          part1      Only run part 1
          part2      Only run part 2
          both       Run both parts (default)
          notest     Skip the test input and only run the puzzle input
          all        Run all days and print a summary table, given days are ignored
          benchmark  Run the puzzle input repeatedly and show the mean time, the test only
                     runs on the first run
          help       Show this help

        Examples:
          kotlin run                 Run the latest day
          kotlin run 3 part2         Run part 2 of day 3
          kotlin run 4 5 6           Run days 4, 5 and 6
          kotlin run all part1       Run part 1 of all days
          kotlin run all notest      Run all days without tests
          kotlin run benchmark       Benchmark the latest day
        """
            .trimIndent(),
    )
}
