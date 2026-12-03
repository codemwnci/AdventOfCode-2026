import java.io.File

fun main() {
    Day03().puzzle1()
    Day03().puzzle2()
}

class Day03 {
    private val file = File("inputs/day03.txt")
    private val grid = file.readLines().map { line -> line.toList() }
    val lastIndex = grid.lastIndex

    fun puzzle1() {
        (0 ..< lastIndex).sumOf { y ->
            (0 ..< lastIndex).sumOf { x ->
                (1 .. lastIndex).count { s ->
                    y+s <= lastIndex && x+s <= lastIndex &&
                            grid[y][x] == '#' && grid[y][x+s] == '#' && grid[y+s][x] == '#' && grid[y+s][x+s] == '#'
                }

            }
        }.printAnswer()
    }

    fun puzzle2() {
        fun tree(x: Int, y: Int) = x in 0 .. lastIndex && y in 0 .. lastIndex && grid[y][x] == '#'

        (0 ..< lastIndex).sumOf { y ->
            (0 ..< lastIndex).sumOf { x ->
                (1 .. lastIndex).sumOf { dx ->
                    (0 .. lastIndex).count { dy ->
                        tree(x, y) && tree(x + dx, y + dy) && tree(x - dy, y + dx) && tree(x + dx - dy, y + dy + dx)
                    }
                }
            }
        }.printAnswer()
    }
}