package com.example.watchpet.presentation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.watchpet.R
import com.example.watchpet.data.TileColorEvents
import com.example.watchpet.data.TileColorRepository
import com.example.watchpet.presentation.theme.WatchPetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)
        setContent {
            WatchPetTheme {
                LiveColorScreen()
            }
        }
    }
}

@Composable
fun LiveColorScreen() {
    val context = LocalContext.current
    var colorArgb by remember {
        mutableIntStateOf(TileColorRepository(context).getColorArgb())
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (ctx == null) return
                colorArgb = TileColorRepository(ctx).getColorArgb()
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(TileColorEvents.ACTION_COLOR_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(colorArgb)),
        contentAlignment = Alignment.Center,
    ) {
        TimeText()
        Text(
            text = stringResource(R.string.watch_live_color_hint),
            textAlign = TextAlign.Center,
            color = Color.White,
            style = MaterialTheme.typography.caption1,
        )
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WatchPetTheme {
        LiveColorScreen()
    }
}
