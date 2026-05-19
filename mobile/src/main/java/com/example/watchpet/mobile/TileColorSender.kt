package com.example.watchpet.mobile

import android.content.Context
import com.example.watchpet.shared.TileColorContract
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await
import java.nio.ByteBuffer
import java.nio.ByteOrder

object TileColorSender {
    suspend fun sendColor(context: Context, colorArgb: Int): Result<Unit> = runCatching {
        val request = PutDataMapRequest.create(TileColorContract.PATH).apply {
            dataMap.putInt(TileColorContract.KEY_COLOR, colorArgb)
            dataMap.putLong("updated_at", System.currentTimeMillis())
        }.asPutDataRequest().setUrgent()

        Wearable.getDataClient(context).putDataItem(request).await()

        // Message wakes the watch immediately; Data Layer alone can lag until the tile reloads.
        runCatching {
            val payload = ByteBuffer.allocate(4)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(colorArgb)
                .array()
            val messageClient = Wearable.getMessageClient(context)
            val nodes = Wearable.getNodeClient(context).connectedNodes.await()
            for (node in nodes) {
                messageClient.sendMessage(node.id, TileColorContract.MESSAGE_PATH, payload).await()
            }
        }
    }
}
