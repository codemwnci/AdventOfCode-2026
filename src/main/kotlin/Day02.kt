import java.io.File

fun main() {
    Day02().puzzle1()
    Day02().puzzle2()
}

class Day02 {
    private val file = File("inputs/day02.txt")
    private val input = file.readText().trim()

    val pattern = "roygbv"
    fun distanceTo(c: Char, pos:Int, travelled: Int = 0) : Int =
        ((pos+1) % pattern.length).let { p ->
            if (pattern[p] == c) travelled + 1
            else distanceTo(c, pos + 1, travelled + 1)
        }

    fun puzzle1() {
        input.fold(0) { acc, ch -> acc + distanceTo(ch, acc) }.printAnswer()
    }

    fun puzzle2() {
        val reorderedInput = input.groupingBy { it }.eachCount().entries
            .sortedByDescending { distanceTo(it.key, 0) }
            .joinToString("") { it.key.toString().repeat(it.value) }

        reorderedInput.fold(0) { acc, ch -> acc + distanceTo(ch, acc) }.printAnswer()
    }
}