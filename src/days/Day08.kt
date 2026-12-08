package days

import adventofcode.AdventDay
import kotlin.math.ceil
import kotlin.math.sqrt

object Day08 : AdventDay() {
    override val expectedTestSolutionPart1 = "dceacbed"
    override val expectedTestSolutionPart2 = "edebcaac"

    override fun solvePart1(input: List<String>, isTestRun: Boolean): String {
        val [seed, passwordStartPosition, passwordLength] = input.toPasswordRule()

        val passwordStartIndex = passwordStartPosition - 1
        return buildExtendedSeed(seed, passwordStartIndex + passwordLength)
            .substring(passwordStartIndex, passwordStartIndex + passwordLength)
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): String {
        val [seed, passwordStartPosition, passwordLength] = input.toPasswordRule()

        val passwordStartIndex = passwordStartPosition - 1 + 100_000_000_000_000L
        return passwordAt(seed, passwordStartIndex, passwordLength)
    }

    private fun List<String>.toPasswordRule(): Triple<String, Int, Int> {
        val seed = this[0].substringAfter("Seed: ")
        val passwordStartPosition = this[1].substringAfter("Password start: ").toInt()
        val passwordLength = this[2].substringAfter("Password length: ").toInt()

        return Triple(seed, passwordStartPosition, passwordLength)
    }

    private fun buildExtendedSeed(seed: String, minLength: Int) = buildString {
        append(seed)
        generateSequence(1) { it + 1 }
            .takeWhile { length < minLength }
            .forEach { step ->
                append(substring(step - 1, step - 1 + step).reversed())
            }
    }

    private fun passwordAt(seed: String, startIndex: Long, length: Int) = buildString {
        (startIndex..<startIndex + length).forEach {
            append(passwordLetterAt(seed, it))
        }
    }

    private tailrec fun passwordLetterAt(seed: String, index: Long): Char {
        if (index in seed.indices) return seed[index.toInt()]

        val positionAfterSeed = index - (seed.length - 1)

        val step = ceil((-1 + sqrt((1 + 8 * positionAfterSeed).toDouble())) / 2).toLong()
        val stepEnd = step * (step + 1) / 2
        val offsetFromStepEnd = stepEnd - positionAfterSeed

        val sourceIndex = step + offsetFromStepEnd - 1L
        return passwordLetterAt(seed, sourceIndex)
    }
}
