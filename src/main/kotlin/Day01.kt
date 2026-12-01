import java.io.File

fun main() {
    Day01().puzzle1()
    Day01().puzzle2()
}

class Day01 {
    private val file = File("inputs/day01.txt")
    private val nums = file.readLines().map { it.toInt() }

    fun puzzle1() {
        nums.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(3).fold(1) {
            acc, i -> acc * i.key
        }.printAnswer()
    }

    fun puzzle2() {
        nums.groupingBy { it }.eachCount().entries.sortedBy { it.value }.take(3).fold(1) {
            acc, i -> acc * i.key
        }.printAnswer()
    }
}