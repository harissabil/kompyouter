package id.harissabil.kompyouter.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import kompyouter.app.shared.generated.resources.Res
import kompyouter.app.shared.generated.resources.baloo_2
import kompyouter.app.shared.generated.resources.eb_garamond_italic
import kompyouter.app.shared.generated.resources.lilita_one
import kompyouter.app.shared.generated.resources.vt323
import org.jetbrains.compose.resources.Font

@Immutable
data class GameType(
    val display: FontFamily,
    val body: FontFamily,
    val terminal: FontFamily,
    val storybook: FontFamily,
)

val LocalGameType = staticCompositionLocalOf<GameType> { error("GameType is provided by KompyouterTheme") }

@Composable
fun KompyouterTheme(content: @Composable () -> Unit) {
    val type =
        GameType(
            display = FontFamily(Font(Res.font.lilita_one)),
            body = FontFamily(baloo(FontWeight.Medium), baloo(FontWeight.SemiBold), baloo(FontWeight.ExtraBold)),
            terminal = FontFamily(Font(Res.font.vt323)),
            storybook = FontFamily(Font(Res.font.eb_garamond_italic)),
        )
    CompositionLocalProvider(LocalGameType provides type, content = content)
}

@Composable
private fun baloo(weight: FontWeight) =
    Font(
        resource = Res.font.baloo_2,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )
