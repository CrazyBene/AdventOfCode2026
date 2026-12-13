package days

import adventofcode.AdventDay

object Day11 : AdventDay() {
    override val expectedTestSolutionPart1 = 3545L
    override val expectedTestSolutionPart2 = 40L

    private val ADD_INSTRUCTION_REGEX = Regex("""^acc = acc \+ (-?\d+)( if acc ([<>]) (-?\d+))?$""")
    private val SUBTRACT_FROM_INSTRUCTION_REGEX =
        Regex("""^acc = (-?\d+) - acc( if acc ([<>]) (-?\d+))?$""")

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Long {
        val instructions = input.toInstructions()

        return instructions.fold(2026L) { acc, instruction ->
            instruction.run(acc)
        }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Long {
        val instructions = input.toInstructions()

        return instructions
            .reversed()
            .fold(listOf(2026L..2026L)) { acc, instruction ->
                acc.flatMap {
                    instruction.inverse(it)
                }.merge()
            }
            .sumOf { it.last - it.first + 1 }
    }

    private fun List<String>.toInstructions() =
        this.map {
            it.toInstruction()
        }

    private fun String.toInstruction(): Instruction {
        ADD_INSTRUCTION_REGEX.matchEntire(this)?.destructured?.let {
            [valueToAdd, _, symbol, conditionValue] ->
            val condition = parseCondition(symbol, conditionValue)
            return AddToAccInstruction(valueToAdd.toLong(), condition)
        }
        SUBTRACT_FROM_INSTRUCTION_REGEX.matchEntire(this)?.destructured?.let {
            [fromValue, _, symbol, conditionValue] ->
            val condition = parseCondition(symbol, conditionValue)
            return SubtractFromInstruction(fromValue.toLong(), condition)
        }

        error("Could not parse instruction $this.")
    }

    private fun parseCondition(symbol: String, conditionValue: String): Condition? {
        return if (symbol.isNotEmpty())
            Condition(ConditionSymbol.fromChar(symbol.single()), conditionValue.toLong())
        else null
    }

    private infix fun LongRange.intersect(other: LongRange) =
        maxOf(first, other.first)..minOf(last, other.last)

    private fun List<LongRange>.merge(): List<LongRange> {
        val merged = mutableListOf<LongRange>()
        for (range in sortedBy { it.first }) {
            val last = merged.lastOrNull()
            if (last != null && range.first <= last.last + 1) {
                merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)
            } else {
                merged += range
            }
        }
        return merged
    }

    private enum class ConditionSymbol {
        GREATER,
        SMALLER;

        companion object {
            fun fromChar(char: Char) =
                when (char) {
                    '>' -> GREATER
                    '<' -> SMALLER

                    else -> error("Could not parse $char to ConditionSymbol.")
                }
        }
    }

    private class Condition(val symbol: ConditionSymbol, val value: Long) {
        fun evaluate(acc: Long): Boolean {
            return when (symbol) {
                ConditionSymbol.GREATER -> acc > value
                ConditionSymbol.SMALLER -> acc < value
            }
        }

        val trueRange
            get() =
                when (symbol) {
                    ConditionSymbol.GREATER -> (value + 1)..Long.MAX_VALUE
                    ConditionSymbol.SMALLER -> Long.MIN_VALUE..(value - 1)
                }

        val falseRange
            get() =
                when (symbol) {
                    ConditionSymbol.GREATER -> Long.MIN_VALUE..value
                    ConditionSymbol.SMALLER -> value..Long.MAX_VALUE
                }

        override fun toString(): String {
            return " if acc $symbol $value"
        }
    }

    private abstract class Instruction(val condition: Condition?) {
        abstract fun run(acc: Long): Long

        abstract fun inverse(acc: LongRange): List<LongRange>
    }

    private class AddToAccInstruction(val value: Long, condition: Condition?) :
        Instruction(condition) {
        override fun run(acc: Long): Long {
            return if (condition?.evaluate(acc) != false) acc + value else acc
        }

        override fun inverse(acc: LongRange): List<LongRange> {
            val before = (acc.first - value)..(acc.last - value)
            val ran = if (condition == null) before else before intersect condition.trueRange

            val same =
                if (condition == null) LongRange.EMPTY else acc intersect condition.falseRange

            return listOf(ran, same).filterNot { it.isEmpty() }
        }

        override fun toString(): String {
            return "acc = acc + $value${condition?.toString() ?: ""}"
        }
    }

    private class SubtractFromInstruction(val value: Long, condition: Condition?) :
        Instruction(condition) {
        override fun run(acc: Long): Long {
            return if (condition?.evaluate(acc) != false) value - acc else acc
        }

        override fun inverse(acc: LongRange): List<LongRange> {
            val before = (value - acc.last)..(value - acc.first)
            val ran = if (condition == null) before else before intersect condition.trueRange

            val same =
                if (condition == null) LongRange.EMPTY else acc intersect condition.falseRange

            return listOf(ran, same).filterNot { it.isEmpty() }
        }

        override fun toString(): String {
            return "acc = $value - acc${condition?.toString() ?: ""}"
        }
    }
}
