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
import androidx.compose.ui.graphics.StrokeCap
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
import id.harissabil.kompyouter.core.game.GambleChoice
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.game.Run
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.StickerTile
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
import kotlin.math.ceil

private val glitchLaughAnchor = Offset(132.9f, 321.6f)
private val glitchStandAnchor = Offset(124f, 304f)
private val glitchDjAnchor = Offset(151.1f, 304f)
private val lifeCursor = svgPath("M0 0 L0 88 L22 68 L38 102 L56 94 L40 62 L70 62 Z")
private val cyanStripe = svgPath("M-40 470 L1320 300 L1320 340 L-40 510 Z")
private val pinkStripe = svgPath("M-40 540 L1320 370 L1320 400 L-40 570 Z")
private val remixCard = Rect(720f, 150f, 1220f, 540f)
private val remixPlay = Rect(720f, 600f, 1020f, 672f)
private val remixContinue = Rect(520f, 616f, 780f, 690f)
private val gambleSafeCard = Rect(110f, 200f, 440f, 530f)
private val gambleGlitchyCard = Rect(840f, 200f, 1170f, 530f)
private val doubleTimeArrow = svgPath("M-40 -26 L-4 0 L-40 26 Z M4 -26 L40 0 L4 26 Z")
private val blinkIconBlocks =
    listOf(
        Offset(-55f, -45f),
        Offset(-18f, -22f),
        Offset(19f, 1f),
        Offset(-54f, 24f),
        Offset(-17f, -43f),
        Offset(20f, -20f),
        Offset(-53f, 3f),
        Offset(-16f, 26f),
        Offset(21f, -41f),
        Offset(-52f, -18f),
        Offset(-15f, 5f),
        Offset(22f, 28f),
        Offset(-51f, -39f),
        Offset(-14f, -16f),
        Offset(23f, 7f),
        Offset(-50f, 30f),
        Offset(-13f, -37f),
        Offset(24f, -14f),
        Offset(-49f, 9f),
        Offset(-12f, 32f),
        Offset(25f, -35f),
        Offset(-48f, -12f),
        Offset(-11f, 11f),
        Offset(26f, 34f),
        Offset(-47f, -33f),
        Offset(-10f, -10f),
        Offset(27f, 13f),
        Offset(-46f, 36f),
        Offset(-9f, -31f),
        Offset(28f, -8f),
        Offset(-45f, 15f),
        Offset(-8f, 38f),
        Offset(29f, -29f),
        Offset(-44f, -6f),
        Offset(-7f, 17f),
        Offset(30f, 40f),
        Offset(-43f, -27f),
        Offset(-6f, -4f),
        Offset(31f, 19f),
        Offset(-42f, 42f),
    )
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
        beat.announcement == Announcement.Boss -> Script.REMIX_BOSS
        beat.gambleChoice == GambleChoice.Safe -> Script.REMIX_GAMBLE_SAFE
        beat.gambleChoice == GambleChoice.Glitchy -> Script.REMIX_GAMBLE_GLITCHY
        beat.reaction == Reaction.Happy && run.combo == Stage.COMBO_X3_AT -> Script.REMIX_COMBO_MAX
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
    drawRemixHud(run, viewport, measurer, type)
    val livesLeft = pauseChipBounds(viewport.safe).left - 244f
    repeat(Stage.STARTING_LIVES) { life ->
        translate(livesLeft + life * 54f, viewport.safe.top + 30f) {
            scale(0.5f, Offset.Zero) {
                inkPath(
                    lifeCursor,
                    if (life < run.lives) Palette.White else Palette.LifeLost,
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
    val boss = beat.boss
    if (boss != null) {
        drawRemixBossSticker(boss, pop, measurer, type)
    } else {
        remixSticker(beat)?.let { text ->
            drawModifierSticker(text, beat.modifier, pop, measurer, type)
        }
    }
}

private fun DrawScope.drawRemixBossSticker(
    boss: MicrogameId,
    pop: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val host = hostOf(Microgames.districtOf(boss))
    val titleStyle = Sticker(type.display, 84f, Palette.Cream, outline = 14f, shadow = 0f)
    val titleSize = measureSticker(measurer, Labels.Stage.BOSS, titleStyle)
    val chipStyle = Sticker(type.display, 34f, Palette.Cream, outline = 6f, shadow = 0f)
    val bossName = Labels.microgame(boss)
    val nameSize = measureSticker(measurer, bossName, chipStyle)
    val chipWidth = 72f + nameSize.width + 24f
    val contentWidth = maxOf(titleSize.width, chipWidth)
    val box = Rect(180f, 224f, 180f + contentWidth + 84f, 224f + titleSize.height + 84f)
    rotate(-6f, box.center) {
        scale(pop, box.center) {
            drawRoundRect(Palette.Ink, box.topLeft + Offset(0f, 12f), box.size, CornerRadius(26f))
            inkRect(box.left, box.top, box.width, box.height, Palette.GlitchPink, 9f, radius = 26f)
            drawSticker(
                measurer,
                Labels.Stage.BOSS,
                titleStyle,
                Offset(box.center.x, box.top + 14f + titleSize.height / 2f),
            )
            val chipHeight = 56f
            val chipLeft = box.center.x - chipWidth / 2f
            val chipTop = box.bottom - chipHeight - 16f
            inkRect(
                chipLeft,
                chipTop,
                chipWidth,
                chipHeight,
                host.colors.back,
                5f,
                radius = chipHeight / 2f,
            )
            val iconCenter = Offset(chipLeft + 34f, chipTop + chipHeight / 2f)
            scale(0.88f, iconCenter) { drawHostIcon(host, iconCenter) }
            drawSticker(
                measurer,
                bossName,
                chipStyle,
                Offset(chipLeft + 70f + nameSize.width / 2f, chipTop + chipHeight / 2f + 2f),
            )
        }
    }
}

private fun DrawScope.drawRemixHud(
    run: Run<*>,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
) {
    val left = viewport.safe.left + 40f
    val top = viewport.safe.top + 30f
    val scoreHeading =
        Sticker(type.body, 20f, Palette.GlitchCyan, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawLeft(Labels.Remix.SCORE_LOWER, scoreHeading, left, top + 12f, measurer)
    val scoreText = Labels.Remix.formatScore(run.score)
    drawLeft(
        scoreText,
        Sticker(type.display, 58f, Palette.KompyLime, outline = 8f, shadow = 0f),
        left,
        top + 56f,
        measurer,
    )
    val rowY = top + 114f
    val multStyle = Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f)
    val multText = Labels.Remix.multiplier(run.comboMultiplier)
    val multSize = measureSticker(measurer, multText, multStyle)
    val multBox = Rect(left, rowY - 22f, left + multSize.width + 26f, rowY + 22f)
    inkRect(multBox.left, multBox.top, multBox.width, multBox.height, Palette.BitsyYellow, 5f, radius = 12f)
    drawSticker(measurer, multText, multStyle, multBox.center)

    val comboStyle = Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val comboText = Labels.Remix.combo(run.combo)
    val comboLeft = multBox.right + 12f
    drawLeft(comboText, comboStyle, comboLeft, rowY, measurer)

    if (run.glitchyActive) {
        val comboWidth = measureSticker(measurer, comboText, comboStyle).width
        val badgeStyle = Sticker(type.display, 22f, Palette.Cream, outline = 0f, shadow = 0f)
        val badgeSize = measureSticker(measurer, Labels.Remix.GLITCHY_BADGE, badgeStyle)
        val badgeLeft = comboLeft + comboWidth + 12f
        val badgeBox = Rect(badgeLeft, rowY - 18f, badgeLeft + badgeSize.width + 20f, rowY + 18f)
        inkRect(badgeBox.left, badgeBox.top, badgeBox.width, badgeBox.height, Palette.GlitchPink, 4f, radius = 10f)
        drawSticker(measurer, Labels.Remix.GLITCHY_BADGE, badgeStyle, badgeBox.center)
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
    when (effect) {
        GlitchEffect.Mirror -> {
            scale(-0.7f, 0.7f, Offset.Zero) { translate(-35f, -51f) { inkPath(lifeCursor, Palette.White, 10f) } }
        }

        GlitchEffect.Blink -> {
            drawRoundRect(Palette.Ink, Offset(-55f, -45f), Size(110f, 90f), CornerRadius(10f))
            blinkIconBlocks.forEachIndexed { index, at ->
                val color = if (index % 2 == 0) Palette.GlitchCyan else Palette.GlitchPink
                drawRect(color, at, Size(9f, 9f))
            }
        }

        GlitchEffect.DoubleTime -> {
            inkPath(doubleTimeArrow, Palette.BitsyYellow, 7f)
        }

        GlitchEffect.UpsideDown, GlitchEffect.ColourSwap, GlitchEffect.FakeButtons, GlitchEffect.Junk -> {
            val flipY = if (effect == GlitchEffect.UpsideDown) -1f else 1f
            scale(0.9f, 0.9f * flipY, Offset.Zero) {
                drawRoundRect(Palette.Ink, Offset(-46f, -20f), Size(92f, 64f), CornerRadius(8f))
                inkRect(-46f, -32f, 92f, 64f, Palette.BitsyYellow, 6f, radius = 8f)
                inkPath(iconFlap, Palette.BitsyYellow, 6f)
                drawCircle(Palette.Ink, 9f, Offset(-14f, 10f))
            }
        }
    }
}

fun DrawScope.drawRemixGamble(
    beatMillis: Long,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    drawRemixNight(viewport.screen)
    drawGlitchLine(Script.REMIX_GAMBLE_OFFER, Offset(640f, 82f), 76f, measurer, type)
    val leftMillis = (Stage.GAMBLE_MILLIS - beatMillis).coerceAtLeast(0L)
    val ratio = leftMillis.toFloat() / Stage.GAMBLE_MILLIS
    val seconds = ceil(leftMillis / 1_000.0).toInt().coerceAtLeast(1)
    val ringCenter = Offset(640f, 210f)
    drawCircle(Palette.Ink, 48f, ringCenter)
    drawArc(
        color = Palette.GlitchCyan,
        startAngle = -90f,
        sweepAngle = 360f * ratio,
        useCenter = false,
        topLeft = ringCenter - Offset(40f, 40f),
        size = Size(80f, 80f),
        style = Stroke(12f, cap = StrokeCap.Round),
    )
    drawSticker(
        measurer,
        seconds.toString(),
        Sticker(type.display, 44f, Palette.Cream, outline = 0f, shadow = 0f),
        ringCenter,
    )
    val idle = if (reduceMotion) 0L else beatMillis
    posed(Offset(640f, 700f + bob(idle, 6f, 800)), 0f, 1.087f, 1.087f, glitchStandAnchor) {
        drawGlitchSmug(echoShift(idle))
    }
}

@Composable
fun RemixGambleControls(
    viewport: Viewport,
    onChoice: (GambleChoice) -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    StickerTile(
        bounds = gambleSafeCard,
        radius = 28f,
        viewport = viewport,
        onClick = { onChoice(GambleChoice.Safe) },
        tiltDegrees = -6f,
    ) {
        drawGambleCard(
            bounds = gambleSafeCard,
            fill = Palette.Cream,
            title = Labels.Remix.GAMBLE_SAFE,
            titleColor = Palette.KompyLime,
            description = Labels.Remix.GAMBLE_SAFE_DESC,
            measurer = measurer,
            type = type,
        )
    }
    StickerTile(
        bounds = gambleGlitchyCard,
        radius = 28f,
        viewport = viewport,
        onClick = { onChoice(GambleChoice.Glitchy) },
        tiltDegrees = 6f,
    ) {
        drawGambleCard(
            bounds = gambleGlitchyCard,
            fill = Palette.GlitchPink,
            title = Labels.Remix.GAMBLE_GLITCHY,
            titleColor = Palette.Cream,
            description = Labels.Remix.GAMBLE_GLITCHY_DESC,
            measurer = measurer,
            type = type,
        )
    }
}

private fun DrawScope.drawGambleCard(
    bounds: Rect,
    fill: androidx.compose.ui.graphics.Color,
    title: String,
    titleColor: androidx.compose.ui.graphics.Color,
    description: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.TerminalShadow, bounds.topLeft + Offset(12f, 12f), bounds.size, CornerRadius(28f))
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, fill, 9f, radius = 28f)
    drawLeft(
        title,
        Sticker(type.display, 72f, titleColor, outline = 12f, shadow = 0f),
        bounds.left + 30f,
        bounds.top + 66f,
        measurer,
    )
    drawParagraph(
        measurer,
        description,
        Sticker(type.body, 28f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(bounds.left + 30f, bounds.top + 126f),
        bounds.width - 60f,
        lineHeight = 1.25f,
    )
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
                    drawRemixCard(save.remixBestScore, save.remixBest, measurer, type)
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
    bestScore: Int,
    bestWins: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.TerminalShadow, remixCard.topLeft + Offset(10f, 10f), remixCard.size, CornerRadius(26f))
    inkRect(remixCard.left, remixCard.top, remixCard.width, remixCard.height, Palette.RemixCard, 8f, radius = 26f)
    val heading = Sticker(type.body, 24f, Palette.GlitchCyan, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val muted =
        Sticker(type.body, 22f, Palette.RemixMuted, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawLeft(Labels.Remix.BEST_SCORE, heading, 760f, 196f, measurer)
    drawLeft(
        Labels.Remix.formatScore(bestScore),
        Sticker(type.display, 84f, Palette.KompyLime, outline = 0f, shadow = 0f),
        760f,
        254f,
        measurer,
    )
    drawLeft(Labels.Remix.bestRun(bestWins), muted, 760f, 306f, measurer)
    val found = Unlocks.remixCards.count { (needed, _) -> bestWins >= needed }
    drawLeft(Labels.Remix.cards(found, Unlocks.remixCards.size), heading, 760f, 362f, measurer)
    Unlocks.remixCards.indices.forEach { index ->
        val left = 760f + index * CARD_SLOT_STEP
        if (index < found) {
            drawRoundRect(
                Palette.TerminalShadow,
                Offset(left, 398f),
                Size(CARD_SLOT_WIDTH, CARD_SLOT_HEIGHT),
                CornerRadius(9f),
            )
            inkRect(left, 394f, CARD_SLOT_WIDTH, CARD_SLOT_HEIGHT, Palette.GlitchPink, 5f, radius = 9f)
        } else {
            inkRect(
                left,
                394f,
                CARD_SLOT_WIDTH,
                CARD_SLOT_HEIGHT,
                Palette.RemixCard,
                4f,
                radius = 9f,
                dashes = floatArrayOf(9f, 7f),
            )
        }
    }
    Unlocks.nextRemixCard(bestWins)?.let { needed ->
        drawLeft(
            Labels.Remix.nextCard(needed),
            muted.copy(fontSize = 20f),
            760f,
            492f,
            measurer,
        )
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
                    drawRemixScore(
                        summary.score,
                        save.remixBestScore,
                        summary.cleared,
                        summary.longestCombo,
                        measurer,
                        type,
                    )
                    val idle = if (reduceMotion) 0L else time
                    posed(Offset(640f, 620f + bob(idle, 6f, 700)), 0f, 0.9597f, 0.9597f, glitchLaughAnchor) {
                        drawGlitchLaughing(echoShift(idle))
                        drawLaughs(Offset(240f, 28f), measurer, type)
                    }
                    newCard?.let { number ->
                        (Cards.details[number] as? CardDetail.Item)?.let { drawNewRemixCard(it, measurer, type) }
                    }
                    if (newCard == Unlocks.remixCards.last().second) {
                        val line = Line(Speaker.Glitch, Script.REMIX_FINISH)
                        drawStoryBubble(
                            line,
                            line.text.length,
                            BubbleSpot(Offset(470f, 180f), 340f, 32f, TailSpot.None),
                            measurer,
                            type,
                        )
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
    wins: Int,
    longestCombo: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    val card = Rect(60f, 220f, 450f, 470f)
    rotate(-3f, card.center) {
        drawRoundRect(Palette.Ink, card.topLeft, card.size, CornerRadius(24f))
        drawRoundRect(Palette.GlitchPink, card.topLeft, card.size, CornerRadius(24f), style = Stroke(6f))
        val label =
            Sticker(type.body, 24f, Palette.GlitchCyan, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        drawLeft(Labels.Arcade.SCORE, label, card.left + 30f, card.top + 44f, measurer)
        drawLeft(
            Labels.Remix.formatScore(score),
            Sticker(type.display, 80f, Palette.KompyLime, outline = 0f, shadow = 0f),
            card.left + 30f,
            card.top + 114f,
            measurer,
        )
        drawLeft(
            Labels.Remix.best(best),
            label.copy(fontSize = 22f, fill = Palette.BitsyYellow),
            card.left + 30f,
            card.top + 174f,
            measurer,
        )
        drawLeft(
            Labels.Remix.summary(wins, longestCombo),
            label.copy(fontSize = 20f, fill = Palette.RemixMuted),
            card.left + 30f,
            card.bottom - 34f,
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
