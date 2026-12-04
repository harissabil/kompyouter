package id.harissabil.kompyouter.core.lang

data class Run(
    val output: List<Item>,
    val endless: Boolean,
    val lists: Map<String, List<Icon>>,
)

private sealed interface Value {
    data class Whole(
        val value: Int,
    ) : Value

    data class Pictured(
        val icon: Icon,
    ) : Value

    data class Words(
        val text: String,
    ) : Value

    data class ListRef(
        val box: Int,
    ) : Value

    data class Truth(
        val value: Boolean,
    ) : Value
}

private class Machine {
    val names = mutableMapOf<String, Value>()
    val boxes = mutableListOf<MutableList<Icon>>()
    val output = mutableListOf<Item>()
    var steps = 0
    var endless = false

    fun tick() {
        steps += 1
        if (steps > MAX_STEPS || output.size > MAX_OUTPUT) endless = true
    }

    fun whole(expr: Expr): Int = (eval(expr) as Value.Whole).value

    fun eval(expr: Expr): Value =
        when (expr) {
            is Expr.Value -> {
                when (val piece = expr.slot.piece) {
                    is Piece.Num -> Value.Whole(piece.value)
                    is Piece.Picture -> Value.Pictured(piece.icon)
                    is Piece.Name -> names.getValue(piece.name)
                    is Piece.Op, is Piece.Range, is Piece.Step, is Piece.Reset -> error("$piece is not a value")
                }
            }

            is Expr.Text -> {
                Value.Words(expr.text)
            }

            is Expr.Compared -> {
                val left = whole(expr.left)
                val right = whole(expr.right)
                val compare = (expr.op.piece as Piece.Op).compare
                Value.Truth(
                    when (compare) {
                        Compare.Less -> left < right
                        Compare.LessOrEqual -> left <= right
                        Compare.Greater -> left > right
                        Compare.GreaterOrEqual -> left >= right
                    },
                )
            }

            is Expr.NewList -> {
                boxes += mutableListOf(expr.icon)
                Value.ListRef(boxes.lastIndex)
            }

            is Expr.CopyOf -> {
                val source = names.getValue(expr.name) as Value.ListRef
                boxes += boxes[source.box].toMutableList()
                Value.ListRef(boxes.lastIndex)
            }
        }

    fun item(value: Value): Item =
        when (value) {
            is Value.Whole -> Item.Number(value.value)
            is Value.Pictured -> Item.Picture(value.icon)
            is Value.Words, is Value.ListRef, is Value.Truth -> error("$value cannot be printed as an item")
        }

    fun runAll(statements: List<Stmt>) {
        statements.forEach { if (!endless) run(it) }
    }

    fun run(statement: Stmt) {
        tick()
        when (statement) {
            is Stmt.Declare -> {
                names[statement.name] = eval(statement.value)
            }

            is Stmt.AddTo -> {
                boxes[(names.getValue(statement.list) as Value.ListRef).box] += statement.icon
            }

            is Stmt.Print -> {
                val value = eval(statement.value)
                if (value !is Value.Words) output += item(value)
            }

            is Stmt.Repeat -> {
                repeat(whole(statement.times)) { runAll(statement.body) }
            }

            is Stmt.For -> {
                val from = whole(statement.from)
                val to = whole(statement.to)
                val range =
                    when ((statement.range.piece as Piece.Range).kind) {
                        RangeKind.Through -> from..to
                        RangeKind.Until -> from until to
                    }
                (range step (statement.step ?: 1)).forEach { value ->
                    names[statement.name] = Value.Whole(value)
                    runAll(statement.body)
                }
            }

            is Stmt.While -> {
                while (!endless && (eval(statement.condition) as Value.Truth).value) {
                    tick()
                    runAll(statement.body)
                }
            }

            is Stmt.If -> {
                if ((eval(statement.condition) as Value.Truth).value) runAll(statement.body)
            }

            is Stmt.Bump -> {
                val current = (names.getValue(statement.name) as Value.Whole).value
                val change =
                    when ((statement.step.piece as Piece.Step).kind) {
                        StepKind.Up -> 1
                        StepKind.Down -> -1
                    }
                names[statement.name] = Value.Whole(current + change)
            }

            is Stmt.ResetTo -> {
                if ((statement.slot.piece as Piece.Reset).kept) names[statement.name] = Value.Whole(statement.value)
            }

            is Stmt.Joined -> {
                runAll(statement.parts)
            }
        }
    }

    companion object {
        const val MAX_STEPS = 400
        const val MAX_OUTPUT = 40
    }
}

fun Program.run(): Run {
    val machine = Machine()
    machine.runAll(statements)
    val lists =
        machine.names
            .mapNotNull { (name, value) -> (value as? Value.ListRef)?.let { name to machine.boxes[it.box].toList() } }
            .toMap()
    return Run(machine.output.toList(), machine.endless, lists)
}
