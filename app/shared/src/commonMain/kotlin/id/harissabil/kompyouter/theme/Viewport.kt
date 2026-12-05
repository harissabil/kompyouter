package id.harissabil.kompyouter.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import id.harissabil.kompyouter.art.drawYouCursor
import id.harissabil.kompyouter.input.hiddenSystemCursor
import id.harissabil.kompyouter.input.mouseTracking

const val STAGE_WIDTH = 1280f
const val STAGE_HEIGHT = 720f
val LandscapeStage = Size(STAGE_WIDTH, STAGE_HEIGHT)

data class Viewport(
    val scale: Float,
    val offset: Offset,
    val screen: Rect,
    val safe: Rect,
)

fun stageScale(
    size: Size,
    stage: Size = LandscapeStage,
): Float = minOf(size.width / stage.width, size.height / stage.height)

fun viewport(
    size: Size,
    cutout: WindowInsets,
    density: Density,
    direction: LayoutDirection,
    stage: Size = LandscapeStage,
): Viewport {
    val scale = stageScale(size, stage)
    val offset = Offset((size.width - stage.width * scale) / 2, (size.height - stage.height * scale) / 2)
    val screen =
        Rect(
            -offset.x / scale,
            -offset.y / scale,
            (size.width - offset.x) / scale,
            (size.height - offset.y) / scale,
        )
    val safe =
        Rect(
            left = screen.left + cutout.getLeft(density, direction) / scale,
            top = screen.top + cutout.getTop(density) / scale,
            right = screen.right - cutout.getRight(density, direction) / scale,
            bottom = screen.bottom - cutout.getBottom(density) / scale,
        )
    return Viewport(scale, offset, screen, safe)
}

val LocalStageMouse = compositionLocalOf<Offset?> { null }

@Composable
fun StageBox(
    modifier: Modifier = Modifier,
    stage: Size = LandscapeStage,
    content: @Composable (Viewport) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val size = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val viewport =
            viewport(size, WindowInsets.displayCutout, LocalDensity.current, LocalLayoutDirection.current, stage)
        var mouse by remember { mutableStateOf<Offset?>(null) }
        Box(
            Modifier
                .fillMaxSize()
                .hiddenSystemCursor()
                .mouseTracking(viewport) { mouse = it }
                .drawWithContent {
                    drawContent()
                    mouse?.let { at -> withStage(viewport) { drawYouCursor(at) } }
                },
        ) {
            CompositionLocalProvider(LocalStageMouse provides mouse) { content(viewport) }
        }
    }
}

fun DrawScope.onStage(
    viewport: Viewport,
    draw: DrawScope.() -> Unit,
) {
    drawRect(Palette.Ink)
    withStage(viewport, draw)
}

fun DrawScope.withStage(
    viewport: Viewport,
    draw: DrawScope.() -> Unit,
) {
    withTransform({
        translate(viewport.offset.x, viewport.offset.y)
        scale(viewport.scale, viewport.scale, Offset.Zero)
    }) { draw() }
}

fun Rect.anchor(stagePoint: Offset): Offset =
    Offset(
        x = if (stagePoint.x < STAGE_WIDTH / 2) left + stagePoint.x else right - (STAGE_WIDTH - stagePoint.x),
        y = if (stagePoint.y < STAGE_HEIGHT / 2) top + stagePoint.y else bottom - (STAGE_HEIGHT - stagePoint.y),
    )
