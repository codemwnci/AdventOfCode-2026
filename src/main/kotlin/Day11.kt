import java.io.File

fun main() {
    Day11().puzzle1()
    Day11().puzzle2()
}

class Day11 {
    data class Instr(val op: Char, val arg: Long, val conditionOp: Char?, val conditionArg: Long?)

    private val file = File("inputs/day11.txt")
    private val instructions = file.readLines().map { it.drop(6).split(" ").let {
        val op = it[1][0]
        val arg = if (it[1][0] == '-') it[0].toLong() else it[2].toLong()
        val conditionOp = if (it.size > 5) it[5][0] else null
        val conditionArg = if (it.size > 5) it[6].toLong() else null
        Instr(op, arg, conditionOp, conditionArg)
    } }

    fun puzzle1() {
        instructions.fold(2026L) { acc, instr ->
            val doNotExecute = instr.conditionOp?.let { !when(it) {
                '<' -> acc < instr.conditionArg!!
                '>' -> acc > instr.conditionArg!!
                else -> true
            }} ?: false

            if (doNotExecute) acc
            else when (instr.op) {
                    '+' -> acc + instr.arg
                    else -> instr.arg - acc
                }

        }.printAnswer()
    }

    fun puzzle2() {
        var candidateRanges = listOf(2026L..2026L)
        for (instruction in instructions.asReversed()) {
            candidateRanges = candidateRanges.flatMap { instruction.reverseExecute(it) }.mergeRange()
        }
        candidateRanges.sumOf { it.last - it.first + 1 }.printAnswer()
    }

    fun Instr.reverseExecute(output: LongRange): List<LongRange> {
        // Shift it by arg in the opposite direction of the operation
        val inverse = when (op) {
            '+' -> (output.first - arg)..(output.last - arg)
            '-' -> (arg - output.last)..(arg - output.first)
            else -> output
        }

        if (conditionOp == null || conditionArg == null) return listOf(inverse)

        val activeRange: LongRange?
        val inactiveRange: LongRange
        if (conditionOp == '<') {
            activeRange = Long.MIN_VALUE..<conditionArg
            inactiveRange = conditionArg..Long.MAX_VALUE
        } else {
            activeRange = (conditionArg + 1)..Long.MAX_VALUE
            inactiveRange = Long.MIN_VALUE..conditionArg
        }
        val skipped = output.intersectRange(inactiveRange)
        val executed = activeRange.let { inverse.intersectRange(it) }

        return listOfNotNull(skipped.takeUnless { it.isEmpty() }, executed.takeUnless { it.isEmpty() })
    }
    fun LongRange.intersectRange(other: LongRange): LongRange {
        if (isEmpty() || other.isEmpty()) return 1L..0L
        val lower = maxOf(first, other.first)
        val upper = minOf(last, other.last)
        return if (lower <= upper) lower..upper else 1L..0L
    }
    fun Iterable<LongRange>.mergeRange(): List<LongRange> {
        val sorted = filterNot { it.isEmpty() }.sortedBy { it.first }
        val merged = mutableListOf<LongRange>()

        for (range in sorted) {
            val previous = merged.lastOrNull()
            if (previous == null || previous.last != Long.MAX_VALUE && range.first > previous.last + 1) {
                merged.add(range)
            } else {
                merged[merged.lastIndex] = previous.first..maxOf(previous.last, range.last)
            }
        }
        return merged
    }
}