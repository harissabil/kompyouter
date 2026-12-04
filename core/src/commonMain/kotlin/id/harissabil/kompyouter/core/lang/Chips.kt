package id.harissabil.kompyouter.core.lang

private class SlotMapper(
    val change: (Int, Slot) -> Slot,
) {
    private var index = 0

    fun slot(slot: Slot): Slot = change(index++, slot)

    fun expr(expr: Expr): Expr =
        when (expr) {
            is Expr.Value -> Expr.Value(slot(expr.slot))
            is Expr.Compared -> Expr.Compared(expr(expr.left), slot(expr.op), expr(expr.right))
            is Expr.Text, is Expr.NewList, is Expr.CopyOf -> expr
        }

    fun body(statements: List<Stmt>): List<Stmt> = statements.map(::statement)

    fun statement(statement: Stmt): Stmt =
        when (statement) {
            is Stmt.Declare -> {
                statement.copy(value = expr(statement.value))
            }

            is Stmt.AddTo -> {
                statement
            }

            is Stmt.Print -> {
                statement.copy(value = expr(statement.value))
            }

            is Stmt.Repeat -> {
                statement.copy(times = expr(statement.times)).let { it.copy(body = body(it.body)) }
            }

            is Stmt.For -> {
                val from = expr(statement.from)
                val range = slot(statement.range)
                val to = expr(statement.to)
                statement.copy(from = from, range = range, to = to, body = body(statement.body))
            }

            is Stmt.While -> {
                statement.copy(condition = expr(statement.condition)).let { it.copy(body = body(it.body)) }
            }

            is Stmt.If -> {
                statement.copy(condition = expr(statement.condition)).let { it.copy(body = body(it.body)) }
            }

            is Stmt.Bump -> {
                statement.copy(step = slot(statement.step))
            }

            is Stmt.ResetTo -> {
                statement.copy(slot = slot(statement.slot))
            }

            is Stmt.Joined -> {
                statement.copy(parts = body(statement.parts))
            }
        }
}

fun Program.slots(): List<Slot> {
    val found = mutableListOf<Slot>()
    SlotMapper { _, slot -> slot.also { found += it } }.body(statements)
    return found.toList()
}

fun Program.chips(): List<Int> = slots().withIndex().filter { it.value.chip }.map { it.index }

fun Program.replaced(
    index: Int,
    piece: Piece,
): Program = Program(SlotMapper { at, slot -> if (at == index) slot.copy(piece = piece) else slot }.body(statements))

fun Program.names(): Set<String> =
    slots().mapNotNull { (it.piece as? Piece.Name)?.name }.toSet() +
        statements.flatMap(::declared).toSet()

private fun declared(statement: Stmt): List<String> =
    when (statement) {
        is Stmt.Declare -> listOf(statement.name)
        is Stmt.For -> listOf(statement.name) + statement.body.flatMap(::declared)
        is Stmt.Repeat -> statement.body.flatMap(::declared)
        is Stmt.While -> statement.body.flatMap(::declared)
        is Stmt.If -> statement.body.flatMap(::declared)
        is Stmt.Joined -> statement.parts.flatMap(::declared)
        is Stmt.AddTo, is Stmt.Print, is Stmt.Bump, is Stmt.ResetTo -> emptyList()
    }

fun alternatives(
    piece: Piece,
    names: Set<String>,
): List<Piece> =
    when (piece) {
        is Piece.Num -> listOf(piece.value - 1, piece.value + 1).filter { it >= 0 }.map { Piece.Num(it) }
        is Piece.Picture -> Icon.entries.filter { it != piece.icon }.map { Piece.Picture(it) }
        is Piece.Name -> names.filter { it != piece.name }.map { Piece.Name(it) }
        is Piece.Op -> Compare.entries.filter { it != piece.compare }.map { Piece.Op(it) }
        is Piece.Range -> RangeKind.entries.filter { it != piece.kind }.map { Piece.Range(it) }
        is Piece.Step -> StepKind.entries.filter { it != piece.kind }.map { Piece.Step(it) }
        is Piece.Reset -> listOf(Piece.Reset(!piece.kept))
    }

fun Program.fixesFor(want: List<Item>): List<Int> {
    val names = names()
    return chips().filter { chip ->
        alternatives(slots()[chip].piece, names).any { alternative ->
            replaced(chip, alternative).run().let { !it.endless && it.output == want }
        }
    }
}
