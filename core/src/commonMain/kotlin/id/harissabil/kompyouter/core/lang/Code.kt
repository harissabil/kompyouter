package id.harissabil.kompyouter.core.lang

enum class Icon { Apple, Banana, Cherry, Star }

sealed interface Item {
    data class Picture(
        val icon: Icon,
    ) : Item

    data class Number(
        val value: Int,
    ) : Item
}

enum class Compare(
    val symbol: String,
) {
    Less("<"),
    LessOrEqual("<="),
    Greater(">"),
    GreaterOrEqual(">="),
}

enum class RangeKind(
    val symbol: String,
) {
    Through(".."),
    Until("until"),
}

enum class StepKind(
    val symbol: String,
) {
    Up("++"),
    Down("--"),
}

sealed interface Piece {
    data class Num(
        val value: Int,
    ) : Piece

    data class Picture(
        val icon: Icon,
    ) : Piece

    data class Name(
        val name: String,
    ) : Piece

    data class Op(
        val compare: Compare,
    ) : Piece

    data class Range(
        val kind: RangeKind,
    ) : Piece

    data class Step(
        val kind: StepKind,
    ) : Piece

    data class Reset(
        val kept: Boolean,
    ) : Piece
}

data class Slot(
    val piece: Piece,
    val chip: Boolean = false,
)

sealed interface Expr {
    data class Value(
        val slot: Slot,
    ) : Expr

    data class Text(
        val text: String,
    ) : Expr

    data class Compared(
        val left: Expr,
        val op: Slot,
        val right: Expr,
    ) : Expr

    data class NewList(
        val icon: Icon,
    ) : Expr

    data class CopyOf(
        val name: String,
    ) : Expr
}

enum class Keyword(
    val text: String,
) {
    Val("val"),
    Var("var"),
}

enum class Layout { Inline, Block }

sealed interface Stmt {
    data class Declare(
        val keyword: Keyword,
        val name: String,
        val value: Expr,
    ) : Stmt

    data class AddTo(
        val list: String,
        val icon: Icon,
    ) : Stmt

    data class Print(
        val value: Expr,
        val newLine: Boolean = false,
    ) : Stmt

    data class Repeat(
        val times: Expr,
        val body: List<Stmt>,
        val layout: Layout,
    ) : Stmt

    data class For(
        val name: String,
        val from: Expr,
        val range: Slot,
        val to: Expr,
        val step: Int?,
        val body: List<Stmt>,
        val layout: Layout,
    ) : Stmt

    data class While(
        val condition: Expr,
        val body: List<Stmt>,
    ) : Stmt

    data class If(
        val condition: Expr,
        val body: List<Stmt>,
        val layout: Layout,
    ) : Stmt

    data class Bump(
        val name: String,
        val step: Slot,
    ) : Stmt

    data class ResetTo(
        val name: String,
        val value: Int,
        val slot: Slot,
    ) : Stmt

    data class Joined(
        val parts: List<Stmt>,
    ) : Stmt
}

data class Program(
    val statements: List<Stmt>,
)

fun num(
    value: Int,
    chip: Boolean = false,
): Expr = Expr.Value(Slot(Piece.Num(value), chip))

fun pic(
    icon: Icon,
    chip: Boolean = false,
): Expr = Expr.Value(Slot(Piece.Picture(icon), chip))

fun name(
    name: String,
    chip: Boolean = false,
): Expr = Expr.Value(Slot(Piece.Name(name), chip))

fun compared(
    left: Expr,
    compare: Compare,
    right: Expr,
    chip: Boolean = false,
): Expr = Expr.Compared(left, Slot(Piece.Op(compare), chip), right)
