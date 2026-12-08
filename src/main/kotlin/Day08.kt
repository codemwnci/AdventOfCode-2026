import java.io.File
import kotlin.math.ceil
import kotlin.math.sqrt

fun main() {
    Day08().puzzle1()
    Day08().puzzle2()
}

class Day08 {
    private val file = File("inputs/day08.txt")
    private val input = file.readLines().map{ it.substringAfter(": ") }
    val seed = input[0]
    val start = input[1].toInt()
    val len = input[2].toInt()

    fun puzzle1() {
        val password = buildString {
            append(seed)
            var step = 1
            while (length < start + len) {
                append( substring(step-1, step+step-1).reversed()  )
                step++
            }
        }
        password.substring(start-1, start + len-1).printAnswer()
    }

    // I initially calculated part 2 using a binary search to backtrace to the seed without having to calculate the whole string
    // I then saw on Reddit people talking about triangular numbers, and triangular roots...and the solution looked way more
    // elegant - so I reimplemented it and it is far slicker.
    // The theory here is that because the string grows by N at step N, its length can be calculated as N(N+1)/2
    // we also have to then include the Seed (because it grows from the seed), so `len = seedL + N(N+1)/2`
    // Triangular roots are then used to calculate the step
    fun puzzle2() {
        (0..< len).joinToString("") {
            calcChatAt(100_000_000_000_000L + start + it - 1).toString()
        }.printAnswer()
    }
    fun calcChatAt(pos: Long): Char {
        fun triangular(n: Long): Long = (n + 1) * n / 2
        fun triangularRoot(i: Long): Long = ceil((sqrt(8.0 * i + 1) - 1) / 2).toLong()

        return if (pos < seed.length)
            seed[pos.toInt()]
        else {
            val step = triangularRoot(pos - seed.length + 1)
            val newPos = step - 1 + (step - (pos - seed.length - triangular(step - 1)) - 1)
            calcChatAt(newPos)
        }
    }
}