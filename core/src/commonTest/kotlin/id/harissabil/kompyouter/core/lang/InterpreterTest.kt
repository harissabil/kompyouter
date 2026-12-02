package id.harissabil.kompyouter.core.lang

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InterpreterTest {
    private fun List<CodeLine>.text(): String =
        joinToString("\n") { line ->
            " ".repeat(line.indent * 4) +
                line.tokens.joinToString("") { token ->
                    when (token) {
                        is Token.Text -> token.text
                        is Token.Picture -> "<${token.icon}>"
                    }
                }
        }

    private val stars = { count: Int -> List(count) { Item.Picture(Icon.Star) } }

    @Test
    fun repeatPrintsAndReadsAsKotlin() {
        val program = Program(listOf(Stmt.Repeat(num(3), listOf(Stmt.Print(pic(Icon.Star))), Layout.Inline)))
        assertEquals("repeat(3) { print(<Star>) }", program.print().text())
        assertEquals(stars(3), program.run().output)
    }

    @Test
    fun rangesCountThroughAndUntil() {
        val through =
            Stmt.For(
                "i",
                num(1),
                Slot(Piece.Range(RangeKind.Through)),
                num(3),
                null,
                listOf(Stmt.Print(name("i"))),
                Layout.Block,
            )
        val until = through.copy(range = Slot(Piece.Range(RangeKind.Until)))
        assertEquals("for (i in 1..3) {\n    print(i)\n}", Program(listOf(through)).print().text())
        assertEquals("for (i in 1 until 3) {\n    print(i)\n}", Program(listOf(until)).print().text())
        assertEquals((1..3).map { Item.Number(it) }, Program(listOf(through)).run().output)
        assertEquals((1..2).map { Item.Number(it) }, Program(listOf(until)).run().output)
        val stepped = through.copy(to = num(9), step = 3, body = listOf(Stmt.Print(pic(Icon.Star))))
        assertEquals(
            "for (i in 1..9 step 3) {",
            Program(listOf(stepped))
                .print()
                .text()
                .lines()
                .first(),
        )
        assertEquals(stars(3), Program(listOf(stepped)).run().output)
    }

    @Test
    fun ifFiltersAndPrintsInline() {
        val program =
            Program(
                listOf(
                    Stmt.For(
                        "i",
                        num(1),
                        Slot(Piece.Range(RangeKind.Through)),
                        num(5),
                        null,
                        listOf(
                            Stmt.If(
                                compared(name("i"), Compare.LessOrEqual, num(2)),
                                listOf(Stmt.Print(name("i"))),
                                Layout.Inline,
                            ),
                        ),
                        Layout.Block,
                    ),
                ),
            )
        assertEquals("for (i in 1..5) {\n    if (i <= 2) print(i)\n}", program.print().text())
        assertEquals(listOf(Item.Number(1), Item.Number(2)), program.run().output)
    }

    @Test
    fun namesShareOneListUnlessCopied() {
        val shared =
            Program(
                listOf(
                    Stmt.Declare(Keyword.Val, "a", Expr.NewList(Icon.Apple)),
                    Stmt.Declare(Keyword.Val, "b", name("a")),
                    Stmt.AddTo("b", Icon.Banana),
                ),
            )
        assertEquals("val a = mutableListOf(<Apple>)\nval b = a\nb.add(<Banana>)", shared.print().text())
        assertEquals(listOf(Icon.Apple, Icon.Banana), shared.run().lists.getValue("a"))
        val copied =
            Program(
                shared.statements.toMutableList().also {
                    it[1] =
                        Stmt.Declare(Keyword.Val, "b", Expr.CopyOf("a"))
                },
            )
        assertEquals("val b = a.toMutableList()", copied.print().text().lines()[1])
        assertEquals(listOf(Icon.Apple), copied.run().lists.getValue("a"))
    }

    @Test
    fun aLoopThatNeverEndsIsCaughtAndCounted() {
        val loop =
            Program(
                listOf(
                    Stmt.Declare(Keyword.Var, "i", num(0)),
                    Stmt.While(
                        compared(name("i"), Compare.Less, num(3)),
                        listOf(
                            Stmt.Joined(
                                listOf(
                                    Stmt.Print(pic(Icon.Star)),
                                    Stmt.Bump("i", Slot(Piece.Step(StepKind.Down), chip = true)),
                                ),
                            ),
                        ),
                    ),
                ),
            )
        assertEquals("var i = 0\nwhile (i < 3) {\n    print(<Star>); i--\n}", loop.print().text())
        assertTrue(loop.run().endless)
        val fixed = loop.replaced(loop.chips().single(), Piece.Step(StepKind.Up))
        assertEquals(stars(3), fixed.run().output)
        assertEquals(listOf(loop.chips().single()), loop.fixesFor(stars(3)))
    }

    @Test
    fun printedChipsMatchTheSlotOrder() {
        val program =
            Program(
                listOf(
                    Stmt.For(
                        "i",
                        num(1, chip = true),
                        Slot(Piece.Range(RangeKind.Until), chip = true),
                        num(3),
                        null,
                        listOf(Stmt.Print(name("i", chip = true))),
                        Layout.Block,
                    ),
                ),
            )
        val printed =
            program
                .print()
                .flatMap { it.tokens }
                .filter { it.chip }
                .mapNotNull { it.slot }
        assertEquals(program.chips(), printed)
    }
}
