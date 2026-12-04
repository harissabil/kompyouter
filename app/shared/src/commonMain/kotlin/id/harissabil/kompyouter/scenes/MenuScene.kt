package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.drawKompyIcon
import id.harissabil.kompyouter.core.kompydex.Kompydex
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.MenuCopy
import id.harissabil.kompyouter.input.arrowKeyFocus
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.FocusPointer
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerTile
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawLockedLook
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureParagraph
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.svgPath
import id.harissabil.kompyouter.theme.withStage

private const val BAR_HEIGHT = 72f
private const val GEAR_SIZE = 50f
private const val GEAR_TEETH = 8
private const val TILE_BORDER = 8f
private const val TILE_RADIUS = 22f
private const val TILE_SHADOW = 10f
private const val BUBBLE_LEFT = 138f
private const val BUBBLE_RIGHT = 1036f
private const val ROW_CENTER_Y = 646f
private const val REMIX_HINT_MILLIS = 1600L
private const val ARCADE_TEXT_WIDTH = 96f
private const val KOMPYDEX_TEXT_WIDTH = 86f

private val storyTile = Rect(36f, 104f, 636f, 574f).deflate(TILE_BORDER / 2)
private val partyTile = Rect(668f, 104f, 1244f, 322f).deflate(TILE_BORDER / 2)
private val arcadeTile = Rect(668f, 352f, 942f, 574f).deflate(TILE_BORDER / 2)
private val kompydexTile = Rect(970f, 352f, 1244f, 574f).deflate(TILE_BORDER / 2)
private val remixButton = Rect(1054f, 608f, 1244f, 684f).deflate(3f)

private val windowLines = svgPath("M168 100h74M168 126h74M168 152h74M168 178h74")
private val cityKompySmile = svgPath("M310 92 Q325 102 340 92")
private val phoneSmile = svgPath("M112 106 Q125 118 138 106")
private val playTriangle = svgPath("M60 36 L84 51 L60 66 Z")

@Composable
fun MenuScene(
    onStory: (Offset) -> Unit,
    onParty: (Offset) -> Unit,
    onArcade: (Offset) -> Unit,
    onRemix: (Offset) -> Unit,
    onKompydex: (Offset) -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(
        modifier,
    ) { viewport -> MenuSceneContent(viewport, onStory, onParty, onArcade, onRemix, onKompydex, onSettings, onBack) }
}

@Composable
private fun MenuSceneContent(
    viewport: Viewport,
    onStory: (Offset) -> Unit,
    onParty: (Offset) -> Unit,
    onArcade: (Offset) -> Unit,
    onRemix: (Offset) -> Unit,
    onKompydex: (Offset) -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val save by LocalGameSave.current.data
        .collectAsState()
    val remixOpen = save.kernelCleared
    val tip = remember(remixOpen) { (if (remixOpen) MenuCopy.openTips else MenuCopy.lockedRemixTips).random() }
    val storyFocus = remember { FocusRequester() }
    var timeMillis by remember { mutableLongStateOf(0L) }
    var remixHintAt by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(Unit) {
        storyFocus.requestFocus()
        val origin = withFrameMillis { it }
        while (true) withFrameMillis { timeMillis = it - origin }
    }
    val idleMillis = if (reduceMotion) 0L else timeMillis
    val kompydexTagline = MenuCopy.kompydexTagline(save.kompydex.size, Kompydex.cards.size)
    Box(
        Modifier
            .fillMaxSize()
            .backKey(onBack)
            .arrowKeyFocus(),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawBackdrop(viewport, idleMillis)
            withStage(viewport) {
                drawTitle(measurer, type, backChipBounds(viewport))
                drawBottomRow(measurer, type, tip, idleMillis)
            }
        }
        BackChip(backChipBounds(viewport), viewport, onBack)
        val gear = gearBounds(viewport)
        StickerTile(gear, gear.width / 2f, viewport, onClick = onSettings) { drawGear(gear.center) }
        MenuTile(storyTile, viewport, onClick = { onStory(storyTile.center) }, focusRequester = storyFocus) {
            drawStoryTile(measurer, type)
        }
        MenuTile(partyTile, viewport, onClick = { onParty(partyTile.center) }) {
            drawPartyTile(measurer, type)
        }
        MenuTile(arcadeTile, viewport, onClick = { onArcade(arcadeTile.center) }) {
            drawSmallTile(
                arcadeTile,
                Palette.BitsyYellow,
                Labels.Menu.ARCADE,
                52f,
                MenuCopy.ARCADE_TAGLINE,
                ARCADE_TEXT_WIDTH,
                measurer,
                type,
            )
            translate(786f, 438f) { drawArcadeScreen() }
        }
        MenuTile(kompydexTile, viewport, onClick = { onKompydex(kompydexTile.center) }) {
            drawSmallTile(
                kompydexTile,
                Palette.InterTeal,
                Labels.Menu.KOMPYDEX,
                48f,
                kompydexTagline,
                KOMPYDEX_TEXT_WIDTH,
                measurer,
                type,
            )
            translate(1082f, 432f) { drawCards() }
            if (save.newCards.isNotEmpty()) {
                inkCircle(
                    kompydexTile.right - 16f,
                    kompydexTile.top + 16f,
                    13f,
                    Palette.GlitchPink,
                    5f,
                )
            }
        }
        StickerTile(
            bounds = remixButton,
            radius = 17f,
            viewport = viewport,
            onClick = { if (remixOpen) onRemix(remixButton.center) else remixHintAt = timeMillis },
            locked = !remixOpen,
            pointer = FocusPointer.OnTile,
        ) {
            if (remixOpen) drawOpenRemixButton(measurer, type) else drawRemixButton(measurer, type)
        }
        Canvas(Modifier.fillMaxSize()) {
            val shownAt = remixHintAt
            if (shownAt != null &&
                timeMillis - shownAt < REMIX_HINT_MILLIS
            ) {
                withStage(viewport) { drawRemixHint(measurer, type) }
            }
        }
    }
}

@Composable
private fun MenuTile(
    bounds: Rect,
    viewport: Viewport,
    onClick: () -> Unit,
    locked: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() },
    content: DrawScope.() -> Unit,
) {
    StickerTile(
        bounds = bounds,
        radius = TILE_RADIUS,
        viewport = viewport,
        onClick = onClick,
        locked = locked,
        shadowShift = TILE_SHADOW,
        pointer = FocusPointer.OnTile,
        focusRequester = focusRequester,
    ) {
        val shape = Path().apply { addRoundRect(RoundRect(bounds, CornerRadius(TILE_RADIUS))) }
        clipPath(shape) { content() }
        drawRoundRect(Palette.Ink, bounds.topLeft, bounds.size, CornerRadius(TILE_RADIUS), style = Stroke(TILE_BORDER))
        if (locked) drawLockedLook(bounds, TILE_RADIUS)
    }
}

private fun DrawScope.drawBackdrop(
    viewport: Viewport,
    idleMillis: Long,
) {
    val screen = viewport.screen
    val drift = Motion.DOT_DRIFT_PER_SECOND * idleMillis / 1000f
    onStage(viewport) {
        drawRect(Palette.Sand, screen.topLeft, screen.size)
        drawDots(screen, 20f, 2.5f, Palette.SandDot, Offset(drift, drift / 2))
        drawRect(Palette.Ink, screen.topLeft, Size(screen.width, BAR_HEIGHT - screen.top))
    }
}

private fun gearBounds(viewport: Viewport): Rect {
    val right = viewport.safe.right - 28f
    return Rect(right - GEAR_SIZE, (BAR_HEIGHT - GEAR_SIZE) / 2f, right, (BAR_HEIGHT + GEAR_SIZE) / 2f)
}

private fun DrawScope.drawGear(center: Offset) {
    inkCircle(center.x, center.y, GEAR_SIZE / 2f - 2.5f, Palette.Cream, 5f)
    repeat(GEAR_TEETH) { tooth ->
        rotate(tooth * 360f / GEAR_TEETH, center) {
            drawRoundRect(Palette.Ink, Offset(center.x - 3.5f, center.y - 14f), Size(7f, 8f), CornerRadius(1.5f))
        }
    }
    drawCircle(Palette.Ink, 9f, center)
    drawCircle(Palette.Cream, 3.5f, center)
}

private fun DrawScope.drawTitle(
    measurer: TextMeasurer,
    type: GameType,
    chip: Rect,
) {
    val title = Sticker(type.display, 34f, Palette.Cream, outline = 0f, shadow = 0f)
    val size = measureSticker(measurer, Labels.Menu.TITLE, title)
    drawStickerFrom(measurer, Labels.Menu.TITLE, title, Offset(chip.right + 18f, chip.center.y - size.height / 2))
}

private fun DrawScope.drawStoryTile(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.PaxBlue, storyTile.topLeft, storyTile.size)
    rotate(45f, storyTile.center) {
        var x = storyTile.center.x - 500f
        while (x < storyTile.center.x + 500f) {
            drawRect(Palette.PaxBlueLight, Offset(x + 34f, storyTile.center.y - 500f), Size(34f, 1000f))
            x += 68f
        }
    }
    translate(44f, 266f) { drawCity() }
    drawStickerFrom(
        measurer,
        Labels.Menu.STORY,
        Sticker(type.display, 108f, Palette.Cream, outline = 16f, shadow = 9f),
        Offset(72f, 132f),
        rotationDegrees = -4f,
    )
    drawPill(
        measurer,
        MenuCopy.STORY_TAGLINE,
        Sticker(type.body, 22f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(78f, 266f),
        padding = Offset(16f, 8f),
        fill = Palette.GlitchPink,
        border = 5f,
        rotationDegrees = -4f,
    )
}

private fun DrawScope.drawCity() {
    drawRect(Palette.Board, Offset(-10f, 236f), Size(604f, 80f))
    drawRect(Palette.Ink, Offset(-10f, 232f), Size(604f, TILE_BORDER))
    drawLine(
        Palette.Copper,
        Offset(-10f, 262f),
        Offset(600f, 262f),
        strokeWidth = 8f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 18f)),
    )
    inkRect(40f, 120f, 96f, 120f, Palette.BitsyYellow, Ink.BOLD, radius = 10f)
    drawRoundRect(Palette.Ink, Offset(58f, 140f), Size(24f, 24f), CornerRadius(4f))
    drawRoundRect(Palette.Ink, Offset(94f, 140f), Size(24f, 24f), CornerRadius(4f))
    inkRect(150f, 70f, 110f, 170f, Palette.SchedOrange, Ink.BOLD, radius = 10f)
    inkLine(windowLines, 7f)
    inkRect(390f, 100f, 90f, 140f, Palette.GaryPurple, Ink.BOLD, radius = 10f)
    inkCircle(435f, 150f, 18f, Palette.Cream, 7f)
    inkRect(494f, 150f, 70f, 90f, Palette.InterTeal, Ink.BOLD, radius = 10f)
    inkRect(268f, 30f, 114f, 104f, Palette.Case, Ink.BOLD, radius = 20f)
    inkRect(282f, 44f, 86f, 64f, Palette.KompyLime, 7f, radius = 12f)
    inkOval(309f, 72f, 7f, 10f, Palette.Ink)
    inkOval(341f, 72f, 7f, 10f, Palette.Ink)
    inkLine(cityKompySmile, Ink.REGULAR)
    inkRect(305f, 134f, 40f, 106f, Palette.Case, Ink.BOLD)
}

private fun DrawScope.drawPartyTile(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.SchedOrange, partyTile.topLeft, partyTile.size)
    drawDots(partyTile, 24f, 4f, Palette.SchedOrangeLight, Offset(676f % 24f, 112f % 24f))
    drawStickerFrom(
        measurer,
        Labels.Menu.PARTY,
        Sticker(type.display, 78f, Palette.Cream, outline = 13f, shadow = 7f),
        Offset(702f, 130f),
    )
    drawPill(
        measurer,
        MenuCopy.PARTY_TAGLINE,
        Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(706f, 230f),
        padding = Offset(14f, 8f),
        fill = Palette.Ink,
        border = 0f,
    )
    translate(976f, 138f) { drawPhones() }
}

private fun DrawScope.drawPhones() {
    rotate(-12f, Offset(43f, 118f)) { inkRect(10f, 60f, 66f, 116f, Palette.Cream, 7f, radius = 14f) }
    inkRect(92f, 34f, 66f, 116f, Palette.KompyLime, 7f, radius = 14f)
    rotate(12f, Offset(205f, 118f)) { inkRect(172f, 60f, 66f, 116f, Palette.Cream, 7f, radius = 14f) }
    inkOval(114f, 84f, 6f, 9f, Palette.Ink)
    inkOval(136f, 84f, 6f, 9f, Palette.Ink)
    inkLine(phoneSmile, Ink.REGULAR)
}

private fun DrawScope.drawSmallTile(
    tile: Rect,
    fill: Color,
    name: String,
    nameSize: Float,
    tagline: String,
    taglineWidth: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(fill, tile.topLeft, tile.size)
    drawStickerFrom(
        measurer,
        name,
        Sticker(type.display, nameSize, Palette.Cream, outline = 11f, shadow = 6f),
        Offset(tile.left + 24f, tile.top + 20f),
    )
    drawParagraph(
        measurer,
        tagline,
        Sticker(type.body, 19f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(tile.left + 26f, tile.top + 88f),
        width = taglineWidth,
        lineHeight = 1.15f,
    )
}

private fun DrawScope.drawArcadeScreen() {
    drawRoundRect(Palette.Ink, Offset(18f, 14f), Size(104f, 92f), CornerRadius(12f))
    drawRoundRect(Palette.GlitchCyan, Offset(28f, 24f), Size(84f, 54f), CornerRadius(8f))
    drawPath(playTriangle, Palette.Cream)
    drawCircle(Palette.GlitchPink, 6f, Offset(44f, 92f))
    drawCircle(Palette.KompyLime, 6f, Offset(96f, 92f))
}

private fun DrawScope.drawCards() {
    rotate(-14f, Offset(55f, 76f)) { inkRect(20f, 30f, 70f, 92f, Palette.Cream, Ink.REGULAR, radius = 10f) }
    rotate(8f, Offset(97f, 66f)) {
        inkRect(62f, 20f, 70f, 92f, Palette.Cream, Ink.REGULAR, radius = 10f)
        inkRect(76f, 34f, 44f, 34f, Palette.GaryPurple, 5f, radius = 6f)
    }
}

private fun DrawScope.drawBottomRow(
    measurer: TextMeasurer,
    type: GameType,
    tip: String,
    idleMillis: Long,
) {
    val bob = bob(idleMillis, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS)
    drawKompyIcon(Offset(36f, ROW_CENTER_Y - 38f + bob), blink = idleMillis > 0 && blinking(idleMillis, seed = 2))
    val text = Sticker(type.body, 24f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val maxTextWidth = BUBBLE_RIGHT - BUBBLE_LEFT - 44f - 12f
    val textSize = measureParagraph(measurer, tip, text, maxTextWidth, lineHeight = 1.2f)
    val bubble = Size(textSize.width + 44f + 12f, textSize.height + 20f + 12f)
    val top = ROW_CENTER_Y - bubble.height / 2
    inkRect(BUBBLE_LEFT + 3f, top + 3f, bubble.width - 6f, bubble.height - 6f, Palette.Cream, Ink.REGULAR, radius = 19f)
    drawParagraph(measurer, tip, text, Offset(BUBBLE_LEFT + 28f, top + 16f), maxTextWidth, lineHeight = 1.2f)
}

private fun DrawScope.drawRemixButton(
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(
        remixButton.left,
        remixButton.top,
        remixButton.width,
        remixButton.height,
        Palette.SandDot,
        Ink.REGULAR,
        radius = 17f,
        dashes = floatArrayOf(14f, 10f),
    )
    val mark = Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f)
    val label = Sticker(type.body, 20f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val markSize = measureSticker(measurer, Labels.Menu.REMIX_LOCKED_MARK, mark)
    val labelSize = measureSticker(measurer, Labels.Menu.REMIX, label)
    val left = remixButton.center.x - (markSize.width + 10f + labelSize.width) / 2
    drawSticker(measurer, Labels.Menu.REMIX_LOCKED_MARK, mark, Offset(left + markSize.width / 2, remixButton.center.y))
    drawSticker(
        measurer,
        Labels.Menu.REMIX,
        label,
        Offset(left + markSize.width + 10f + labelSize.width / 2, remixButton.center.y + 2f),
    )
}

private fun DrawScope.drawOpenRemixButton(
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(
        remixButton.left,
        remixButton.top,
        remixButton.width,
        remixButton.height,
        Palette.GlitchPink,
        Ink.REGULAR,
        radius = 17f,
    )
    val label = Sticker(type.display, 34f, Palette.Cream, outline = 8f, shadow = 0f)
    drawSticker(
        measurer,
        Labels.Menu.REMIX,
        label.copy(fill = Palette.GlitchCyan),
        remixButton.center + Offset(-3f, 2f),
    )
    drawSticker(measurer, Labels.Menu.REMIX, label, remixButton.center)
}

private fun DrawScope.drawRemixHint(
    measurer: TextMeasurer,
    type: GameType,
) {
    val text = Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val size = measureSticker(measurer, MenuCopy.REMIX_LOCKED_TAGLINE, text)
    drawPill(
        measurer,
        MenuCopy.REMIX_LOCKED_TAGLINE,
        text,
        Offset(remixButton.right - size.width - 28f, remixButton.top - size.height - 30f),
        padding = Offset(14f, 8f),
        fill = Palette.Ink,
        border = 0f,
    )
}

private fun DrawScope.drawPill(
    measurer: TextMeasurer,
    text: String,
    sticker: Sticker,
    topLeft: Offset,
    padding: Offset,
    fill: Color,
    border: Float,
    rotationDegrees: Float = 0f,
) {
    val textSize = measureSticker(measurer, text, sticker)
    val size = Size(textSize.width + (padding.x + border) * 2, textSize.height + (padding.y + border) * 2)
    val center = topLeft + Offset(size.width / 2, size.height / 2)
    rotate(rotationDegrees, center) {
        inkRect(
            topLeft.x + border / 2,
            topLeft.y + border / 2,
            size.width - border,
            size.height - border,
            fill,
            border,
            radius = size.height / 2,
        )
        drawSticker(measurer, text, sticker, center)
    }
}
