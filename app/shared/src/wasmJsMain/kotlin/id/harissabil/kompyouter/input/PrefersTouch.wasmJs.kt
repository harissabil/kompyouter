@file:OptIn(ExperimentalWasmJsInterop::class)

package id.harissabil.kompyouter.input

private fun coarsePointer(): Boolean = js("window.matchMedia('(pointer: coarse)').matches")

actual val prefersTouch: Boolean = coarsePointer()
