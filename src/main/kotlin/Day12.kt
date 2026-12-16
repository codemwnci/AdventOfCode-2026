import java.io.File
import java.util.PriorityQueue

fun main() {
    Day12().puzzle1()
    Day12().puzzle2()
}

const val INF = Long.MAX_VALUE / 4

class Day12 {
    private val file = File("inputs/day12.txt")
    private val rooms = file.readLines().splitOnBlank().windowed(4, 4, true).associate {
        val name = it[0][0][6]
        name to Pair(it[1], it[2])
    }

    // BFS inside one room
    private fun level0(g: List<String>): Array<LongArray> {
        val s = g.size
        val c = s / 2
        val doors = listOf(0 to c, c to 0, c to s - 1, s - 1 to c)
        val d = Array(4) { LongArray(4) { INF } }
        for (a in 0..3) {
            val dist = Array(s) { IntArray(s) { -1 } }
            val q = ArrayDeque<Pair<Int, Int>>()
            dist[doors[a].first][doors[a].second] = 0
            q.add(doors[a])
            while (q.isNotEmpty()) {
                val (r, cc) = q.removeFirst()
                for ((dr, dc) in listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)) {
                    val nr = r + dr
                    val nc = cc + dc
                    if (nr in 0 until s && nc in 0 until s && g[nr][nc] == '.' && dist[nr][nc] < 0) {
                        dist[nr][nc] = dist[r][cc] + 1
                        q.add(nr to nc)
                    }
                }
            }
            for (b in 0..3) {
                val v = dist[doors[b].first][doors[b].second]
                if (v >= 0) d[a][b] = v.toLong()
            }
        }
        return d
    }

    // Build one level up: Dijkstra over the child blocks' central doors
    private fun up(rec: List<String>, below: Map<Char, Array<LongArray>>): Array<LongArray> {
        val s = rec.size
        val n = s * s * 4
        fun id(r: Int, c: Int, side: Int) = (r * s + c) * 4 + side

        val adj = Array(n) { ArrayList<Pair<Int, Long>>() }
        // side -> (dr, dc, opposite side)
        val nb = listOf(Triple(-1, 0, 3), Triple(0, -1, 2), Triple(0, 1, 1), Triple(1, 0, 0))
        for (r in 0 until s) for (c in 0 until s) {
            val d = below[rec[r][c]]!!
            for (a in 0..3) {
                for (b in 0..3) if (a != b && d[a][b] < INF) adj[id(r, c, a)].add(id(r, c, b) to d[a][b])
                val (dr, dc, o) = nb[a]
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until s && nc in 0 until s) adj[id(r, c, a)].add(id(nr, nc, o) to 1L)
            }
        }

        val m = s / 2
        val outer = intArrayOf(id(0, m, 0), id(m, 0, 1), id(m, s - 1, 2), id(s - 1, m, 3))
        val res = Array(4) { LongArray(4) { INF } }
        for (a in 0..3) {
            val dist = LongArray(n) { INF }
            val pq = PriorityQueue<Pair<Long, Int>>(compareBy { it.first })
            dist[outer[a]] = 0
            pq.add(0L to outer[a])
            while (pq.isNotEmpty()) {
                val (du, u) = pq.poll()
                if (du > dist[u]) continue
                for ((v, w) in adj[u]) {
                    if (du + w < dist[v]) {
                        dist[v] = du + w
                        pq.add(dist[v] to v)
                    }
                }
            }
            for (b in 0..3) res[a][b] = dist[outer[b]]
        }
        return res
    }

    private fun solve(expansions: Int): Long {
        var cur: Map<Char, Array<LongArray>> = rooms.mapValues { level0(it.value.second) }
        repeat(expansions + 1) { cur = rooms.mapValues { (_, v) -> up(v.first, cur) } }
        return cur['T']!![1][2]   // left door -> right door of the top block
    }

    fun puzzle1() {
        solve(8).printAnswer()
    }

    fun puzzle2() {  }
}