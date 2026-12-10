import java.io.File

fun main() {
    Day10().puzzle1()
    Day10().puzzle2()
}

class Day10 {
    private data class XY(val x: Int, val y: Int)
    private val file = File("inputs/day10.txt")
    private val grids = file.readLines().splitOnBlank().map { it.map { it.toCharArray() }.toTypedArray() }

    fun puzzle1() {
        grids.fold(1L) { acc, g -> acc * solveGrid(g) }.printAnswer()
    }

    private fun find(g: Array<CharArray>, target: Char) =
        g.flatMapIndexed { y, line -> line.mapIndexed { x, c -> if (c == target) XY(x, y) else null }.filterNotNull() }

    private fun bfs(g: Array<CharArray>, start: XY): Map<XY, Int> {
        val dist = HashMap<XY, Int>()
        dist[start] = 0
        val queue = ArrayDeque<XY>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val d = dist.getValue(cur)
            for ((dx, dy) in listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)) {
                val n = XY(cur.x + dx, cur.y + dy)
                if (n.y !in g.indices || n.x !in g[n.y].indices) continue
                if (g[n.y][n.x] == '#' || n in dist) continue
                dist[n] = d + 1
                queue.add(n)
            }
        }
        return dist
    }

    private fun solveGrid(g: Array<CharArray>): Long {
        val robots = find(g, '@')
        val shelters = find(g, 'S')
        val NO_PATH = 100_000L

        val dist = robots.map { rLoc ->
            val d = bfs(g, rLoc)
            shelters.map { s -> d[s]?.toLong() ?: NO_PATH }
        }

        val memo = HashMap<Pair<Int, Set<Int>>, Long>()

        fun best(robot: Int, takenShelters: Set<Int>): Long {
            if (robot == robots.size) return 0

            val key = robot to takenShelters
            memo[key]?.let { return it }

            var result = NO_PATH
            for (s in shelters.indices) {
                if (s in takenShelters || dist[robot][s] >= NO_PATH) continue
                result = minOf(result, dist[robot][s] + best(robot + 1, takenShelters + s))
            }

            memo[key] = result
            return result
        }

        return best(0, emptySet())
    }

    // Happy with part 1's BFS approach.
    // Not happy with Part 2 yet - so will commit with it removed and work on it some more
    fun puzzle2() {

    }
}