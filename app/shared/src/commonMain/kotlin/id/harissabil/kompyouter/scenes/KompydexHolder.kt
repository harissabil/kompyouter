package id.harissabil.kompyouter.scenes

import id.harissabil.kompyouter.core.kompydex.KompydexTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class KompydexState(
    val tab: KompydexTab,
    val card: Int,
)

class KompydexHolder {
    private val mutableState = MutableStateFlow(KompydexState(KompydexTab.Silicon, KompydexTab.Silicon.cards.first()))
    val state: StateFlow<KompydexState> = mutableState.asStateFlow()

    fun onTab(tab: KompydexTab) {
        mutableState.update { KompydexState(tab, tab.cards.first()) }
    }

    fun onCard(card: Int) {
        mutableState.update { it.copy(card = card) }
    }
}
