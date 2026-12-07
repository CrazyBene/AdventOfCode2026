package days

import adventofcode.AdventDay
import com.microsoft.z3.Context
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status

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

        return findPositionZ3(instructionsByName, "X")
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

    private fun findPositionZ3(
        instructionsByName: Map<String, List<Instruction>>,
        target: String,
    ): Position {
        Context().use { ctx ->
            val solver = ctx.mkSolver()

            val xVariables = mutableMapOf<String, RealExpr>()
            val yVariables = mutableMapOf<String, RealExpr>()
            fun x(name: String) = xVariables.getOrPut(name) { ctx.mkRealConst("${name}_X") }
            fun y(name: String) = yVariables.getOrPut(name) { ctx.mkRealConst("${name}_Y") }

            instructionsByName.forEach { [name, instructions] ->
                instructions.forEach { instruction ->
                    when (instruction) {
                        is AtInstruction -> {
                            solver.add(ctx.mkEq(x(name), ctx.mkReal(instruction.position.x)))
                            solver.add(ctx.mkEq(y(name), ctx.mkReal(instruction.position.y)))
                        }
                        is FromInstruction -> {
                            solver.add(
                                ctx.mkEq(
                                    x(name),
                                    ctx.mkAdd(
                                        x(instruction.from),
                                        ctx.mkReal(instruction.offset.x),
                                    ),
                                ),
                            )
                            solver.add(
                                ctx.mkEq(
                                    y(name),
                                    ctx.mkAdd(
                                        y(instruction.from),
                                        ctx.mkReal(instruction.offset.y),
                                    ),
                                ),
                            )
                        }
                        is BetweenInstruction -> {
                            solver.add(
                                ctx.mkEq(
                                    ctx.mkMul(ctx.mkReal(2), x(name)),
                                    ctx.mkAdd(x(instruction.from), x(instruction.to)),
                                ),
                            )
                            solver.add(
                                ctx.mkEq(
                                    ctx.mkMul(ctx.mkReal(2), y(name)),
                                    ctx.mkAdd(y(instruction.from), y(instruction.to)),
                                ),
                            )
                        }
                    }
                }
            }

            check(solver.check() == Status.SATISFIABLE) { "No solution found" }

            val model = solver.model
            val foundX = model.evaluate(x(target), true)
            val foundY = model.evaluate(y(target), true)

            return Position(foundX.toString().toInt(), foundY.toString().toInt())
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
}
