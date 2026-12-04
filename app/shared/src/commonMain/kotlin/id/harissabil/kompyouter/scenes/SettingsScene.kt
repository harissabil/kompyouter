package id.harissabil.kompyouter.scenes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.progress.Settings
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.LocalFullscreen
import id.harissabil.kompyouter.input.canVibrate
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.LocalInputMode
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.pressable
import id.harissabil.kompyouter.theme.rememberPressFeedback
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.stageBounds
import id.harissabil.kompyouter.theme.withStage

private const val PANEL_LEFT = 180f
private const val PANEL_RIGHT = 1020f
private const val PANEL_TOP = 118f
private const val ROW_LEFT = 222f
private const val ROW_RIGHT = 978f
private const val FIRST_ROW_Y = 196f
private const val ROW_STEP = 76f
private const val SLIDER_LEFT = 598f
private const val SLIDER_HEIGHT = 30f
private const val KNOB_RADIUS = 24f
private const val TOGGLE_WIDTH = 96f
private const val TOGGLE_HEIGHT = 52f
private const val KEY_STEP = 0.1f
private const val KOMPY_SCALE = 0.72f
private val KOMPY_SPOT = Offset(1150f, 690f)
private val dialog = Rect(334f, 174f, 946f, 546f)
private val keepBounds = Rect(372f, 386f, 546f, 446f)
private val eraseBounds = Rect(762f, 386f, 906f, 446f)

private sealed interface SettingRow {
    val label: String

    data class Volume(
        override val label: String,
        val value: (Settings) -> Float,
        val change: (Settings, Float) -> Settings,
        val sample: SoundId?,
    ) : SettingRow

    data class Toggle(
        override val label: String,
        val on: (Settings) -> Boolean,
        val flip: (Settings) -> Settings,
    ) : SettingRow

    data object Fullscreen : SettingRow {
        override val label: String = Labels.Settings.FULLSCREEN
    }
}

private fun settingRows(fullscreen: Boolean): List<SettingRow> =
    listOfNotNull(
        SettingRow.Volume(Labels.Settings.MUSIC, {
            it.musicVolume
        }, { settings, value -> settings.copy(musicVolume = value) }, null),
        SettingRow.Volume(
            Labels.Settings.EFFECTS,
            { it.effectsVolume },
            { settings, value -> settings.copy(effectsVolume = value) },
            SoundId.GameWin,
        ),
        SettingRow
            .Toggle(Labels.Settings.VIBRATION, {
                it.vibration
            }, { it.copy(vibration = !it.vibration) })
            .takeIf { canVibrate },
        SettingRow.Toggle(
            Labels.Settings.REDUCE_MOTION,
            { it.reduceMotion },
            { it.copy(reduceMotion = !it.reduceMotion) },
        ),
        SettingRow.Fullscreen.takeIf { fullscreen },
    )

private fun rowY(index: Int): Float = FIRST_ROW_Y + index * ROW_STEP

@Composable
fun SettingsScene(
    onBack: () -> Unit,
    onCredits: () -> Unit,
    onErased: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> SettingsContent(viewport, onBack, Extras(onCredits, onErased)) }
}

@Composable
fun SettingsOverPause(
    viewport: Viewport,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val drop = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) { drop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 900f)) }
    Box(
        modifier.fillMaxSize().graphicsLayer {
            translationY = -(1f - drop.value) * viewport.screen.height * viewport.scale
        },
    ) { SettingsContent(viewport, onBack, extras = null) }
}

private class Extras(
    val onCredits: () -> Unit,
    val onErased: () -> Unit,
)

@Composable
private fun SettingsContent(
    viewport: Viewport,
    onBack: () -> Unit,
    extras: Extras?,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val gameSave = LocalGameSave.current
    val save by gameSave.data.collectAsState()
    val sounds = LocalSoundPlayer.current
    val fullscreen = LocalFullscreen.current
    val rows = settingRows(fullscreen != null)
    var confirming by remember { mutableStateOf(false) }
    val time by rememberSceneMillis()
    val idle = if (rememberReduceMotion()) 0L else time
    val kompySpot = KOMPY_SPOT + Offset(0f, bob(idle, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS))
    val drift = Motion.DOT_DRIFT_PER_SECOND * idle / 1000f
    val lastRowBottom = rowY(rows.lastIndex) + ROW_STEP / 2f
    val buttonsY = lastRowBottom + 54f
    val panelBottom = if (extras != null) buttonsY + 72f else lastRowBottom + 30f
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstFocus.requestFocus() }
    BackPress { if (confirming) confirming = false else onBack() }
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            onStage(viewport) {
                drawRect(Palette.Sand, viewport.screen.topLeft, viewport.screen.size)
                drawDots(viewport.screen, 22f, 3f, Palette.SandDot, Offset(drift, drift / 2))
                val chip = backChipBounds(viewport)
                val title = Sticker(type.display, 64f, Palette.Cream, outline = 13f, shadow = 7f)
                val titleWidth = measureSticker(measurer, Labels.Settings.TITLE, title).width
                drawSticker(
                    measurer,
                    Labels.Settings.TITLE,
                    title,
                    Offset(chip.right + 18f + titleWidth / 2f, chip.center.y),
                )
                drawRoundRect(
                    Palette.Ink,
                    Offset(PANEL_LEFT + 10f, PANEL_TOP + 10f),
                    Size(
                        PANEL_RIGHT - PANEL_LEFT,
                        panelBottom - PANEL_TOP,
                    ),
                    CornerRadius(26f),
                )
                inkRect(
                    PANEL_LEFT,
                    PANEL_TOP,
                    PANEL_RIGHT - PANEL_LEFT,
                    panelBottom - PANEL_TOP,
                    Palette.Cream,
                    8f,
                    radius = 26f,
                )
                val label = Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f)
                rows.forEachIndexed { index, row ->
                    val y = rowY(index)
                    drawSticker(
                        measurer,
                        row.label,
                        label,
                        Offset(ROW_LEFT + measureSticker(measurer, row.label, label).width / 2f, y),
                    )
                    drawLine(
                        Palette.DashRule,
                        Offset(ROW_LEFT, y + ROW_STEP / 2f),
                        Offset(ROW_RIGHT, y + ROW_STEP / 2f),
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                    )
                }
                drawKompyAt(kompySpot, KompyFace.Happy)
            }
        }
        BackChip(backChipBounds(viewport), viewport, onBack = { if (confirming) confirming = false else onBack() })
        rows.forEachIndexed { index, row ->
            val y = rowY(index)
            val focus = if (index == 0) firstFocus else remember { FocusRequester() }
            when (row) {
                is SettingRow.Volume -> {
                    VolumeSlider(
                        track = Rect(SLIDER_LEFT, y - SLIDER_HEIGHT / 2f, ROW_RIGHT, y + SLIDER_HEIGHT / 2f),
                        value = row.value(save.settings),
                        viewport = viewport,
                        focusRequester = focus,
                        onChange = { value -> gameSave.update { it.copy(settings = row.change(it.settings, value)) } },
                        onRelease = { row.sample?.let(sounds::play) ?: sounds.playJingle(1f) },
                    )
                }

                is SettingRow.Toggle -> {
                    ToggleSwitch(toggleBounds(y), row.on(save.settings), viewport, focus) {
                        gameSave.update { it.copy(settings = row.flip(it.settings)) }
                    }
                }

                SettingRow.Fullscreen -> {
                    fullscreen?.let { switch ->
                        ToggleSwitch(toggleBounds(y), switch.on, viewport, focus) { switch.set(!switch.on) }
                    }
                }
            }
        }
        if (extras != null) {
            StickerButton(
                label = Labels.Settings.CREDITS,
                labelSticker = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.Cream,
                bounds = Rect(ROW_LEFT, buttonsY - 29f, ROW_LEFT + 164f, buttonsY + 29f),
                viewport = viewport,
                onClick = extras.onCredits,
            )
            ResetButton(Rect(ROW_RIGHT - 241f, buttonsY - 29f, ROW_RIGHT, buttonsY + 29f), viewport, measurer, type) {
                confirming =
                    true
            }
        }
        if (confirming && extras != null) {
            ResetDialog(viewport, kompySpot, measurer, type, onKeep = { confirming = false }) {
                confirming = false
                gameSave.update { it.erased() }
                extras.onErased()
            }
        }
    }
}

private fun toggleBounds(y: Float): Rect =
    Rect(
        ROW_RIGHT - TOGGLE_WIDTH,
        y - TOGGLE_HEIGHT / 2f,
        ROW_RIGHT,
        y + TOGGLE_HEIGHT / 2f,
    )

private fun DrawScope.drawKompyAt(
    bottomCenter: Offset,
    face: KompyFace,
) = posed(bottomCenter, 0f, KOMPY_SCALE, KOMPY_SCALE, Offset(150f, 282f)) { drawKompyFront(face) }

@Composable
private fun VolumeSlider(
    track: Rect,
    value: Float,
    viewport: Viewport,
    focusRequester: FocusRequester,
    onChange: (Float) -> Unit,
    onRelease: () -> Unit,
) {
    val hit = Rect(track.left - KNOB_RADIUS, track.top - 20f, track.right + KNOB_RADIUS, track.bottom + 20f)
    var focused by remember { mutableStateOf(false) }
    val keyboard = LocalInputMode.current.keyboard

    fun valueAt(x: Float): Float = ((x / viewport.scale + hit.left - track.left) / track.width).coerceIn(0f, 1f)
    Canvas(
        Modifier
            .stageBounds(viewport, hit)
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .onKeyEvent { event ->
                val step =
                    when (event.key) {
                        Key.DirectionLeft -> -KEY_STEP
                        Key.DirectionRight -> KEY_STEP
                        else -> return@onKeyEvent false
                    }
                if (event.type == KeyEventType.KeyDown) {
                    onChange((value + step).coerceIn(0f, 1f))
                    onRelease()
                }
                true
            }.pointerInput(viewport) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    onChange(valueAt(down.position.x))
                    while (true) {
                        val change = awaitPointerEvent().changes.first()
                        if (!change.pressed) break
                        onChange(valueAt(change.position.x))
                        change.consume()
                    }
                    onRelease()
                }
            },
    ) {
        scale(viewport.scale, Offset.Zero) {
            translate(-hit.left, -hit.top) {
                val radius = CornerRadius(track.height / 2f)
                drawRoundRect(Palette.Case, track.topLeft, track.size, radius)
                drawRoundRect(Palette.KompyLime, track.topLeft, Size(track.width * value, track.height), radius)
                drawRoundRect(Palette.Ink, track.topLeft, track.size, radius, style = Stroke(5f))
                val knob = Offset(track.left + track.width * value, track.center.y)
                drawCircle(Palette.Ink, KNOB_RADIUS, knob + Offset(0f, 4f))
                inkCircle(knob.x, knob.y, KNOB_RADIUS, Palette.BitsyYellow, 6f)
                if (focused && keyboard) drawCircle(Palette.BitsyYellow, KNOB_RADIUS + 10f, knob, style = Stroke(5f))
            }
        }
    }
}

@Composable
private fun ToggleSwitch(
    bounds: Rect,
    on: Boolean,
    viewport: Viewport,
    focusRequester: FocusRequester,
    onFlip: () -> Unit,
) {
    val feedback = rememberPressFeedback()
    var focused by remember { mutableStateOf(false) }
    val keyboard = LocalInputMode.current.keyboard
    val hit = bounds.inflate(8f)
    Canvas(
        Modifier
            .stageBounds(viewport, hit)
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused }
            .pressable(feedback, onFlip),
    ) {
        scale(viewport.scale, Offset.Zero) {
            translate(-hit.left, -hit.top) {
                inkRect(
                    bounds.left,
                    bounds.top,
                    bounds.width,
                    bounds.height,
                    if (on) Palette.KompyLime else Palette.Case,
                    6f,
                    radius =
                        bounds.height / 2f,
                )
                val knobX = if (on) bounds.right - 26f else bounds.left + 26f
                inkCircle(knobX, bounds.center.y, 16f, Palette.White, 5f)
                if (focused && keyboard) {
                    drawRoundRect(
                        Palette.BitsyYellow,
                        bounds.topLeft - Offset(6f, 6f),
                        Size(
                            bounds.width + 12f,
                            bounds.height + 12f,
                        ),
                        CornerRadius(32f),
                        style = Stroke(5f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResetButton(
    bounds: Rect,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    onClick: () -> Unit,
) {
    val feedback = rememberPressFeedback()
    Canvas(Modifier.stageBounds(viewport, bounds).pressable(feedback, onClick)) {
        scale(viewport.scale, Offset.Zero) {
            translate(-bounds.left, -bounds.top) {
                val radius = CornerRadius(bounds.height / 2f)
                drawRoundRect(Palette.White, bounds.topLeft, bounds.size, radius)
                drawRoundRect(Palette.ResetPink, bounds.topLeft, bounds.size, radius, style = Stroke(6f))
                drawSticker(
                    measurer,
                    Labels.Settings.RESET,
                    Sticker(type.display, 28f, Palette.ResetPink, outline = 0f, shadow = 0f),
                    bounds.center,
                )
            }
        }
    }
}

@Composable
private fun ResetDialog(
    viewport: Viewport,
    kompySpot: Offset,
    measurer: TextMeasurer,
    type: GameType,
    onKeep: () -> Unit,
    onErase: () -> Unit,
) {
    val keepFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { keepFocus.requestFocus() }
    Box(Modifier.fillMaxSize().pressable(rememberPressFeedback(), onKeep)) {
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) {
                drawRect(Palette.Ink, viewport.screen.topLeft, viewport.screen.size, alpha = 0.55f)
                drawKompyAt(kompySpot, KompyFace.Shocked)
                drawRoundRect(Palette.Ink, dialog.topLeft + Offset(10f, 12f), dialog.size, CornerRadius(26f))
                inkRect(dialog.left, dialog.top, dialog.width, dialog.height, Palette.Cream, 8f, radius = 26f)
                val title = Sticker(type.display, 52f, Palette.Ink, outline = 0f, shadow = 0f)
                drawSticker(
                    measurer,
                    Labels.Settings.REALLY,
                    title,
                    Offset(
                        dialog.left + 38f + measureSticker(measurer, Labels.Settings.REALLY, title).width / 2f,
                        dialog.top + 66f,
                    ),
                )
                drawParagraph(
                    measurer,
                    Labels.Settings.RESET_WARNING,
                    Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                    Offset(dialog.left + 38f, dialog.top + 102f),
                    dialog.width - 76f,
                    lineHeight = 1.25f,
                )
            }
        }
        StickerButton(
            label = Labels.Settings.KEEP,
            labelSticker = Sticker(type.display, 32f, Palette.Ink, outline = 0f, shadow = 0f),
            fill = Palette.KompyLime,
            bounds = keepBounds,
            viewport = viewport,
            onClick = onKeep,
            primary = true,
            focusRequester = keepFocus,
        )
        StickerButton(
            label = Labels.Settings.ERASE,
            labelSticker = Sticker(type.display, 32f, Palette.Cream, outline = 0f, shadow = 0f),
            fill = Palette.GlitchPink,
            bounds = eraseBounds,
            viewport = viewport,
            onClick = onErase,
        )
    }
}
