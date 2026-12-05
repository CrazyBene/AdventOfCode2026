package days

import adventofcode.AdventDay
import utils.contains

object Day05 : AdventDay() {
    override val expectedTestSolutionPart1 = 4268
    override val expectedTestSolutionPart2 = 35332647

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        val buttons = input.single().toButtons()

        return findPossibleNumbers(0, buttons) { iteration, _ -> iteration > 3 }.sum()
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Int {
        val buttons = input.single().toButtons()

        return findPossibleNumbers(0, buttons) { _, screenValue -> screenValue > 9999 }.sum()
    }

    private fun findPossibleNumbers(
        screenStartValue: Int,
        buttons: List<Button>,
        shouldStop: (Int, Int) -> Boolean,
    ): Set<Int> {
        val possibleNumbers = mutableSetOf<Int>()

        fun findRecursive(screenValue: Int, iteration: Int) {
            if (screenValue in possibleNumbers || shouldStop(iteration, screenValue)) return
            possibleNumbers += screenValue

            buttons.forEach {
                findRecursive(it(screenValue), iteration + 1)
            }
        }
        findRecursive(screenStartValue, 0)

        return possibleNumbers
    }

    private fun String.toButtons() =
        this.split(' ').map {
            when (it) {
                in Regex("""^\[\d]$""") -> Append(it[1].digitToInt())
                in Regex("""^\[\*\d]$""") -> Multiply(it[2].digitToInt())
                in Regex("""^\[/\d]$""") -> Divide(it[2].digitToInt())
                in Regex("""^\[\d->\d]$""") -> Replace(it[1].digitToInt(), it[4].digitToInt())
                in Regex("""^\[oct]$""") -> Octal
                in Regex("""^\[bksp]$""") -> Backspace

                else -> error("Could not parse button $it.")
            }
        }

    private sealed interface Button : (Int) -> Int

    private class Append(val value: Int) : Button {
        override fun invoke(screenValue: Int): Int {
            return screenValue * 10 + value
        }

        override fun toString() = "[$value]"
    }

    private class Multiply(val value: Int) : Button {
        override fun invoke(screenValue: Int): Int {
            return screenValue * value
        }

        override fun toString() = "[*$value]"
    }

    private class Divide(val value: Int) : Button {
        override fun invoke(screenValue: Int): Int {
            return screenValue / value
        }

        override fun toString() = "[/$value]"
    }

    private class Replace(val find: Int, val replace: Int) : Button {
        override fun invoke(screenValue: Int): Int {
            return screenValue.toString().replace(find.digitToChar(), replace.digitToChar()).toInt()
        }

        override fun toString() = "[$find->$replace]"
    }

    private object Octal : Button {
        override fun invoke(screenValue: Int): Int {
            return screenValue.toString(8).toInt()
        }

        override fun toString() = "[oct]"
    }

    private object Backspace : Button {
        override fun invoke(screenValue: Int): Int {
            return screenValue / 10
        }

        override fun toString() = "[bksp]"
    }
}
