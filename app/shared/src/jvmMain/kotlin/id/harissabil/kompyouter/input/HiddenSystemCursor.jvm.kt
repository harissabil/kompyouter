package id.harissabil.kompyouter.input

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import java.awt.Point
import java.awt.Toolkit
import java.awt.image.BufferedImage

private val blankCursor =
    PointerIcon(
        Toolkit.getDefaultToolkit().createCustomCursor(
            BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB),
            Point(0, 0),
            "blank",
        ),
    )

@Composable
actual fun Modifier.hiddenSystemCursor(): Modifier = pointerHoverIcon(blankCursor, overrideDescendants = true)
