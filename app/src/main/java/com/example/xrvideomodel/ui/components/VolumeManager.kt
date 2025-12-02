package com.example.xrvideomodel.ui.components

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.media3.exoplayer.ExoPlayer
import androidx.xr.compose.spatial.Subspace
import com.example.xrvideomodel.ui.Volume.DisplayVolume
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player

@Composable
fun VolumeManager(exoplayer: ExoPlayer?, models: List<Model>, modifier: Modifier=Modifier, onReady: ()->Unit)
{
    var ready by remember { mutableStateOf(BooleanArray(models.size) { false } )}

    var currentTime by remember {mutableStateOf(-1L)}



    suspend fun timerFunc()
    {
        exoplayer?.addListener(object: Player.Listener{
            override fun onPlaybackStateChanged(playbackState: Int) {

                    currentTime= exoplayer.contentPosition/1000

            }


        })
        while(true)
        {
            if(exoplayer!=null)
            {
                currentTime= exoplayer.contentPosition/1000
                Log.d(exoplayer.currentPosition.toString(),"time current");
            }
            delay(10)
        }
    }

    suspend fun readyCheck()
    {
        while (true)
        {
            if(ready.all{it == true})
            {
                onReady()
                break;
            }
            delay(10);
        }
    }

    LaunchedEffect(exoplayer) {
        val task1 = launch{readyCheck()};
        val task2 = launch{timerFunc()};
    }

    Subspace {
        models.forEachIndexed { index, value ->
            Log.d((value.startingRotation).toString(),"$index ${index}");

            DisplayVolume(value.name,value.scale,  value.offset,value.startingRotation,!(value.minTime<=currentTime && value.maxTime>currentTime),{ ready[index]=true; })
        }
    }

    //list of assets and sizes and positions and their time codes

    //creating display volumes and only show the ones with the appropriate time codes

}