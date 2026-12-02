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
        // The order will always be 'rvbgyo', so to sort the list, we can just use the same 'distanceTo' method, and sortDescending
        // because a value of 'r' will have a distance of 6, 'v' = 5, 'b' = 4 etc. So we can simply set the 'cursor position' to zero
        // each time, calculate the distance, and use the number as the sorting value.
        // Once we have the sorted list, we can just use the same Fold that we used in Part 1
        input.toList().sortedByDescending { distanceTo(it, 0) }
            .fold(0) { acc, ch -> acc + distanceTo(ch, acc) }.printAnswer()
    }
}