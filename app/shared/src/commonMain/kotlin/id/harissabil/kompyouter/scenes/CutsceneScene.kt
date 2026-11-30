package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Panel
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.youCursor
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.PressFeedback
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.pressable
import id.harissabil.kompyouter.theme.rememberPressFeedback
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.stageBounds

private val nextBounds = Rect(1110f, 650f, 1244f, 704f)
private val skipBounds = Rect(980f, 654f, 1090f, 700f)
private const val GAP = 24f
private const val PANEL_PADDING = 16f
private const val SPEECH_SIZE = 22f
private const val WIDE_PANEL = 900f
private const val MIN_ART_SCALE = 0.72f
private const val MAX_PER_ROW = 3
private const val EDGE = 24f
private const val PANELS_BOTTOM = 632f

@Composable
fun CutsceneScene(
    panels: List<Panel>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> CutsceneContent(viewport, panels, onDone) }
}

@Composable
private fun CutsceneContent(
    viewport: Viewport,
    panels: List<Panel>,
    onDone: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val sounds = LocalSoundPlayer.current
    val time by rememberSceneMillis()
    var shown by remember { mutableIntStateOf(0) }
    var shownAt by remember { mutableLongStateOf(0L) }
    val nextFocus = remember { FocusRequester() }
    val panelPress = rememberPressFeedback()
    LaunchedEffect(Unit) { nextFocus.requestFocus() }
    LaunchedEffect(shown) { sounds.play(SoundId.StoryBlip) }
    val next = {
        if (shown < panels.lastIndex) {
            shown += 1
            shownAt = time
        } else {
            onDone()
        }
    }
    Box(Modifier.fillMaxSize().backKey(onDone).youCursor(viewport)) {
        Canvas(Modifier.fillMaxSize()) {
            onStage(viewport) {
                drawRect(Palette.Ink, viewport.screen.topLeft, viewport.screen.size)
                val slots = panelSlots(panels)
                panels.take(shown + 1).forEachIndexed { index, panel ->
                    val age = if (index == shown) time - shownAt else Long.MAX_VALUE / 4
                    drawComicPanel(
                        panel,
                        slots[index],
                        if (index == shown) panelPress else null,
                        age,
                        if (reduceMotion) 0L else time,
                        reduceMotion,
                        measurer,
                        type,
                    )
                }
            }
        }
        Box(
            Modifier
                .stageBounds(
                    viewport,
                    Rect(EDGE, EDGE, STAGE_WIDTH - EDGE, PANELS_BOTTOM),
                ).pressable(panelPress, next),
        )
        StickerButton(
            label = Labels.Story.SKIP,
            labelSticker =
                Sticker(
                    type.body,
                    20f,
                    Palette.Cream,
                    outline = 0f,
                    shadow = 0f,
                    weight = FontWeight.ExtraBold,
                ),
            fill = Palette.Ink,
            bounds = skipBounds,
            viewport = viewport,
            onClick = onDone,
        )
        StickerButton(
            label = Labels.Story.NEXT,
            labelSticker = Sticker(type.display, 30f, Palette.White, outline = 0f, shadow = 0f),
            fill = Palette.GlitchPink,
            bounds = nextBounds,
            viewport = viewport,
            onClick = next,
            primary = true,
            focusRequester = nextFocus,
        )
    }
}

private fun panelSlots(panels: List<Panel>): List<Rect> {
    val rows = mutableListOf<MutableList<Int>>()
    panels.forEachIndexed { index, panel ->
        val wide = panel.lines.size > 1
        val last = rows.lastOrNull()
        val joinable = last != null && !wide && panels[last.first()].lines.size == 1 && last.size < MAX_PER_ROW
        if (joinable) last.add(index) else rows.add(mutableListOf(index))
    }
    val rowHeight = (PANELS_BOTTOM - EDGE - GAP * (rows.size - 1)) / rows.size
    val slots = arrayOfNulls<Rect>(panels.size)
    rows.forEachIndexed { row, members ->
        val top = EDGE + row * (rowHeight + GAP)
        val width = (STAGE_WIDTH - EDGE * 2 - GAP * (members.size - 1)) / members.size
        members.forEachIndexed { column, index ->
            val left = EDGE + column * (width + GAP)
            slots[index] = Rect(left, top, left + width, top + rowHeight)
        }
    }
    return slots.filterNotNull()
}

private fun DrawScope.drawComicPanel(
    panel: Panel,
    slot: Rect,
    press: PressFeedback?,
    age: Long,
    idle: Long,
    reduceMotion: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val pop = if (reduceMotion) 1f else 0.6f + 0.4f * spring(age, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS)
    val sideBySide = panel.lines.size == 2 && slot.width > WIDE_PANEL
    val bubbleWidth = if (sideBySide) (slot.width - 60f) / 2 else slot.width - 60f
    val sizes = panel.lines.map { measureSpeech(it, bubbleWidth, measurer, type, SPEECH_SIZE) }
    val speechHeight =
        if (sideBySide) {
            sizes.maxOf { it.height }
        } else {
            sizes.sumOf { it.height.toDouble() }.toFloat() +
                GAP / 2 * (sizes.size - 1)
        }
    val artTop = PANEL_PADDING + speechHeight + GAP
    val fit = maxOf((slot.height - artTop) / slot.height, MIN_ART_SCALE)
    val squashX = press?.scaleX ?: 1f
    val squashY = press?.scaleY ?: 1f
    scale(pop * squashX, pop * squashY, slot.center) {
        val shape = Path().apply { addRoundRect(RoundRect(slot, CornerRadius(14f))) }
        clipPath(shape) {
            drawRect(panelBackground(panel.art), slot.topLeft, slot.size)
            translate(slot.left, slot.bottom - slot.height * fit) {
                scale(fit, Offset.Zero) { drawPanelArt(panel.art, Size(slot.width / fit, slot.height), idle) }
            }
        }
        var top = slot.top + PANEL_PADDING
        panel.lines.forEachIndexed { index, line ->
            val at =
                if (sideBySide) {
                    Offset(slot.left + 20f + index * (bubbleWidth + 20f), slot.top + PANEL_PADDING)
                } else {
                    Offset(slot.left + 20f, top)
                }
            drawSpeech(line, at, bubbleWidth, Tail.Down, measurer, type, SPEECH_SIZE)
            top += sizes[index].height + GAP / 2
        }
    }
}
