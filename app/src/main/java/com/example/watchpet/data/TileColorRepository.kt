package com.example.watchpet.data

import android.content.Context
import com.example.watchpet.shared.TileColorContract

class TileColorRepository(context: Context) {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getColorArgb(): Int =
        prefs.getInt(KEY_COLOR, TileColorContract.DEFAULT_COLOR_ARGB)

    fun saveColor(colorArgb: Int) {
        prefs.edit().putInt(KEY_COLOR, colorArgb).commit()
    }

    companion object {
        private const val PREFS_NAME = "tile_color"
        private const val KEY_COLOR = "color_argb"
    }
}
