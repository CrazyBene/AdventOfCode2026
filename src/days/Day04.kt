package days

import adventofcode.AdventDay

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
        val chunks = barcode.chunked(pattern.length)

        return pattern.indices.all { pos ->
            chunks.mapNotNull {
                it.getOrNull(pos)
            }.filter { it != '?' }.distinct().size <=1
        }
    }
}
