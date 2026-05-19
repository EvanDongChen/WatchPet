package com.example.watchpet.data

import android.content.Context
import android.net.Uri
import com.example.watchpet.shared.TileColorContract
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await

object TileColorSync {
    suspend fun syncFromDataLayer(context: Context) {
        val uri = Uri.Builder()
            .scheme(PutDataRequest.WEAR_URI_SCHEME)
            .path(TileColorContract.PATH)
            .build()

        val items = Wearable.getDataClient(context).getDataItems(uri).await()
        try {
            for (item in items) {
                val color = DataMapItem.fromDataItem(item).dataMap.getInt(
                    TileColorContract.KEY_COLOR,
                    TileColorContract.DEFAULT_COLOR_ARGB,
                )
                TileColorRepository(context).saveColor(color)
            }
        } finally {
            items.release()
        }
    }
}
