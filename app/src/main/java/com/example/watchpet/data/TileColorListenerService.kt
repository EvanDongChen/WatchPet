package com.example.watchpet.data

import com.example.watchpet.shared.TileColorContract
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TileColorListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        try {
            for (event in dataEvents) {
                if (event.type != DataEvent.TYPE_CHANGED) continue
                val path = event.dataItem.uri.path ?: continue
                if (path != TileColorContract.PATH) continue

                val color = DataMapItem.fromDataItem(event.dataItem).dataMap.getInt(
                    TileColorContract.KEY_COLOR,
                    TileColorContract.DEFAULT_COLOR_ARGB,
                )
                TileColorUpdater.applyColorAndRefreshTile(this, color)
            }
        } finally {
            dataEvents.release()
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path != TileColorContract.MESSAGE_PATH) return
        if (messageEvent.data.size < 4) return

        val color = ByteBuffer.wrap(messageEvent.data)
            .order(ByteOrder.LITTLE_ENDIAN)
            .int
        TileColorUpdater.applyColorAndRefreshTile(this, color)
    }
}
