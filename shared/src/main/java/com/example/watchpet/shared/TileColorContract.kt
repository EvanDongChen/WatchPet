package com.example.watchpet.shared

object TileColorContract {
    const val PATH = "/tile_color"
    /** Immediate push to the watch so the visible tile can refresh without swiping away. */
    const val MESSAGE_PATH = "/tile_color/update"
    const val KEY_COLOR = "color_argb"

    const val DEFAULT_COLOR_ARGB = 0xFF6750A4.toInt()

    val presetColors: List<Int> = listOf(
        0xFFE53935.toInt(),
        0xFFFF6F00.toInt(),
        0xFFFDD835.toInt(),
        0xFF43A047.toInt(),
        0xFF1E88E5.toInt(),
        0xFF6750A4.toInt(),
        0xFFEC407A.toInt(),
        0xFF26A69A.toInt(),
    )
}
