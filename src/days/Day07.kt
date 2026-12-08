package days

import adventofcode.AdventDay
import io.ksmt.KContext
import io.ksmt.expr.KExpr
import io.ksmt.expr.KRealNumExpr
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KRealSort
import io.ksmt.utils.ArithUtils.bigIntegerValue
import java.math.BigInteger

object Day07 : AdventDay() {
    override val expectedTestSolutionPart1 = Position(10185, 13797)

    private val AT_INSTRUCTION_REGEX = Regex("""^([A-Z]+) is at (\d+),(\d+)$""")
    private val FROM_INSTRUCTION_REGEX =
        Regex("""^([A-Z]+) is ([+\-]\d+),([+\-]\d+) from ([A-Z]+)$""")
    private val BETWEEN_INSTRUCTION_REGEX = Regex("""^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$""")

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Position {
        val instructionsByName = input.toInstructions().toMap()

        return findPositionDFS(instructionsByName, "SHOVEL")
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Position {
        val instructionsByName = input.toInstructions()

        return findPositionKSMTZ3(instructionsByName, "X")
    }

    private fun List<String>.toInstructions() =
        this.map { it.toInstruction() }.groupBy({ it.first }, { it.second })

    private fun String.toInstruction(): Pair<String, Instruction> {
        AT_INSTRUCTION_REGEX.matchEntire(this)?.destructured?.let { [name, x, y] ->
            return name to AtInstruction(Position(x.toInt(), y.toInt()))
        }
        FROM_INSTRUCTION_REGEX.matchEntire(this)?.destructured?.let { [name, dx, dy, from] ->
            return name to FromInstruction(from, Position(dx.toInt(), dy.toInt()))
        }
        BETWEEN_INSTRUCTION_REGEX.matchEntire(this)?.destructured?.let { [name, from, to] ->
            return name to BetweenInstruction(from, to)
        }
        error("Could not parse instruction $this.")
    }

    private fun findPositionDFS(
        instructionsByName: Map<String, List<Instruction>>,
        target: String,
    ): Position {
        val known = mutableMapOf<String, Position?>()

        fun findRecursive(name: String, seen: Set<String> = emptySet()): Position? {
            if (name in seen) return null

            return known.getOrPut(name) {
                instructionsByName[name].orEmpty().firstNotNullOfOrNull { instruction ->
                    when (instruction) {
                        is AtInstruction -> instruction.position
                        is FromInstruction ->
                            findRecursive(instruction.from, seen + name)?.plus(instruction.offset)
                        is BetweenInstruction ->
                            findRecursive(instruction.from, seen + name)?.let { from ->
                                findRecursive(instruction.to, seen + name)?.let { to ->
                                    (from + to) / 2
                                }
                            }
                    }
                }
            }
        }

        return findRecursive(target) ?: error("Position of $target can not be found by DFS.")
    }

    private fun findPositionKSMTZ3(
        instructionsByName: Map<String, List<Instruction>>,
        target: String,
    ): Position {
        KContext().use { ctx ->
            with(ctx) {
                KZ3Solver(this).use { solver ->
                    val positions = mutableMapOf<String, KPositionSort>()
                    fun position(name: String) =
                        positions.getOrPut(name) {
                            KPositionSort(
                                mkConst("${name}_X", realSort),
                                mkConst("${name}_Y", realSort),
                            )
                        }
                    fun constant(position: Position) =
                        KPositionSort(mkRealNum(position.x), mkRealNum(position.y))

                    instructionsByName.forEach { [name, instructions] ->
                        instructions.forEach { instruction ->
                            val constraint =
                                when (instruction) {
                                    is AtInstruction ->
                                        position(name) eq constant(instruction.position)
                                    is FromInstruction ->
                                        position(name) eq
                                            position(instruction.from) +
                                                constant(instruction.offset)
                                    is BetweenInstruction ->
                                        position(name) * 2 eq
                                            position(instruction.from) + position(instruction.to)
                                }

                            solver.assert(constraint)
                        }
                    }

                    check(solver.check() == KSolverStatus.SAT) { "No solution found" }

                    val model = solver.model()
                    val found =
                        KPositionSort(
                            model.eval(position(target).x, isComplete = true),
                            model.eval(position(target).y, isComplete = true),
                        )

                    // Should not be needed, cause there will only be one solution
                    //                    solver.assert(!(position(target) eq found))
                    //                    check(solver.check() == KSolverStatus.UNSAT) { "Position
                    // of $target is not unique" }

                    return found.toPosition()
                }
            }
        }
    }

    data class Position(val x: Int, val y: Int) {
        operator fun plus(other: Position) = Position(x + other.x, y + other.y)

        operator fun div(int: Int) = Position(x / int, y / int)

        override fun toString(): String {
            return "($x, $y)"
        }
    }

    private sealed interface Instruction

    private data class AtInstruction(val position: Position) : Instruction

    private data class FromInstruction(val from: String, val offset: Position) : Instruction

    private data class BetweenInstruction(val from: String, val to: String) : Instruction

    private fun KExpr<KRealSort>.toInt(): Int {
        val number = this as KRealNumExpr
        val numerator = number.numerator.bigIntegerValue
        val denominator = number.denominator.bigIntegerValue

        check(numerator % denominator == BigInteger.ZERO) { "$this is not a whole number" }
        return (numerator / denominator).intValueExact()
    }

    private class KPositionSort(val x: KExpr<KRealSort>, val y: KExpr<KRealSort>) {
        private val ctx
            get() = x.ctx

        operator fun plus(other: KPositionSort) =
            with(ctx) { KPositionSort(x + other.x, y + other.y) }

        operator fun plus(offset: Position) =
            with(ctx) { KPositionSort(x + mkRealNum(offset.x), y + mkRealNum(offset.y)) }

        operator fun times(factor: Int) =
            with(ctx) { KPositionSort(x * mkRealNum(factor), y * mkRealNum(factor)) }

        infix fun eq(other: KPositionSort) = with(ctx) { (x eq other.x) and (y eq other.y) }

        fun toPosition() = Position(x.toInt(), y.toInt())
    }
}
