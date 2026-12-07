import java.io.File
import com.microsoft.z3.*

fun main() {
    Day07().puzzle1()
    Day07().puzzle2()
}

class Day07 {
    data class XY(val x: Int, val y: Int) {
        companion object {
            fun fromString(s: String) = s.split(',').map(String::toInt).let { XY(it[0], it[1]) }
        }
    }

    private val file = File("inputs/day07.txt")
    private val instructions = file.readLines().map { it.split(" is ").toPair() }.associate { it }
    private val seen = hashMapOf<String, XY>()

    fun puzzle1() {
        fun getValue(location: String): XY =
            seen.getOrPut(location) {
                val instr = instructions[location.trim()]!!
                when {
                    instr.startsWith("at") -> XY.fromString(instr.substringAfter("at "))
                    instr.startsWith("between") -> {
                        val (a, b) = instr.substringAfter("between ").split(" and ").map { getValue(it) }
                        XY((a.x+b.x)/2 , (a.y+b.y)/2)
                    }
                    else -> {
                        val (dist, from) = instr.split(" from ")
                        val d = XY.fromString(dist)
                        val f = getValue(from)
                        XY(f.x+d.x,f.y+d.y)
                    }
                }
            }

        getValue("SHOVEL").printAnswer()
    }

    // Reddit to the rescue again.
    // I could see that X was in one of the instructions, so would need some equations to back-calculate...and DFS would not work.
    // I had no idea about Gaussian Eliminations, and z3 looked like the go-to approach from Reddit
    // I'd not used z3 since 2023 AoC, but it definitely made it easier
    // Looking at other solution, Gaussian is definitely possible, but a lot more verbose and time intensive
    fun puzzle2() {
        Context().use { ctx ->
            val solver = ctx.mkSolver()

            val xs = HashMap<String, RealExpr>()
            val ys = HashMap<String, RealExpr>()
            fun vx(n: String) = xs.getOrPut(n) { ctx.mkRealConst("x$n") }
            fun vy(n: String) = ys.getOrPut(n) { ctx.mkRealConst("y$n") }

            file.readLines().forEach { line ->
                val (name, instr) = line.split(" is ").map { it.trim() }
                when {
                    instr.startsWith("at ") -> {
                        val p = XY.fromString(instr.substringAfter("at "))
                        solver.add(ctx.mkEq(vx(name), ctx.mkReal(p.x)))
                        solver.add(ctx.mkEq(vy(name), ctx.mkReal(p.y)))
                    }
                    instr.startsWith("between ") -> {
                        val (a, b) = instr.substringAfter("between ").split(" and ").map { it.trim() }
                        solver.add(ctx.mkEq(ctx.mkMul(ctx.mkReal(2), vx(name)), ctx.mkAdd(vx(a), vx(b))))
                        solver.add(ctx.mkEq(ctx.mkMul(ctx.mkReal(2), vy(name)), ctx.mkAdd(vy(a), vy(b))))
                    }
                    else -> {
                        val (d, from) = instr.split(" from ")
                        val p = XY.fromString(d)
                        solver.add(ctx.mkEq(vx(name), ctx.mkAdd(vx(from), ctx.mkReal(p.x))))
                        solver.add(ctx.mkEq(vy(name), ctx.mkAdd(vy(from), ctx.mkReal(p.y))))
                    }
                }
            }

            if (solver.check() == Status.SATISFIABLE) {
                "${solver.model.eval(vx("X"), false)},${solver.model.eval(vy("X"), false)}".printAnswer()
            }
        }
    }
}