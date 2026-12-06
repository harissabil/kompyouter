package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.daily.DailyBugs
import id.harissabil.kompyouter.core.daily.DailyGame
import id.harissabil.kompyouter.core.daily.DailyPlan
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.lang.Bug
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker

data class DailyBonus(
    val name: String,
    val bug: Bug,
)

fun dailyBonus(today: DailyToday): DailyBonus? =
    today.bonus?.let { wire -> DailyBugs.bug(wire.plant)?.let { DailyBonus(wire.name, it) } }

fun bonusPlan(plan: DailyPlan): DailyPlan =
    plan.copy(
        games =
            listOf(
                DailyGame(MicrogameId.FindTheBug, District.CodeLibrary, plan.day, plan.games.last().tempo, Level.Two),
            ),
    )

fun DrawScope.drawBonusCredit(
    bonus: DailyBonus,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSticker(
        measurer,
        Labels.Daily.bugBy(bonus.name),
        Sticker(type.body, 24f, Palette.Cream, outline = 6f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(PortraitStage.width / 2f, 34f),
    )
}
