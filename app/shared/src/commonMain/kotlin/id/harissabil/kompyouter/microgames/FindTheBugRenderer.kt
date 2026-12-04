package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import id.harissabil.kompyouter.core.microgames.library.FindTheBugRound
import id.harissabil.kompyouter.theme.GameType

private val panel = Rect(830f, 220f, 1204f, 440f)

fun DrawScope.drawFindTheBug(
    round: FindTheBugRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = FindTheBug.outcome(round)
    drawLibraryBackdrop(screen, measurer, type, interMood(outcome))
    drawCodeCard(
        FindTheBug.card,
        round.lines,
        cardRect(
            FindTheBug.card,
            round.lines,
            640f,
        ),
        measurer,
        type,
        chipLook = { slot ->
            when {
                slot == round.tapped && outcome == Outcome.Won -> fixedChip
                slot == round.tapped -> pickedChip
                outcome == Outcome.Lost && slot == round.bug -> fixedChip
                else -> plainChip
            }
        },
    )
    drawWantGot(panel, round.want, round.got, null, measurer, type)
}
