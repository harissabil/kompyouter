package id.harissabil.kompyouter.core.game

data class ScenePoint(
    val x: Float,
    val y: Float,
)

sealed interface Gesture {
    data class Tap(
        val at: ScenePoint,
    ) : Gesture

    data class Swipe(
        val from: ScenePoint,
        val to: ScenePoint,
    ) : Gesture {
        val dx: Float
            get() = to.x - from.x

        val dy: Float
            get() = to.y - from.y
    }
}
