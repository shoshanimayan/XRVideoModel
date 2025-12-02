package com.example.xrvideomodel.ui.components

import android.content.ContentResolver
import android.net.Uri
import android.view.Display
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.xr.runtime.math.Vector3

import com.example.xrvideomodel.R
import kotlinx.coroutines.launch

data class Model(val name: String, val scale: Float, val offset: Vector3, val startingRotation: Vector3, val minTime: Float, val maxTime: Float)
@Composable
fun VideoPlayer(packageName: String,modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var videoReady by remember { mutableStateOf(false) };

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    val videoUri = "android.resource://${packageName}/${R.raw.caulkgun}"
    val mediaItem = MediaItem.fromUri(videoUri)
    val models: List<Model> = listOf(
        Model("blue_electrical_tape.glb",.15f, Vector3(500f,0f,100f), Vector3.Zero,18f,29f),
        Model("box_cutter.glb",3f, Vector3(500f,0f,100f), Vector3.Zero,29f,47f),
        Model("caulking_gun_with_glue.glb",0.75f, Vector3(500f,0f,175f), Vector3(90f,0f,0f),47f,95f),

        );



    suspend fun prepareExo(){
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
    }


    LaunchedEffect(mediaItem) {

        val task1 = launch{prepareExo()}

    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release();
        }
    }

    fun setVideoReady()
    {
        videoReady=true;
    }


    Column(modifier=modifier
    ) {
        if(videoReady) {
            MediaView(exoPlayer);
        }
        else
        {
            CircularProgressIndicator(
                    modifier = modifier.fillMaxSize().wrapContentSize(Alignment.Center).width(200.dp).height(200.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )





        }
        VolumeManager(exoPlayer,models,modifier,::setVideoReady);
    }


}

@Composable
fun MediaView(vid: ExoPlayer?)
{
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply{player = vid}
        }
        , modifier = Modifier.fillMaxSize()

    )
}

