package id.harissabil.kompyouter.core.lang

sealed interface Token {
    val slot: Int?
    val chip: Boolean
    val width: Int

    data class Text(
        val text: String,
        override val slot: Int? = null,
        override val chip: Boolean = false,
    ) : Token {
        override val width: Int
            get() = text.length
    }

    data class Picture(
        val icon: Icon,
        override val slot: Int? = null,
        override val chip: Boolean = false,
    ) : Token {
        override val width: Int
            get() = 1
    }
}

data class CodeLine(
    val indent: Int,
    val tokens: List<Token>,
) {
    val length: Int
        get() = tokens.sumOf { it.width }
}

private class Printer {
    val lines = mutableListOf<CodeLine>()
    private var slots = 0
    private var current = mutableListOf<Token>()
    private var depth = 0

    fun text(text: String) {
        current += Token.Text(text)
    }

    fun slot(slot: Slot) {
        val index = slots++
        current +=
            when (val piece = slot.piece) {
                is Piece.Num -> Token.Text(piece.value.toString(), index, slot.chip)
                is Piece.Picture -> Token.Picture(piece.icon, index, slot.chip)
                is Piece.Name -> Token.Text(piece.name, index, slot.chip)
                is Piece.Op -> Token.Text(piece.compare.symbol, index, slot.chip)
                is Piece.Range -> Token.Text(piece.kind.symbol, index, slot.chip)
                is Piece.Step -> Token.Text(piece.kind.symbol, index, slot.chip)
                is Piece.Reset -> error("a reset prints through its statement")
            }
    }

    fun endLine() {
        lines += CodeLine(depth, current.toList())
        current = mutableListOf()
    }

    fun expr(expr: Expr) {
        when (expr) {
            is Expr.Value -> {
                slot(expr.slot)
            }

            is Expr.Text -> {
                text("\"")
                text(expr.text)
                text("\"")
            }

            is Expr.Compared -> {
                expr(expr.left)
                text(" ")
                slot(expr.op)
                text(" ")
                expr(expr.right)
            }

            is Expr.NewList -> {
                text("mutableListOf")
                text("(")
                current += Token.Picture(expr.icon)
                text(")")
            }

            is Expr.CopyOf -> {
                text("${expr.name}.toMutableList")
                text("(")
                text(")")
            }
        }
    }

    fun block(
        body: List<Stmt>,
        layout: Layout,
    ) {
        when (layout) {
            Layout.Inline -> {
                text(" ")
                text("{")
                text(" ")
                inline(body)
                text(" ")
                text("}")
            }

            Layout.Block -> {
                text(" ")
                text("{")
                endLine()
                depth += 1
                body.forEach { statement(it) }
                depth -= 1
                text("}")
            }
        }
    }

    fun inline(body: List<Stmt>) {
        body.forEachIndexed { index, part ->
            if (index > 0) text("; ")
            open(part)
        }
    }

    fun statement(statement: Stmt) {
        open(statement)
        endLine()
    }

    fun open(statement: Stmt) {
        when (statement) {
            is Stmt.Declare -> {
                text("${statement.keyword.text} ${statement.name} ")
                text("=")
                text(" ")
                expr(statement.value)
            }

            is Stmt.AddTo -> {
                text("${statement.list}.add")
                text("(")
                current += Token.Picture(statement.icon)
                text(")")
            }

            is Stmt.Print -> {
                text(if (statement.newLine) "println" else "print")
                text("(")
                expr(statement.value)
                text(")")
            }

            is Stmt.Repeat -> {
                text("repeat")
                text("(")
                expr(statement.times)
                text(")")
                block(statement.body, statement.layout)
            }

            is Stmt.For -> {
                text("for ")
                text("(")
                text("${statement.name} in ")
                expr(statement.from)
                if (statement.range.piece == Piece.Range(RangeKind.Until)) text(" ")
                slot(statement.range)
                if (statement.range.piece == Piece.Range(RangeKind.Until)) text(" ")
                expr(statement.to)
                statement.step?.let { text(" step $it") }
                text(")")
                block(statement.body, statement.layout)
            }

            is Stmt.While -> {
                text("while ")
                text("(")
                expr(statement.condition)
                text(")")
                block(statement.body, Layout.Block)
            }

            is Stmt.If -> {
                text("if ")
                text("(")
                expr(statement.condition)
                text(")")
                when (statement.layout) {
                    Layout.Inline -> {
                        text(" ")
                        inline(statement.body)
                    }

                    Layout.Block -> {
                        block(statement.body, Layout.Block)
                    }
                }
            }

            is Stmt.Bump -> {
                current +=
                    Token.Text(
                        statement.name + (statement.step.piece as Piece.Step).kind.symbol,
                        slots++,
                        statement.step.chip,
                    )
            }

            is Stmt.ResetTo -> {
                current += Token.Text("${statement.name} = ${statement.value}", slots++, statement.slot.chip)
            }

            is Stmt.Joined -> {
                inline(statement.parts)
            }
        }
    }
}

fun Program.print(): List<CodeLine> {
    val printer = Printer()
    statements.forEach { printer.statement(it) }
    return printer.lines.toList()
}
