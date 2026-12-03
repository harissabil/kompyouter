package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.art.BOOMBOX_HEIGHT
import id.harissabil.kompyouter.art.BOOMBOX_WIDTH
import id.harissabil.kompyouter.art.drawBoombox
import id.harissabil.kompyouter.art.drawGlitchDj
import id.harissabil.kompyouter.art.drawGlitchLaughing
import id.harissabil.kompyouter.art.drawGlitchSmug
import id.harissabil.kompyouter.core.game.Announcement
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.game.Run
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.svgPath

private val glitchLaughAnchor = Offset(132.9f, 321.6f)
private val glitchStandAnchor = Offset(124f, 304f)
private val glitchDjAnchor = Offset(151.1f, 304f)
private val lifeCursor = svgPath("M0 0 L0 88 L22 68 L38 102 L56 94 L40 62 L70 62 Z")
private val cyanStripe = svgPath("M-40 470 L1320 300 L1320 340 L-40 510 Z")
private val pinkStripe = svgPath("M-40 540 L1320 370 L1320 400 L-40 570 Z")
private val remixCard = Rect(720f, 150f, 1220f, 520f)
private val remixPlay = Rect(720f, 600f, 1020f, 672f)
private val remixContinue = Rect(520f, 616f, 780f, 690f)
private const val CARD_SLOT_WIDTH = 46f
private const val CARD_SLOT_HEIGHT = 62f
private const val CARD_SLOT_STEP = 56f

private fun DrawScope.drawGlitchLine(
    text: String,
    center: Offset,
    size: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val style = Sticker(type.terminal, size, Palette.GlitchPink, outline = 0f, shadow = 0f)
    drawSticker(measurer, text, style.copy(fill = Palette.GlitchCyan), center + Offset(-3f, 2f))
    drawSticker(measurer, text, style, center)
}

private fun remixLine(
    run: Run<*>,
    beat: Beat.Between,
): String? =
    when {
        beat.announcement == Announcement.Boss -> null
        beat.announcement == Announcement.SpeedUp -> Script.REMIX_SPEED_UP
        beat.reaction == Reaction.Happy -> Script.pick(Script.remixWin, run.seed, run.played.size)
        beat.reaction == Reaction.Panicked -> Script.pick(Script.remixLoss, run.seed, run.played.size)
        else -> null
    }

private fun remixSticker(beat: Beat.Between): String? =
    when {
        beat.modifier != null -> Labels.Kernel.trick(beat.modifier)
        beat.announcement == Announcement.Boss -> Labels.Stage.BOSS
        beat.announcement == Announcement.SpeedUp -> Labels.Stage.SPEED_UP
        else -> null
    }

fun DrawScope.drawRemixBetween(
    run: Run<*>,
    beat: Beat.Between,
    beatMillis: Long,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    drawRemixNight(viewport.screen)
    inkPath(cyanStripe, Palette.GlitchCyan, 7f)
    inkPath(pinkStripe, Palette.GlitchPink, 7f)
    repeat(Stage.STARTING_LIVES) { life ->
        translate(viewport.safe.left + 40f + life * 54f, viewport.safe.top + 30f) {
            scale(0.5f, Offset.Zero) {
                inkPath(
                    lifeCursor,
                    if (life <
                        run.lives
                    ) {
                        Palette.White
                    } else {
                        Palette.LifeLost
                    },
                    10f,
                )
            }
        }
    }
    drawSticker(
        measurer,
        run.cleared.toString(),
        Sticker(type.display, 110f, Palette.BitsyYellow, outline = 16f, shadow = 10f),
        Offset(640f, 100f),
    )
    val idle = if (reduceMotion) 0L else beatMillis
    posed(Offset(1040f, 610f + bob(idle, 6f, 900)), 0f, 0.8696f, 0.8696f, glitchStandAnchor) {
        drawGlitchSmug(echoShift(idle))
    }
    drawBoombox(Offset(840f, 530f))
    drawSticker(
        measurer,
        Labels.Remix.BOOTH,
        Sticker(type.terminal, 34f, Palette.GlitchCyan, outline = 0f, shadow = 0f),
        Offset(840f + BOOMBOX_WIDTH / 2f, 530f + BOOMBOX_HEIGHT + 30f),
    )
    remixLine(run, beat)?.let { line ->
        val width =
            measureSticker(
                measurer,
                line,
                Sticker(type.terminal, 40f, Palette.GlitchPink, outline = 0f, shadow = 0f),
            ).width
        drawGlitchLine(
            line,
            Offset(minOf(1150f + width / 2f, viewport.safe.right - 24f - width / 2f), 350f),
            40f,
            measurer,
            type,
        )
    }
    remixSticker(beat)?.let { text ->
        val pop =
            if (reduceMotion) {
                1f
            } else {
                lerp(
                    1.6f,
                    1f,
                    spring(beatMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS),
                )
            }
        drawModifierSticker(text, beat.modifier, pop, measurer, type)
    }
}

private fun DrawScope.drawModifierSticker(
    text: String,
    modifier: GlitchEffect?,
    pop: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val label = Sticker(type.display, 96f, Palette.Cream, outline = 14f, shadow = 0f)
    val labelSize = measureSticker(measurer, text, label)
    val iconWidth = if (modifier == null) 0f else 134f
    val box = Rect(250f, 250f, 250f + 80f + iconWidth + labelSize.width, 250f + labelSize.height + 24f)
    rotate(-6f, box.center) {
        scale(pop, box.center) {
            drawRoundRect(Palette.Ink, box.topLeft + Offset(0f, 12f), box.size, CornerRadius(26f))
            inkRect(box.left, box.top, box.width, box.height, Palette.GlitchPink, 9f, radius = 26f)
            modifier?.let { translate(box.left + 95f, box.center.y) { drawModifierIcon(it) } }
            drawSticker(
                measurer,
                text,
                label,
                Offset(
                    box.left + 40f + iconWidth + labelSize.width / 2f,
                    box.center.y + 4f,
                ),
            )
        }
    }
}

private val iconFlap = svgPath("M-42 -28 L0 4 L42 -28")

private fun DrawScope.drawModifierIcon(effect: GlitchEffect) {
    if (effect == GlitchEffect.Mirror) {
        scale(-0.7f, 0.7f, Offset.Zero) { translate(-35f, -51f) { inkPath(lifeCursor, Palette.White, 10f) } }
        return
    }
    val flipY = if (effect == GlitchEffect.UpsideDown) -1f else 1f
    scale(0.9f, 0.9f * flipY, Offset.Zero) {
        drawRoundRect(Palette.Ink, Offset(-46f, -20f), Size(92f, 64f), CornerRadius(8f))
        inkRect(-46f, -32f, 92f, 64f, Palette.BitsyYellow, 6f, radius = 8f)
        inkPath(iconFlap, Palette.BitsyYellow, 6f)
        drawCircle(Palette.Ink, 9f, Offset(-14f, 10f))
    }
    if (effect == GlitchEffect.Junk) {
        listOf(Offset(-40f, -36f), Offset(22f, 18f), Offset(34f, -30f)).forEachIndexed { index, at ->
            inkRect(at.x, at.y, 20f, 20f, if (index == 1) Palette.GlitchCyan else Palette.GlitchPink, 4f)
        }
    }
}

@Composable
fun RemixHomeScene(
    onPlay: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val gameSave = LocalGameSave.current
    val save by gameSave.data.collectAsState()
    LaunchedEffect(Unit) { gameSave.update { it.seeRemixIntro() } }
    BackPress(onBack)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    drawRemixNight(viewport.screen)
                    val chip = backChipBounds(viewport)
                    val title = Sticker(type.display, 96f, Palette.GlitchPink, outline = 14f, shadow = 0f)
                    val titleWidth = measureSticker(measurer, Labels.Remix.TITLE, title).width
                    val titleCenter = Offset(chip.right + 24f + titleWidth / 2f, 92f)
                    drawSticker(
                        measurer,
                        Labels.Remix.TITLE,
                        title.copy(fill = Palette.GlitchCyan, outline = 14f),
                        titleCenter + Offset(-8f, 4f),
                    )
                    drawSticker(measurer, Labels.Remix.TITLE, title, titleCenter)
                    val tagline = Sticker(type.terminal, 34f, Palette.GlitchCyan, outline = 0f, shadow = 0f)
                    val taglineWidth = measureSticker(measurer, Labels.Remix.TAGLINE, tagline).width
                    drawSticker(
                        measurer,
                        Labels.Remix.TAGLINE,
                        tagline,
                        Offset(chip.right + 28f + taglineWidth / 2f, 168f),
                    )
                    val idle = if (reduceMotion) 0L else time
                    posed(Offset(360f, 520f + bob(idle, 6f, 900)), 0f, 1.087f, 1.087f, glitchDjAnchor) {
                        drawGlitchDj(echoShift(idle))
                    }
                    drawBoombox(Offset(160f, 440f))
                    drawSticker(
                        measurer,
                        Labels.Remix.BOOTH,
                        Sticker(type.terminal, 34f, Palette.GlitchCyan, outline = 0f, shadow = 0f),
                        Offset(360f, 600f),
                    )
                    drawRemixCard(save.remixBest, measurer, type)
                }
            }
            BackChip(backChipBounds(viewport), viewport, onBack)
            StickerButton(
                label = Labels.Remix.PLAY,
                labelSticker = Sticker(type.display, 48f, Palette.Cream, outline = 0f, shadow = 0f),
                fill = Palette.GlitchPink,
                bounds = remixPlay,
                viewport = viewport,
                onClick = onPlay,
                primary = true,
            )
        }
    }
}

private fun DrawScope.drawRemixCard(
    best: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.TerminalShadow, remixCard.topLeft + Offset(10f, 10f), remixCard.size, CornerRadius(26f))
    inkRect(remixCard.left, remixCard.top, remixCard.width, remixCard.height, Palette.RemixCard, 8f, radius = 26f)
    val heading = Sticker(type.body, 24f, Palette.GlitchCyan, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawLeft(Labels.Remix.BEST_RUN, heading, 760f, 204f, measurer)
    drawLeft(
        best.toString(),
        Sticker(type.display, 96f, Palette.KompyLime, outline = 0f, shadow = 0f),
        760f,
        270f,
        measurer,
    )
    val found = Unlocks.remixCards.count { (needed, _) -> best >= needed }
    drawLeft(Labels.Remix.cards(found, Unlocks.remixCards.size), heading, 760f, 356f, measurer)
    Unlocks.remixCards.indices.forEach { index ->
        val left = 760f + index * CARD_SLOT_STEP
        if (index < found) {
            drawRoundRect(
                Palette.TerminalShadow,
                Offset(left, 394f),
                Size(CARD_SLOT_WIDTH, CARD_SLOT_HEIGHT),
                CornerRadius(9f),
            )
            inkRect(left, 390f, CARD_SLOT_WIDTH, CARD_SLOT_HEIGHT, Palette.GlitchPink, 5f, radius = 9f)
        } else {
            inkRect(
                left,
                390f,
                CARD_SLOT_WIDTH,
                CARD_SLOT_HEIGHT,
                Palette.RemixCard,
                4f,
                radius = 9f,
                dashes = floatArrayOf(9f, 7f),
            )
        }
    }
    Unlocks.nextRemixCard(best)?.let { needed ->
        val muted =
            Sticker(type.body, 20f, Palette.RemixMuted, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        drawLeft(Labels.Remix.nextCard(needed), muted, 760f, 484f, measurer)
    }
}

private fun DrawScope.drawLeft(
    text: String,
    sticker: Sticker,
    left: Float,
    centerY: Float,
    measurer: TextMeasurer,
) {
    drawSticker(measurer, text, sticker, Offset(left + measureSticker(measurer, text, sticker).width / 2f, centerY))
}

@Composable
fun RemixOverScene(
    summary: RunSummary,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val save by LocalGameSave.current.data.collectAsState()
    val newCard = summary.newCards.filter { it in Unlocks.remixCards.map { (_, card) -> card } }.maxOrNull()
    BackPress(onContinue)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    drawRemixNight(viewport.screen)
                    drawGlitchLine(Labels.Remix.OVER, Offset(640f, 96f), 96f, measurer, type)
                    drawRemixScore(summary.cleared, save.remixBest, measurer, type)
                    val idle = if (reduceMotion) 0L else time
                    posed(Offset(640f, 620f + bob(idle, 6f, 700)), 0f, 0.9597f, 0.9597f, glitchLaughAnchor) {
                        drawGlitchLaughing(echoShift(idle))
                        drawLaughs(Offset(240f, 28f), measurer, type)
                    }
                    newCard?.let { number ->
                        (Cards.details[number] as? CardDetail.Item)?.let { drawNewRemixCard(it, measurer, type) }
                    }
                }
            }
            StickerButton(
                label = Labels.Remix.CONTINUE,
                labelSticker = Sticker(type.display, 40f, Palette.Cream, outline = 0f, shadow = 0f),
                fill = Palette.GlitchPink,
                bounds = remixContinue,
                viewport = viewport,
                onClick = onContinue,
                primary = true,
            )
        }
    }
}

private fun DrawScope.drawRemixScore(
    score: Int,
    best: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    val card = Rect(60f, 220f, 450f, 470f)
    rotate(-3f, card.center) {
        drawRoundRect(Palette.Ink, card.topLeft, card.size, CornerRadius(24f))
        drawRoundRect(Palette.GlitchPink, card.topLeft, card.size, CornerRadius(24f), style = Stroke(6f))
        val label =
            Sticker(type.body, 24f, Palette.GlitchCyan, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        drawLeft(Labels.Arcade.SCORE, label, card.left + 34f, card.top + 46f, measurer)
        drawLeft(
            score.toString(),
            Sticker(type.display, 110f, Palette.KompyLime, outline = 0f, shadow = 0f),
            card.left + 34f,
            card.top + 130f,
            measurer,
        )
        drawLeft(
            Labels.Remix.best(best),
            label.copy(fill = Palette.BitsyYellow),
            card.left + 34f,
            card.bottom - 42f,
            measurer,
        )
    }
}

private fun DrawScope.drawNewRemixCard(
    card: CardDetail.Item,
    measurer: TextMeasurer,
    type: GameType,
) {
    val box = Rect(880f, 200f, 1220f, 470f)
    rotate(3f, box.center) {
        drawRoundRect(Palette.TerminalShadow, box.topLeft + Offset(10f, 10f), box.size, CornerRadius(22f))
        inkRect(box.left, box.top, box.width, box.height, Palette.Cream, 8f, radius = 22f)
        val pill = Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        val pillSize = measureSticker(measurer, Labels.Remix.NEW_CARD, pill)
        val pillBox =
            Rect(
                box.left + 26f,
                box.top + 22f,
                box.left + 26f + pillSize.width + 32f,
                box.top + 22f + pillSize.height + 10f,
            )
        inkRect(
            pillBox.left,
            pillBox.top,
            pillBox.width,
            pillBox.height,
            Palette.GlitchPink,
            4f,
            radius =
                pillBox.height / 2f,
        )
        drawSticker(measurer, Labels.Remix.NEW_CARD, pill, pillBox.center)
        drawLeft(
            card.title,
            Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f),
            box.left + 26f,
            pillBox.bottom + 36f,
            measurer,
        )
        drawParagraph(
            measurer,
            card.text,
            Sticker(type.body, 21f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            Offset(box.left + 26f, pillBox.bottom + 66f),
            box.width - 52f,
            lineHeight = 1.3f,
        )
    }
}
