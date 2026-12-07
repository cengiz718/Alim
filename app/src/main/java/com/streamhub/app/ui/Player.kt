package com.streamhub.app.ui

import android.graphics.Color as AndroidColor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.streamhub.app.data.Item

@Composable
fun PlayerScreen(item: Item, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // Düşük RAM için küçük tampon (3 sn min, 15 sn max).
    val exo = remember(item.url) {
        ExoPlayer.Builder(context)
            .setLoadControl(
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(3_000, 15_000, 1_000, 2_000)
                    .build()
            )
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(item.url))
                prepare()
                playWhenReady = true
            }
    }
    DisposableEffect(exo) { onDispose { exo.release() } }
    BackHandler(onBack = onBack)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx -> PlayerView(ctx).apply { player = exo; useController = true; setBackgroundColor(AndroidColor.BLACK) } },
            modifier = Modifier.fillMaxSize()
        )
        Text(item.title, color = Color.White, modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
    }
}
