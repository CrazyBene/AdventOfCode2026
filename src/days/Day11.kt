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

        //        return instructions
        //            .reversed()
        //            .fold(setOf(2026L)) { acc, instruction ->
        //                val foo =
        //                    acc.flatMap {
        //                        instruction.reverse(it)
        //                    }
        //                        .toSet()
        //
        //                foo
        //            }
        //            .count()

        return foo(instructions.reversed(), 2026L)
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

    private fun foo(instructions: List<Instruction>, start: Long): Long {
        val map = mutableMapOf<Pair<Long, Int>, Long>()

        fun inner(acc: Long, index: Int = 0): Long {
            val instruction = instructions.getOrNull(index) ?: return 1

            return map.getOrPut(acc to index) {
                val next = instruction.reverse(acc)

                next.sumOf {
                    inner(it, index + 1)
                }
            }
        }

        return inner(start)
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

        override fun toString(): String {
            return " if acc $symbol $value"
        }
    }

    private abstract class Instruction(val condition: Condition?) {
        abstract fun run(acc: Long): Long

        abstract fun reverse(acc: Long): Set<Long>
    }

    private class AddToAccInstruction(val value: Long, condition: Condition?) :
        Instruction(condition) {
        override fun run(acc: Long): Long {
            return if (condition?.evaluate(acc) != false) acc + value else acc
        }

        override fun reverse(acc: Long): Set<Long> {
            val result = mutableSetOf<Long>()

            val before = acc - value
            if (condition?.evaluate(before) != false) result += before

            val same = acc
            if (condition?.evaluate(same) == false) result += same

            return result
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

        override fun reverse(acc: Long): Set<Long> {
            val result = mutableSetOf<Long>()

            val before = value - acc
            if (condition?.evaluate(before) != false) result += before

            val same = acc
            if (condition?.evaluate(same) == false) result += same

            return result
        }

        override fun toString(): String {
            return "acc = $value - acc${condition?.toString() ?: ""}"
        }
    }
}
