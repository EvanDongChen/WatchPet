package com.example.watchpet.tile

import android.content.Context
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.StateBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.expression.dynamicDataMapOf
import androidx.wear.protolayout.expression.mapTo
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.tooling.preview.Preview
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.watchpet.R
import com.example.watchpet.data.TileColorRepository
import com.example.watchpet.data.TileColorSync
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.tiles.SuspendingTileService

/** Re-fetch tile content while it is on screen (Wear OS may still batch updates). */
/** Tile freshness — set low so it stays current if re-opened, but color changes arrive via push not polling. */
private const val FRESHNESS_INTERVAL_MS = 0L

@OptIn(ExperimentalHorologistApi::class)
class MainTileService : SuspendingTileService() {

    override suspend fun resourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ) = resources(requestParams, this)

    override suspend fun tileRequest(
        requestParams: RequestBuilders.TileRequest
    ): TileBuilders.Tile {
        // Color is already in SharedPreferences from onMessageReceived / onDataChanged —
        // no need to re-fetch from the Data Layer on every render.
        return tile(requestParams, this)
    }
}

private fun tileColorState(context: Context): StateBuilders.State {
    val colorArgb = TileColorRepository(context).getColorArgb()
    return StateBuilders.State.Builder()
        .setStateMap(
            dynamicDataMapOf(
                TileColorKeys.tileColor mapTo colorArgb,
            )
        )
        .build()
}

private fun resourcesVersion(context: Context): String =
    TileColorRepository(context).getColorArgb().toUInt().toString()

private fun resources(
    requestParams: RequestBuilders.ResourcesRequest,
    context: Context,
): ResourceBuilders.Resources {
    return ResourceBuilders.Resources.Builder()
        .setVersion(resourcesVersion(context))
        .build()
}

private fun tile(
    requestParams: RequestBuilders.TileRequest,
    context: Context,
): TileBuilders.Tile {
    val version = resourcesVersion(context)
    val state = tileColorState(context)
    val singleTileTimeline = TimelineBuilders.Timeline.Builder()
        .addTimelineEntry(
            TimelineBuilders.TimelineEntry.Builder()
                .setLayout(
                    LayoutElementBuilders.Layout.Builder()
                        .setRoot(tileLayout(context))
                        .build()
                )
                .build()
        )
        .build()

    return TileBuilders.Tile.Builder()
        .setResourcesVersion(version)
        .setFreshnessIntervalMillis(FRESHNESS_INTERVAL_MS)
        .setState(state)
        .setTileTimeline(singleTileTimeline)
        .build()
}

private fun tileLayout(context: Context): LayoutElementBuilders.LayoutElement {
    val colorArgb = TileColorRepository(context).getColorArgb()

    return LayoutElementBuilders.Box.Builder()
        .setWidth(DimensionBuilders.expand())
        .setHeight(DimensionBuilders.expand())
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setBackground(
                    ModifiersBuilders.Background.Builder()
                        .setColor(argb(colorArgb))
                        .build()
                )
                .build()
        )
        .addContent(
            Text.Builder(context, context.getString(R.string.tile_label))
                .setColor(argb(0xFFFFFFFF.toInt()))
                .setTypography(Typography.TYPOGRAPHY_TITLE3)
                .build()
        )
        .build()
}

@Preview(device = WearDevices.SMALL_ROUND)
@Preview(device = WearDevices.LARGE_ROUND)
fun tilePreview(context: Context) = TilePreviewData({ resources(it, context) }) {
    tile(it, context)
}
