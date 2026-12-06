package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.lang.CodeCard
import id.harissabil.kompyouter.core.lang.CodeLine
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import id.harissabil.kompyouter.core.microgames.library.FindTheBugRound
import id.harissabil.kompyouter.core.microgames.library.LoopCount
import id.harissabil.kompyouter.core.microgames.library.LoopCountRound
import id.harissabil.kompyouter.core.microgames.library.SameList
import id.harissabil.kompyouter.core.microgames.library.SameListRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.cardRect
import id.harissabil.kompyouter.microgames.drawCodeCard
import id.harissabil.kompyouter.microgames.drawCodeIcon
import id.harissabil.kompyouter.microgames.drawLibraryBackdrop
import id.harissabil.kompyouter.microgames.drawWantGot
import id.harissabil.kompyouter.microgames.fixedChip
import id.harissabil.kompyouter.microgames.interMood
import id.harissabil.kompyouter.microgames.pickedChip
import id.harissabil.kompyouter.microgames.plainChip
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import kotlin.math.abs

private const val CARD_TOP = 180f
private const val CHIP_REACH_X = 26f
private const val CHIP_REACH_Y = 40f
private const val LIST_HALF_WIDTH = 128f
private const val LIST_HALF_HEIGHT = 38f
private const val LIST_STEP = 94f
private const val LIST_ICON_STEP = 42f
private const val LIST_X = 168f
private const val COUNT_HALF = 50f
private const val COUNT_STEP = 124f
private const val STAR_STEP = 44f

private fun DrawScope.drawLibrary(
    screen: Rect,
    outcome: Outcome?,
    measurer: TextMeasurer,
    type: GameType,
) = drawLibraryBackdrop(screen, measurer, type, interMood(outcome), interFeet = Offset(380f, 812f), books = false)

private fun fitted(
    card: CodeCard,
    lines: List<CodeLine>,
    rows: Int = lines.size,
) = FittedCard(cardRect(card, lines, 0f, rows), CARD_TOP)

private fun near(
    center: Offset,
    at: Offset,
    halfWidth: Float,
    halfHeight: Float,
): Boolean = abs(center.x - at.x) < halfWidth && abs(center.y - at.y) < halfHeight

private fun SameListRound.listCenter(
    option: Int,
    top: Float,
): Offset = Offset(LIST_X, top + 110f + option * LIST_STEP)

fun DrawScope.drawDailySameList(
    round: SameListRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = SameList.outcome(round)
    drawLibrary(screen, outcome, measurer, type)
    val card = fitted(SameList.card, round.lines)
    drawFitted(card) { drawCodeCard(SameList.card, round.lines, card.rect, measurer, type) }
    drawSticker(
        measurer,
        Labels.Code.ASKED,
        Sticker(type.display, 40f, Palette.Cream, outline = 7f, shadow = 4f),
        Offset(LIST_X, card.bottom + 44f),
    )
    round.options.forEachIndexed { index, option ->
        val center = round.listCenter(index, card.bottom)
        val ring =
            when {
                round.chosen == index -> Palette.GlitchPink
                outcome == Outcome.Lost && round.answer == index -> Palette.KompyLime
                else -> null
            }
        if (ring != null) {
            drawRoundRect(
                ring,
                Offset(center.x - LIST_HALF_WIDTH - 10f, center.y - LIST_HALF_HEIGHT - 10f),
                Size(LIST_HALF_WIDTH * 2 + 20f, LIST_HALF_HEIGHT * 2 + 20f),
                CornerRadius(22f),
                style = inkStroke(6f),
            )
        }
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - LIST_HALF_WIDTH, center.y - LIST_HALF_HEIGHT + 7f),
            Size(LIST_HALF_WIDTH * 2, LIST_HALF_HEIGHT * 2),
            CornerRadius(16f),
        )
        inkRect(
            center.x - LIST_HALF_WIDTH,
            center.y - LIST_HALF_HEIGHT,
            LIST_HALF_WIDTH * 2,
            LIST_HALF_HEIGHT * 2,
            Palette.Cream,
            7f,
            radius = 16f,
        )
        inkRect(center.x - LIST_HALF_WIDTH - 14f, center.y - 15f, 30f, 30f, Palette.Ink, 4f, radius = 8f)
        drawSticker(
            measurer,
            Labels.Code.optionLetters[index],
            Sticker(type.display, 20f, Palette.Cream, 0f, 0f),
            Offset(center.x - LIST_HALF_WIDTH + 1f, center.y),
        )
        val width = option.size * LIST_ICON_STEP
        val bracket = Sticker(type.terminal, 48f, Palette.Ink, 0f, 0f)
        drawSticker(measurer, Labels.Code.LIST_OPEN, bracket, Offset(center.x - width / 2f - 18f, center.y))
        drawSticker(measurer, Labels.Code.LIST_CLOSE, bracket, Offset(center.x + width / 2f + 18f, center.y))
        option.forEachIndexed { at, icon ->
            drawCodeIcon(icon, Offset(center.x - width / 2f + (at + 0.5f) * LIST_ICON_STEP, center.y), 36f)
        }
    }
}

fun dailySameListTap(
    round: SameListRound,
    at: Offset,
): Gesture? {
    val bottom = fitted(SameList.card, round.lines).bottom
    return round.options.indices
        .firstOrNull { near(round.listCenter(it, bottom), at, LIST_HALF_WIDTH + 12f, LIST_STEP / 2f) }
        ?.let { Gesture.Tap(round.optionCenter(it)) }
}

fun DrawScope.drawDailyFindTheBug(
    round: FindTheBugRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = FindTheBug.outcome(round)
    drawLibrary(screen, outcome, measurer, type)
    val card = fitted(FindTheBug.card, round.lines)
    drawFitted(card) {
        drawCodeCard(FindTheBug.card, round.lines, card.rect, measurer, type, chipLook = { slot ->
            when {
                slot == round.tapped && outcome == Outcome.Won -> fixedChip
                slot == round.tapped -> pickedChip
                outcome == Outcome.Lost && slot == round.bug -> fixedChip
                else -> plainChip
            }
        })
    }
    val panelTop = card.bottom + 36f
    drawWantGot(Rect(33f, panelTop, 407f, panelTop + 220f), round.want, round.got, null, measurer, type)
}

fun dailyFindTheBugTap(
    round: FindTheBugRound,
    at: Offset,
): Gesture? {
    val card = fitted(FindTheBug.card, round.lines)
    val landscape = card.toLandscape(at)
    return FindTheBug.card
        .boxes(round.lines)
        .filter { round.lines[it.line].tokens[it.token].chip }
        .filter {
            abs(landscape.x - it.center.x) < it.halfWidth + CHIP_REACH_X / card.fit &&
                abs(landscape.y - it.center.y) < CHIP_REACH_Y / card.fit
        }.minByOrNull { abs(landscape.x - it.center.x) + abs(landscape.y - it.center.y) }
        ?.let { Gesture.Tap(it.center) }
}

private fun countCenter(
    option: Int,
    y: Float,
): Offset = Offset(PortraitStage.width / 2f + (option - 1) * COUNT_STEP, y)

private fun LoopCountRound.layout(): Pair<FittedCard, Float> {
    val card = fitted(LoopCount.card, lines, rows = 3)
    return card to card.bottom + 160f
}

fun DrawScope.drawDailyLoopCount(
    round: LoopCountRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = LoopCount.outcome(round)
    drawLibrary(screen, outcome, measurer, type)
    val (card, optionY) = round.layout()
    drawFitted(card) { drawCodeCard(LoopCount.card, round.lines, card.rect, measurer, type) }
    val bar = Rect(24f, card.bottom + 24f, 416f, card.bottom + 80f)
    drawRoundRect(Palette.Ink, bar.topLeft, bar.size, CornerRadius(14f))
    val prompt = Sticker(type.terminal, 32f, Palette.KompyLime, 0f, 0f)
    drawSticker(measurer, Labels.Code.OUTPUT, prompt, Offset(bar.left + 64f, bar.center.y))
    if (outcome == null) {
        drawSticker(
            measurer,
            Labels.Code.CURSOR,
            prompt.copy(fill = Palette.Cream),
            Offset(bar.left + 132f, bar.center.y),
        )
    } else {
        val step = minOf(STAR_STEP, (bar.width - 150f) / round.answer)
        val printed =
            ((idleMillis - round.elapsedMillis) / Motion.STAR_PRINT_MILLIS + 1).toInt().coerceIn(
                0,
                round.answer,
            )
        repeat(printed) { star ->
            drawCodeIcon(
                Icon.Star,
                Offset(bar.left + 144f + star * step, bar.center.y),
                minOf(
                    30f,
                    step - 2f,
                ),
            )
        }
    }
    round.options.forEachIndexed { index, number ->
        val center = countCenter(index, optionY)
        val fill =
            when {
                round.chosen == index && outcome == Outcome.Lost -> Palette.GlitchPink
                round.chosen == index -> Palette.BitsyYellow
                outcome == Outcome.Lost && number == round.answer -> Palette.KompyLime
                else -> Palette.Cream
            }
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - COUNT_HALF, center.y - COUNT_HALF + 9f),
            Size(
                COUNT_HALF * 2,
                COUNT_HALF * 2,
            ),
            CornerRadius(16f),
        )
        inkRect(center.x - COUNT_HALF, center.y - COUNT_HALF, COUNT_HALF * 2, COUNT_HALF * 2, fill, 7f, radius = 16f)
        drawSticker(
            measurer,
            number.toString(),
            Sticker(type.display, 50f, Palette.Ink, 0f, 0f),
            center + Offset(0f, 4f),
        )
    }
}

fun dailyLoopCountTap(
    round: LoopCountRound,
    at: Offset,
): Gesture? {
    val optionY = round.layout().second
    return round.options.indices
        .firstOrNull { near(countCenter(it, optionY), at, COUNT_STEP / 2f, COUNT_HALF + 14f) }
        ?.let { Gesture.Tap(round.optionCenter(it)) }
}
