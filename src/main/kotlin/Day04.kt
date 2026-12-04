import java.io.File

fun main() {
    Day04().puzzle1()
    Day04().puzzle2()
}

class Day04 {
    private val file = File("inputs/day04.txt")
    private val input = file.readLines()
    private val colours = listOf('r', 'o', 'y', 'g', 'b', 'v')

    fun puzzle1() {
        input.sumOf { line ->
            val toProcess = ArrayDeque<String>().also { it.push(line) }
            val options = emptyList<String>().toMutableList()

            while (toProcess.isNotEmpty()) {
                val code = toProcess.removeLast()
                if (!code.contains("?")) { options.add(code) }
                else {
                    colours.forEach { toProcess.push(code.replaceFirst('?', it)) }
                }
            }

            // we now have all permutations of the possible barcodes replacing each ?, now just find the smallest value
            options.minOf { code ->
                (1 .. code.length).filter {
                    code.substring(0, it).repeat(code.length).substring(0, code.length) == code
                }.min()
            }
        }.printAnswer()
    }

    // Brute force (how solved in puzzle 1), won't work for puzzle 2
    // Instead, we look at all possible repeated strings (length 1 to full length of code) -- i.e. the columns
    // We then check if there is a non ? character at each repeated position, and ensure that the character is the same
    // if not - the repeated pattern does not work, and we continue on to the next repeated pattern
    // Note: This is version 3 after getting it to work in a less elegant way initially, and then rewriting it to be more elegant
    fun puzzle2() {
        fun String.columns(p: Int) = (0 until p).map { offset -> (offset until this.length step p).map { this[it] } }

        val code = input.joinToString("")
        for (p in 1..code.length) {
            if (code.columns(p).all { it.filter { it != '?' }.distinct().size <= 1 }) {
                p.printAnswer()
                break
            }
        }
    }
}