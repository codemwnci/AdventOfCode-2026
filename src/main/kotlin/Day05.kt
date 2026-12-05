import java.io.File

fun main() {
    Day05().puzzle1()
    Day05().puzzle2()
}

class Day05 {
    private val file = File("inputs/day05.txt")
    private val buttons = file.readText().trim().drop(1).dropLast(1).split("] [")
    // \[([^\]]+)\]

    fun puzzle1() {
        val presses = mutableSetOf<List<String>>()
        fun buildButtonCombinations(tail: List<String> = emptyList()) {
            presses.add(tail)
            if (tail.size < 3) buttons.forEach { buildButtonCombinations(tail + it) }
        }
        buildButtonCombinations()

        presses.map { combo ->
            combo.fold(0) { acc, button ->
                when {
                    button.startsWith("*") -> acc * button.drop(1).toInt()
                    button.startsWith("/") -> acc / button.drop(1).toInt()
                    button.contains("->")  -> acc.toString().replace(button.take(1), button.takeLast(1)).toInt()
                    button == "oct"        -> acc.toString(8).toInt()
                    button == "bksp"       -> acc / 10
                    else                   -> (if (acc == 0) button else acc.toString() + button).toInt()
                }
            }
        }.distinct().sum().printAnswer()
    }

    // Part 2 needs to be a BFS, rather than just all combinations of 0-3 (then excluding duplicate answers)
    fun puzzle2() {
        fun press(acc: Int, button: String): Int {
            val r: Int = when {
                button.startsWith("*") -> acc * button.drop(1).toInt()
                button.startsWith("/") -> acc / button.drop(1).toInt()
                button.contains("->")  -> acc.toString().replace(button.take(1), button.takeLast(1)).toInt()
                button == "oct"        -> acc.toString(8).toInt()
                button == "bksp"       -> acc / 10
                else                   -> (if (acc == 0) button else acc.toString() + button).toInt()
            }
            return if (r > 9999) acc else r
        }

        val seen = mutableSetOf(0)
        val queue = ArrayDeque(listOf(0))
        while (queue.isNotEmpty()) {
            val v = queue.removeFirst()
            for (b in buttons) {
                val n = press(v, b)
                if (seen.add(n)) queue.addLast(n)
            }
        }
        seen.sum().printAnswer()
    }
}