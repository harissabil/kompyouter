package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.os.Diner
import id.harissabil.kompyouter.core.microgames.os.Untangle
import id.harissabil.kompyouter.core.microgames.os.UntangleRound
import id.harissabil.kompyouter.microgames.drawDiner
import id.harissabil.kompyouter.microgames.drawWaitArrow
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkOval
import kotlin.math.hypot

private const val TOUCH_RADIUS = 76f

private fun seat(landscape: ScenePoint): ScenePoint =
    when {
        landscape.x < 250f -> ScenePoint(72f, 490f)
        landscape.x < 500f -> ScenePoint(118f, 725f)
        landscape.x < 760f -> ScenePoint(220f, 300f)
        landscape.x < 1000f -> ScenePoint(322f, 725f)
        else -> ScenePoint(368f, 490f)
    }

private fun Diner.portrait(): Diner = copy(center = seat(center))

private const val BOTTOM_ROW_Y = 700f

private fun labelAt(seat: ScenePoint): Offset =
    when {
        seat.y < BOTTOM_ROW_Y -> Offset(0f, -76f)
        seat.x < PortraitStage.width / 2 -> Offset(-62f, -64f)
        else -> Offset(62f, -64f)
    }

fun DrawScope.drawDailyUntangle(
    round: UntangleRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.DinerMint, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.DinerMintDot, Offset.Zero)
    inkOval(220f, 515f, 160f, 250f, Palette.Case, 8f)
    val outcome = Untangle.outcome(round)
    val diners = round.diners.map { it.portrait() }
    diners.forEachIndexed { index, diner ->
        val original = round.diners[index]
        val wrongTap = round.released == original && !original.inLoop
        val shake = if (wrongTap && idleMillis > 0) ((idleMillis / 40) % 3 - 1) * 4f else 0f
        val cheering = outcome == Outcome.Won && original.inLoop
        drawDiner(
            diner,
            cheering,
            released = round.released == original && outcome == Outcome.Won,
            shake,
            measurer,
            type,
            labelAt(diner.center),
        )
    }
    diners.forEach { diner ->
        val showLoop = outcome != null && diner.inLoop && diners[diner.waitsFor].inLoop
        drawWaitArrow(diner, diners[diner.waitsFor], if (showLoop) Palette.GlitchPink else Palette.Ink)
    }
}

fun dailyUntangleTap(
    round: UntangleRound,
    at: Offset,
): Gesture? =
    round.diners
        .filter { hypot(seat(it.center).x - at.x, seat(it.center).y - at.y) < TOUCH_RADIUS }
        .minByOrNull { hypot(seat(it.center).x - at.x, seat(it.center).y - at.y) }
        ?.let { Gesture.Tap(it.center) }
