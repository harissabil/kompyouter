package id.harissabil.kompyouter.scenes

import id.harissabil.kompyouter.core.game.District
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MapState(
    val selected: District,
    val corruptedTapped: Boolean,
)

class MapHolder(
    firstOpen: District,
) {
    private val mutableState = MutableStateFlow(MapState(firstOpen, corruptedTapped = false))
    val state: StateFlow<MapState> = mutableState.asStateFlow()

    fun onSelect(district: District) {
        mutableState.update { MapState(district, corruptedTapped = false) }
    }

    fun onCorruptedTap() {
        mutableState.update { it.copy(corruptedTapped = true) }
    }
}
