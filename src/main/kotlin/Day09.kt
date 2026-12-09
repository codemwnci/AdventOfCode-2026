import java.io.File

fun main() {
    Day09().puzzle1()
    Day09().puzzle2()
}

class Day09 {
    private data class XY(val x: Int, val y: Int) {
        operator fun plus(other: XY) = XY(x + other.x, y + other.y)
        fun move(dir: Dir) = when (dir) {
            Dir.Up -> XY(x, y - 1)
            Dir.Right -> XY(x + 1, y)
            Dir.Down -> XY(x, y + 1)
            Dir.Left -> XY(x - 1, y)
        }
    }

    private val file = File("inputs/day09.txt")
    private val mainBoard = file.readLines().flatMapIndexed { y, line -> line.mapIndexed { x, c ->  XY(x, y) to Shape.entries.single { it.c == c } } }.toMap()

    // Not happy with today's solution at all
    // I first implemented it in a very untidy, verbose way - but managed to get it working (with some help for part 2 from Reddit)
    // It was a total mess though, so I re-implemented after reviewing some other solutions online. Still not totally happy,
    // but I ran out of time!
    fun puzzle1() { mainBoard.partialRepair().cost().printAnswer() }
    fun puzzle2() { mainBoard.fullRepair()?.cost()?.printAnswer() }

    private enum class Shape(val c: Char, val cost: Int, val obstructedDirs: Set<Dir>, val connectingDirs: Set<Dir>) {
        Obstruction('#', 0, Dir.entries.toSet(), setOf()),
        DamagedTrace('.', 0, setOf(), setOf()),
        Vertical('|', 2, setOf(Dir.Left, Dir.Right), setOf(Dir.Up, Dir.Down)),
        Horizontal('-', 3, setOf(Dir.Up, Dir.Down), setOf(Dir.Left, Dir.Right)),
        CornerDownRight('F', 5, setOf(Dir.Left, Dir.Up), setOf(Dir.Right, Dir.Down)),
        CornerDownLeft('7', 7, setOf(Dir.Right, Dir.Up), setOf(Dir.Left, Dir.Down)),
        CornerTopRight('L', 11, setOf(Dir.Left, Dir.Down), setOf(Dir.Right, Dir.Up)),
        CornerTopLeft('J', 13, setOf(Dir.Right, Dir.Down), setOf(Dir.Left, Dir.Up));

        companion object {
            val connections = setOf(Vertical,Horizontal, CornerDownRight, CornerDownLeft, CornerTopRight, CornerTopLeft)
        }
    }

    private enum class Dir {
        Up, Right, Down, Left;
        fun opposite(): Dir = when (this) {
            Up -> Down
            Right -> Left
            Down -> Up
            Left -> Right
        }
    }

    private fun Map<XY, Shape>.partialRepair(): Map<XY, Shape> {
        val (board, repairs) = this.repair()
        return if (repairs) board.partialRepair() else board
    }

    private fun Map<XY, Shape>.fullRepair(): Map<XY, Shape>? {
        val partial = partialRepair()
        if (partial.isFullyRepaired() && partial.isOneClosedLoop()) return partial
        if (hasClosedLoops()) return null

        val (xy, candidates) = partial.filter { it.value == Shape.DamagedTrace }
            .keys.associateWith { deducePossibleShapes(it) }
            .minByOrNull { it.value.size }
            ?: return null
        for (candidate in candidates) {
            val repairedMainboard = buildMap {
                putAll(partial)
                put(xy, candidate)
            }.fullRepair() ?: continue

            if (repairedMainboard.isFullyRepaired()) return repairedMainboard
        }
        return null
    }

    private fun Map<XY, Shape>.repair(): Pair<Map<XY, Shape>, Boolean> {
        val repaired = mapValues { (xy, shape) ->
            if (shape == Shape.DamagedTrace) deducePossibleShapes(xy).singleOrNull() ?: shape
            else shape
        }
        val repairs = any { (xy, shape) -> repaired[xy] != shape }
        return repaired to repairs
    }

    private fun Map<XY, Shape>.deducePossibleShapes(xy: XY): Set<Shape> {
        val shape = getValue(xy)
        if (shape != Shape.DamagedTrace) return setOf(shape)
        val obstructedDirs = mutableSetOf<Dir>()
        val connectingDirs = mutableSetOf<Dir>()
        for (dir in Dir.entries) {
            val opposite = dir.opposite()
            val shapeInDirection = getOrDefault(xy.move(dir), Shape.Obstruction)
            if (opposite in shapeInDirection.connectingDirs) connectingDirs += dir
            else if (opposite in shapeInDirection.obstructedDirs) obstructedDirs += dir
        }
        return Shape.connections.filter {
            it.obstructedDirs.intersect(connectingDirs).isEmpty() && it.connectingDirs.intersect(obstructedDirs).isEmpty()
        }.toSet()
    }

    private fun Map<XY, Shape>.cost() = entries.sumOf { (xy, shape) ->
        val positionFactor = 1 + xy.y + (xy.x * 1000L)
        shape.cost * positionFactor
    }

    private fun Map<XY, Shape>.isFullyRepaired() = values.none { it == Shape.DamagedTrace }
    private fun Map<XY, Shape>.isOneClosedLoop(): Boolean {
        val start = XY(0, 0)
        var current = start
        var dir = getValue(start).connectingDirs.first()
        val seen = mutableSetOf<XY>()
        do {
            seen += current
            current = current.move(dir)
            dir = getValue(current).connectingDirs.first { it.opposite() != dir }
        } while (current !in seen)
        return seen == filter { it.value in Shape.connections }.keys
    }

    private fun Map<XY, Shape>.hasClosedLoops(): Boolean {
        val seen = mutableSetOf<XY>()
        val connectingShapePositions = entries.filter { it.value in Shape.connections }.map { it.key }.toMutableSet()
        while (connectingShapePositions.isNotEmpty()) {
            val start = connectingShapePositions.first()
            var current = start
            var dir: Dir? = getValue(start).connectingDirs.first()
            while (current !in seen && dir != null) {
                seen += current
                connectingShapePositions -= current

                current = current.move(dir)
                dir = getValue(current).connectingDirs.find { it.opposite() != dir }
                if (current == start) return true
            }
        }
        return false
    }
}