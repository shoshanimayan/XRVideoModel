package com.example.xrvideomodel.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.xrvideomodel.ui.Volume.DisplayVolume
import kotlinx.coroutines.delay

@Composable
fun VolumeManager(
    exoplayer: ExoPlayer?,
    models: List<Model>,
    modifier: Modifier = Modifier,
    onReady: () -> Unit
) {
    val ready = remember(models.size) {
        mutableStateListOf<Boolean>().apply {
            repeat(models.size) { add(false) }
        }
    }
    var currentTime by remember { mutableLongStateOf(0L) }

    DisposableEffect(exoplayer) {
        val player = exoplayer
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (player != null) {
                    currentTime = player.contentPosition / 1000L
                }
            }
        }
        player?.addListener(listener)
        onDispose {
            player?.removeListener(listener)
        }
    }

    LaunchedEffect(exoplayer, models.size) {
        var notifiedReady = models.isEmpty()
        if (notifiedReady) {
            onReady()
        }

        while (true) {
            if (exoplayer != null) {
                currentTime = exoplayer.contentPosition / 1000L
            }
            if (!notifiedReady && ready.isNotEmpty() && ready.all { it }) {
                notifiedReady = true
                onReady()
            }
            delay(50L)
        }
    }

    models.forEachIndexed { index, value ->
        val isVisible = currentTime >= value.minTime && currentTime < value.maxTime
        DisplayVolume(
            modelName = value.name,
            scale = value.scale,
            offset = value.offset,
            startRotation = value.startingRotation,
            hidden = !isVisible,
            onReady = {
                if (index < ready.size) {
                    ready[index] = true
                }
            }
        )
    }
}