package com.example.watchpet.data

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.wear.tiles.TileService
import com.example.watchpet.tile.MainTileService

object TileColorUpdater {
    private val mainHandler = Handler(Looper.getMainLooper())

    fun applyColorAndRefreshTile(context: Context, colorArgb: Int) {
        TileColorRepository(context).saveColor(colorArgb)
        context.applicationContext.sendBroadcast(
            Intent(TileColorEvents.ACTION_COLOR_CHANGED).setPackage(context.packageName)
        )
        scheduleTileRefresh(context.applicationContext)
    }

    private fun scheduleTileRefresh(context: Context) {
        // getUpdater() must be called on the main thread — create it inside each lambda
        // so it's never accessed from the WearableListenerService background thread.
        // Multiple attempts cover Wear OS throttling the first requestUpdate() call.
        val delaysMs = longArrayOf(0L, 200L, 500L, 1_000L)
        for (delay in delaysMs) {
            mainHandler.postDelayed({
                TileService.getUpdater(context).requestUpdate(MainTileService::class.java)
            }, delay)
        }
    }
}
