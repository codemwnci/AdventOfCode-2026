import java.io.File
import kotlin.math.roundToInt
import kotlin.math.sqrt

fun main() {
    Day06().puzzle1()
    Day06().puzzle2()
}

data class XY(val x: Int, val y: Int)

class Day06 {
    private val file = File("inputs/day06.txt")
    private val connections = file.readLines().map { line ->
        val (fr, toList) = line.split("-")
        fr.toInt() to toList.split(",").map { it.toInt() }
    }
    private val graph: Map<Int, MutableSet<Int>> = buildMap<Int, MutableSet<Int>> {
        for ((from, tos) in connections) {
            for (to in tos) {
                getOrPut(from) { mutableSetOf() }.add(to)
                getOrPut(to) { mutableSetOf() }.add(from)
            }
        }
    }

    fun puzzle1() {
        // iterate through the graph, and delete the outer layer one at a time (i.e. any node with fewer than 4 connections),
        // until there is only one item left
        val g = graph.toMutableMap()
        while (g.size > 1) {
            g.filter { (_, tos) -> tos.size < 4 }.forEach { (from, tos) ->
                tos.forEach { t -> g[t]?.remove(from) }
                g.remove(from)
            }
        }
        g.keys.printAnswer()
    }

    // Puzzle 1 was okay
    // Puzzle 2 was much harder for me, but got there with a bit of help from reading the Reddit posts
    fun puzzle2() {
        val anchors = mapOf(1 to XY(47,30), 2 to XY(29,59), 3 to XY(56, 35))

        val local = localCoords(graph)
        val (firstId, firstTarget) = anchors.entries.first()

        // We now have an arbitrary grid, but we can't be certain it is in the correct orientation
        // The grid could be in 8 different versions: 4 rotations, and then each of those rotations mirrored
        // So, we can take the orientations and check if all 3 of our anchor points are in the correct position
        // and if so, we know we have the correct orientation...so we know ID=2026 will be in the right place
        for (orient in orientations) {
            val o1 = orient(local.getValue(firstId))
            val dx = firstTarget.x - o1.x
            val dy = firstTarget.y - o1.y

            fun place(id: Int): XY {
                val p = orient(local.getValue(id))
                return XY(p.x + dx, p.y + dy)
            }

            if (anchors.all { (id, pos) -> place(id) == pos }) {
                place(2026).printAnswer()
            }
        }
    }

    private fun distance(g: Map<Int, Set<Int>>, start: Int): Map<Int, Int> {
        // Find all distances from 'start' using BFS
        val dist = mutableMapOf(start to 0)
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (next in g.getValue(cur)) {
                if (next !in dist) {
                    dist[next] = dist.getValue(cur) + 1
                    queue.add(next)
                }
            }
        }
        return dist
    }

    private fun localCoords(g: Map<Int, Set<Int>>): Map<Int, XY> {
        // Find the corners, and then choose two arbitary corners adjacent to each other (i.e. distance = width of square)
        // Then using the distances from those two corners (using a BFS) we can place coordinates for all
        val n = sqrt(g.size.toDouble()).roundToInt()
        val corners = g.filterValues { it.size == 2 }.keys

        val a = corners.first()
        val distA = distance(g, a)
        val b = corners.first { distA.getValue(it) == n - 1 } // adjacent corner
        val distB = distance(g, b)

        return g.keys.associateWith { id ->
            val x = (distA.getValue(id) - distB.getValue(id) + n - 1) / 2
            val y = distA.getValue(id) - x
            XY(x, y)
        }
    }

    private val orientations: List<(XY) -> XY> = buildList {
        for (mirror in listOf(false, true))
            for (sx in listOf(1, -1))
                for (sy in listOf(1, -1))
                    add { (x, y) ->
                        val (u, v) = if (mirror) y to x else x to y
                        XY(sx * u, sy * v)
                    }
    }
}