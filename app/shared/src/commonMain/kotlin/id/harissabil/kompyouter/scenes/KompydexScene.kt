package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.GLITCH_PEEK_WIDTH
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.art.drawKompyIcon
import id.harissabil.kompyouter.art.drawYouArrow
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.kompydex.Kompydex
import id.harissabil.kompyouter.core.kompydex.KompydexTab
import id.harissabil.kompyouter.core.progress.SaveData
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.arrowKeyFocus
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.youCursor
import id.harissabil.kompyouter.kompydex.drawDiagram
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerTile
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawRichParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import id.harissabil.kompyouter.theme.measureParagraph
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.svgPath
import id.harissabil.kompyouter.theme.withStage
import kotlin.math.PI
import kotlin.math.sin

private val listPanel = Rect(40f, 120f, 725f, 680f)
private val detailPanel = Rect(775f, 120f, 1240f, 680f)
private val detailArt = Rect(845f, 203f, 1170f, 318f)
private const val PANEL_RADIUS = 28f
private const val TAB_TOP = 140f
private const val TAB_HEIGHT = 36f
private const val TAB_GAP = 9f
private const val TILE_WIDTH = 150f
private const val TILE_HEIGHT = 136f
private const val TILE_LEFT = 60f
private const val TILE_TOP = 196f
private const val TILE_STEP_X = 166f
private const val TILE_STEP_Y = 154f
private const val TILE_COLUMNS = 4
private const val TILE_RADIUS = 16f
private const val TEXT_LEFT = 802f
private const val TEXT_WIDTH = 412f
private const val ART_SIZE = 90f
private const val SELECTION_GAP = 9f
private const val SELECTION_STROKE = 6f
private const val NEW_WOBBLE_MILLIS = 1_600f
private const val DETAIL_POP_MILLIS = 220L

private fun detailPop(millis: Long): Float {
    if (millis !in 0 until DETAIL_POP_MILLIS) return 1f
    val t = millis.toFloat() / DETAIL_POP_MILLIS
    return 0.96f + 0.04f * t + 0.03f * sin(t * PI.toFloat())
}

private const val BODY_TOP = 336f

@Composable
fun KompydexScene(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> KompydexContent(viewport, onBack) }
}

@Composable
private fun KompydexContent(
    viewport: Viewport,
    onBack: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val gameSave = LocalGameSave.current
    val save by gameSave.data.collectAsState()
    val holder = remember { KompydexHolder() }
    val state by holder.state.collectAsState()
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val idle = if (reduceMotion) 0L else time
    var openedAt by remember { mutableLongStateOf(Long.MIN_VALUE) }
    val open = { card: Int ->
        holder.onCard(card)
        openedAt = time
        if (card in save.newCards) gameSave.update { it.openCard(card) }
    }
    Box(
        Modifier
            .fillMaxSize()
            .backKey(onBack)
            .arrowKeyFocus()
            .youCursor(viewport),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) {
                drawRect(Palette.InterTeal, viewport.screen.topLeft, viewport.screen.size)
                val drift = Motion.DOT_DRIFT_PER_SECOND * idle / 1000f
                drawDots(viewport.screen, 22f, 2.5f, Palette.RowHighlight, Offset(drift, drift / 2))
                drawHeader(viewport, save, measurer, type)
                drawPanel(listPanel, Palette.Paper)
                val pop = if (reduceMotion) 1f else detailPop(time - openedAt)
                scale(pop, detailPanel.center) { drawDetail(state, save, measurer, type) }
            }
        }
        BackChip(backChipBounds(viewport), viewport, onBack)
        tabBounds.forEach { (tab, bounds) ->
            val selected = tab == state.tab
            StickerTile(bounds = bounds, radius = 12f, viewport = viewport, onClick = { holder.onTab(tab) }) {
                drawTab(tab, bounds, selected, measurer, type)
            }
        }
        state.tab.cards.forEachIndexed { index, card ->
            val bounds = tileBounds(index)
            StickerTile(bounds = bounds, radius = TILE_RADIUS, viewport = viewport, onClick = { open(card) }) {
                drawTile(card, state.tab, bounds, save, idle, measurer, type)
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) {
                val ring = tileBounds(state.tab.cards.indexOf(state.card)).inflate(SELECTION_GAP)
                drawRoundRect(
                    Palette.GlitchPink,
                    ring.topLeft,
                    ring.size,
                    CornerRadius(TILE_RADIUS + SELECTION_GAP),
                    style = inkStroke(SELECTION_STROKE),
                )
            }
        }
    }
}

private fun tileBounds(index: Int): Rect {
    val left = TILE_LEFT + (index % TILE_COLUMNS) * TILE_STEP_X
    val top = TILE_TOP + (index / TILE_COLUMNS) * TILE_STEP_Y
    return Rect(left, top, left + TILE_WIDTH, top + TILE_HEIGHT)
}

private fun tabSticker(type: GameType) =
    Sticker(type.body, 20f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)

private val tabWidths = listOf(74f, 44f, 90f, 86f, 62f, 58f, 66f, 70f)

private val tabBounds: List<Pair<KompydexTab, Rect>> =
    KompydexTab.entries.zip(tabWidths.runningFold(60f) { left, width -> left + width + TAB_GAP }).map { (tab, left) ->
        tab to Rect(left, TAB_TOP, left + tabWidths[tab.ordinal], TAB_TOP + TAB_HEIGHT)
    }

private fun tabFill(tab: KompydexTab): Color =
    when (tab) {
        KompydexTab.Silicon -> Palette.BitsyYellow
        KompydexTab.Os -> Palette.SchedOrange
        KompydexTab.Network -> Palette.PaxBlue
        KompydexTab.Memory -> Palette.GaryPurple
        KompydexTab.Code -> Palette.InterTeal
        KompydexTab.Cast -> Palette.Case
        KompydexTab.Story -> Palette.KompyLime
        KompydexTab.Remix -> Palette.GlitchPink
    }

private fun textOn(tab: KompydexTab): Color =
    when (tab) {
        KompydexTab.Silicon, KompydexTab.Cast, KompydexTab.Story, KompydexTab.Code -> Palette.Ink
        KompydexTab.Os, KompydexTab.Network, KompydexTab.Memory, KompydexTab.Remix -> Palette.Cream
    }

private fun DrawScope.drawPanel(
    bounds: Rect,
    fill: Color,
) {
    drawRoundRect(Palette.Ink, bounds.topLeft + Offset(0f, 14f), bounds.size, CornerRadius(PANEL_RADIUS))
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, fill, 9f, radius = PANEL_RADIUS)
}

private fun DrawScope.drawHeader(
    viewport: Viewport,
    save: SaveData,
    measurer: TextMeasurer,
    type: GameType,
) {
    val chip = backChipBounds(viewport)
    val left = chip.right + 18f
    val centerY = chip.center.y
    val title = Sticker(type.display, 50f, Palette.Cream, outline = 12f, shadow = 6f)
    val titleWidth = measureSticker(measurer, Labels.Menu.KOMPYDEX, title).width
    drawSticker(measurer, Labels.Menu.KOMPYDEX, title, Offset(left + titleWidth / 2f, centerY))
    val count = Labels.Kompydex.found(save.kompydex.size, Kompydex.cards.size)
    val pill = Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val pillWidth = measureSticker(measurer, count, pill).width + 32f
    val pillLeft = left + titleWidth + 22f
    drawRoundRect(Palette.Ink, Offset(pillLeft, centerY - 18f), Size(pillWidth, 36f), CornerRadius(18f))
    drawSticker(measurer, count, pill, Offset(pillLeft + pillWidth / 2f, centerY))
}

private fun DrawScope.drawTab(
    tab: KompydexTab,
    bounds: Rect,
    selected: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val lift = if (selected) -4f else 0f
    inkRect(
        bounds.left,
        bounds.top + lift,
        bounds.width,
        bounds.height,
        tabFill(tab),
        if (selected) 6f else 4f,
        radius = 12f,
    )
    drawSticker(
        measurer,
        Labels.Kompydex.tab(tab),
        tabSticker(type).copy(fill = textOn(tab)),
        bounds.center + Offset(0f, lift),
    )
}

private fun DrawScope.drawTile(
    card: Int,
    tab: KompydexTab,
    bounds: Rect,
    save: SaveData,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    if (card !in save.kompydex) {
        inkRect(
            bounds.left,
            bounds.top,
            bounds.width,
            bounds.height,
            Palette.Case,
            6f,
            radius = TILE_RADIUS,
            dashes = floatArrayOf(12f, 9f),
        )
        drawSticker(
            measurer,
            Labels.Art.QUESTION,
            Sticker(type.display, 56f, Palette.TraceDead, outline = 0f, shadow = 0f),
            bounds.center,
        )
        return
    }
    val detail = Cards.detail(card, save)
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, tabFill(tab), 7f, radius = TILE_RADIUS)
    drawCardArt(
        detail,
        tab,
        Rect(bounds.left + 16f, bounds.top + 14f, bounds.right - 16f, bounds.top + 96f),
        small = true,
        measurer,
        type,
    )
    val name = Sticker(type.body, 18f, textOn(tab), outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val width = measureSticker(measurer, detail.title, name).width
    val fitted = name.copy(fontSize = name.fontSize * minOf(1f, (TILE_WIDTH - 16f) / width))
    drawSticker(measurer, detail.title, fitted, Offset(bounds.center.x, bounds.bottom - 22f))
    if (card in save.newCards) {
        val wobble = if (idle == 0L) 0f else sin(idle / NEW_WOBBLE_MILLIS * 2f * PI.toFloat()) * 3f
        rotate(8f + wobble, Offset(bounds.right - 20f, bounds.top + 2f)) {
            val tag = Rect(bounds.right - 62f, bounds.top - 14f, bounds.right + 18f, bounds.top + 18f)
            inkRect(tag.left, tag.top, tag.width, tag.height, Palette.GlitchPink, 5f, radius = 16f)
            drawSticker(
                measurer,
                Labels.Kompydex.NEW,
                Sticker(type.display, 20f, Palette.Cream, outline = 0f, shadow = 0f),
                tag.center,
            )
        }
    }
}

private fun hostFor(tab: KompydexTab): Host? = tab.district?.let(::hostOf)

private fun DrawScope.drawCardArt(
    detail: CardDetail,
    tab: KompydexTab,
    box: Rect,
    small: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    if (detail is CardDetail.Concept) {
        drawDiagram(detail.diagram, box, measurer, type)
        return
    }
    val fit = minOf(box.width, box.height) / ART_SIZE * if (small) 1f else 0.9f
    translate(box.center.x, box.center.y) {
        scale(fit, Offset.Zero) {
            val host = hostFor(tab)
            when {
                detail.number == 33 || detail.number == 53 -> {
                    drawKompyIcon(Offset(-42f, -36f), blink = false)
                }

                detail.number == 34 -> {
                    drawYouArrow(Offset(-22f, -40f), 80f, tiltDegrees = -10f)
                }

                host != null && detail !is CardDetail.Item -> {
                    drawHostBadge(host, Offset.Zero, measurer, type)
                }

                detail is CardDetail.Item && host != null -> {
                    drawFragment(Palette.Cream)
                }

                detail.number == 52 -> {
                    drawFragment(Palette.KompyLime)
                }

                detail.number == 54 -> {
                    drawClockFace(measurer, type)
                }

                else -> {
                    scale(0.45f, Offset.Zero) {
                        drawGlitchPeeking(
                            Offset(
                                -GLITCH_PEEK_WIDTH / 2f,
                                -GLITCH_PEEK_HEIGHT / 2f,
                            ),
                            Offset.Zero,
                        )
                    }
                }
            }
            if (detail is CardDetail.Boss && host != null) {
                val tag = Rect(-34f, 22f, 34f, 46f)
                inkRect(tag.left, tag.top, tag.width, tag.height, Palette.GlitchPink, 4f, radius = 8f)
                drawSticker(
                    measurer,
                    Labels.Stage.BOSS_TAG,
                    Sticker(type.display, 18f, Palette.Cream, outline = 0f, shadow = 0f),
                    tag.center,
                )
            }
        }
    }
}

private val fragmentShape = svgPath("M-30 -20 L6 -34 L34 -8 L22 30 L-18 34 L-36 6 Z")

private fun DrawScope.drawFragment(fill: Color) {
    inkPath(fragmentShape, fill, Ink.REGULAR)
}

private fun DrawScope.drawClockFace(
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(-52f, -28f, 104f, 56f, Palette.Ink, 5f, radius = 10f)
    drawSticker(
        measurer,
        Labels.Art.CLOCK,
        Sticker(type.terminal, 40f, Palette.KompyLime, outline = 0f, shadow = 0f),
        Offset.Zero,
    )
}

private fun DrawScope.drawDetail(
    state: KompydexState,
    save: SaveData,
    measurer: TextMeasurer,
    type: GameType,
) {
    val tab = state.tab
    drawPanel(detailPanel, tabFill(tab))
    val ink = textOn(tab)
    val unlocked = state.card in save.kompydex
    val detail = Cards.detail(state.card, save)
    val titleText = if (unlocked) detail.title else Labels.Art.QUESTION
    val title = Sticker(type.display, 48f, Palette.Cream, outline = 10f, shadow = 0f)
    val titleWidth = measureSticker(measurer, titleText, title).width
    val fitted = title.copy(fontSize = title.fontSize * minOf(1f, TEXT_WIDTH / titleWidth))
    val fittedWidth = minOf(titleWidth, TEXT_WIDTH)
    drawSticker(measurer, titleText, fitted, Offset(TEXT_LEFT + fittedWidth / 2f, 168f))
    val reached = tab.district?.let { it in save.hostsMet } ?: false
    if (!unlocked) {
        val foundIn = (detail as? CardDetail.Concept)?.foundIn
        if (reached && foundIn != null) drawFoundIn(foundIn, ink, measurer, type)
        return
    }
    drawCardArt(detail, tab, detailArt, small = false, measurer, type)
    val body = Sticker(type.body, 22f, ink, outline = 0f, shadow = 0f, weight = FontWeight.Bold)
    val (text, boxText) =
        when (detail) {
            is CardDetail.Concept -> detail.explanation to detail.inRealLife
            is CardDetail.Character -> detail.bio to detail.fact
            is CardDetail.Boss -> detail.line to detail.quote
            is CardDetail.Item -> detail.text to null
        }
    val textTop = if (detail is CardDetail.Character) drawPart(detail.part, measurer, type) else BODY_TOP
    val textSize = drawRichParagraph(measurer, text, body, Offset(TEXT_LEFT, textTop), TEXT_WIDTH, lineHeight = 1.3f)
    if (boxText != null) {
        val label = if (detail is CardDetail.Concept) Labels.Kompydex.IN_REAL_LIFE else null
        drawFactBox(label, boxText, textTop + textSize.height + 16f, measurer, type)
    }
    if (detail is CardDetail.Concept) drawFoundIn(detail.foundIn, ink, measurer, type)
}

private fun DrawScope.drawPart(
    part: String,
    measurer: TextMeasurer,
    type: GameType,
): Float {
    val sticker = Sticker(type.body, 18f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val width = measureSticker(measurer, part, sticker).width + 28f
    drawRoundRect(Palette.Ink, Offset(TEXT_LEFT, BODY_TOP), Size(width, 32f), CornerRadius(16f))
    drawSticker(measurer, part, sticker, Offset(TEXT_LEFT + width / 2f, BODY_TOP + 16f))
    return BODY_TOP + 46f
}

private fun DrawScope.drawFactBox(
    label: String?,
    text: String,
    top: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val labelSticker =
        Sticker(type.body, 17f, Palette.KompyLime, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val body = Sticker(type.body, 17f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.Medium)
    val textTop = if (label != null) 38f else 16f
    val textSize = measureParagraph(measurer, text, body, TEXT_WIDTH - 32f, lineHeight = 1.3f)
    val box = Rect(TEXT_LEFT, top, TEXT_LEFT + TEXT_WIDTH, top + textTop + textSize.height + 16f)
    drawRoundRect(Palette.Ink, box.topLeft, box.size, CornerRadius(16f))
    if (label != null) {
        val width = measureSticker(measurer, label, labelSticker).width
        drawSticker(measurer, label, labelSticker, Offset(box.left + 16f + width / 2f, box.top + 22f))
    }
    drawRichParagraph(
        measurer,
        text,
        body,
        Offset(box.left + 16f, box.top + textTop),
        TEXT_WIDTH - 32f,
        lineHeight = 1.3f,
    )
}

private fun DrawScope.drawFoundIn(
    place: String,
    ink: Color,
    measurer: TextMeasurer,
    type: GameType,
) {
    val text = Labels.Kompydex.foundIn(place)
    val sticker = Sticker(type.body, 17f, ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val width = measureSticker(measurer, text, sticker).width
    drawSticker(measurer, text, sticker, Offset(TEXT_LEFT + width / 2f, 646f))
}
