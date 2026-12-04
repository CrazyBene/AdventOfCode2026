package days

import adventofcode.AdventDay
import utils.bucketed

object Day04 : AdventDay() {
    override val expectedTestSolutionPart1 = 16
    override val expectedTestSolutionPart2 = 16

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        return input.sumOf { barcode ->
            (1..barcode.length).first { patternLength ->
                checkPattern(barcode.substring(0, patternLength), barcode)
            }
        }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Int {
        val singleBarcode = input.joinToString("")

        return (1..singleBarcode.length).first { patternLength ->
            checkPattern(singleBarcode.substring(0, patternLength), singleBarcode)
        }
    }

    private fun checkPattern(pattern: String, barcode: String): Boolean {
        val buckets = barcode.bucketed(pattern.length)

        return buckets.all {
            it.filter { it != '?' }.distinct().size <= 1
        }
    }
}
