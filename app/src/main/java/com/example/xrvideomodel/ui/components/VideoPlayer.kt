package com.example.xrvideomodel.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.xr.runtime.math.Vector3

data class Model(
    val name: String,
    val scale: Float,
    val offset: Vector3,
    val startingRotation: Vector3,
    val minTime: Float,
    val maxTime: Float
)

@Composable
fun VideoPlayer(
    exoPlayer: ExoPlayer,
    modifier: Modifier = Modifier
) {
    var videoReady by remember { mutableStateOf(false) }
    val models: List<Model> = remember {
        listOf(
            Model("blue_electrical_tape.glb", 0.15f, Vector3(500f, 0f, 100f), Vector3.Zero, 18f, 29f),
            Model("box_cutter.glb", 3f, Vector3(500f, 0f, 100f), Vector3.Zero, 29f, 47f),
            Model("caulking_gun_with_glue.glb", 0.75f, Vector3(500f, 0f, 175f), Vector3(90f, 0f, 0f), 47f, 95f)
        )
    }

    Column(modifier = modifier) {
        if (videoReady) {
            MediaView(vid = exoPlayer)
        } else {
            CircularProgressIndicator(
                modifier = modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
                    .width(200.dp)
                    .height(200.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
        VolumeManager(
            exoplayer = exoPlayer,
            models = models,
            modifier = modifier,
            onReady = { videoReady = true }
        )
    }
}

@Composable
fun MediaView(vid: ExoPlayer?) {
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = vid
            }
        },
        update = { playerView ->
            playerView.player = vid
        },
        modifier = Modifier.fillMaxSize()
    )
}