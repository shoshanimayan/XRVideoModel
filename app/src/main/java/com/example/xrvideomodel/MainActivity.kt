package com.example.xrvideomodel

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.xr.compose.platform.LocalSession
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.spatial.Orbiter
import androidx.xr.compose.spatial.OrbiterPosition
import androidx.xr.compose.spatial.Subspace
import androidx.xr.compose.subspace.SpatialPanel
import androidx.xr.compose.subspace.layout.SpatialRoundedCornerShape
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.height
import androidx.xr.compose.subspace.layout.movable
import androidx.xr.compose.subspace.layout.resizable
import androidx.xr.compose.subspace.layout.width
import androidx.xr.scenecore.scene
import com.example.xrvideomodel.ui.components.VideoPlayer
import com.example.xrvideomodel.ui.theme.XRVideoModelTheme

class MainActivity : ComponentActivity() {

    @SuppressLint("RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            XRVideoModelTheme {
                val context = LocalContext.current
                val session = LocalSession.current
                val isSpatialUiEnabled = LocalSpatialCapabilities.current.isSpatialUiEnabled

                val exoPlayer = remember(context) {
                    ExoPlayer.Builder(context).build()
                }
                val videoUri = remember(packageName) {
                    "android.resource://$packageName/${R.raw.caulkgun}"
                }
                val mediaItem = remember(videoUri) {
                    MediaItem.fromUri(videoUri)
                }

                LaunchedEffect(isSpatialUiEnabled, exoPlayer, mediaItem) {
                    if (isSpatialUiEnabled) {
                        if (exoPlayer.currentMediaItem == null) {
                            exoPlayer.setMediaItem(mediaItem)
                            exoPlayer.prepare()
                        }
                        exoPlayer.playWhenReady = true
                        exoPlayer.play()
                    } else {
                        exoPlayer.playWhenReady = false
                        exoPlayer.pause()
                        exoPlayer.stop()
                    }
                }

                DisposableEffect(exoPlayer) {
                    onDispose {
                        exoPlayer.playWhenReady = false
                        exoPlayer.pause()
                        exoPlayer.stop()
                        exoPlayer.release()
                    }
                }

                if (isSpatialUiEnabled) {
                    Subspace {
                        MySpatialContent(
                            onRequestHomeSpaceMode = {
                                exoPlayer.playWhenReady = false
                                exoPlayer.pause()
                                exoPlayer.stop()
                                session?.scene?.requestHomeSpace()
                            },
                            exoPlayer = exoPlayer
                        )
                    }
                } else {
                    My2DContent(
                        onRequestFullSpaceMode = {
                            session?.scene?.requestFullSpace()
                        },
                        canSwitchToSpatial = session != null
                    )
                }
            }
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun MySpatialContent(
    onRequestHomeSpaceMode: () -> Unit,
    exoPlayer: ExoPlayer
) {
    SpatialPanel(
        modifier = SubspaceModifier
            .width(1000.dp)
            .height(600.dp)
            .resizable()
            .movable()
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxWidth()
            ) {
                VideoPlayer(
                    exoPlayer = exoPlayer,
                    modifier = Modifier
                )
            }
        }
        Orbiter(
            position = OrbiterPosition.TopEnd(),
            shape = SpatialRoundedCornerShape(CornerSize(28.dp))
        ) {
            HomeSpaceModeIconButton(
                onClick = onRequestHomeSpaceMode,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun My2DContent(
    onRequestFullSpaceMode: () -> Unit,
    canSwitchToSpatial: Boolean = true
) {
    Surface {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MainContent2D(modifier = Modifier.padding(48.dp))
            if (canSwitchToSpatial) {
                FullSpaceModeIconButton(
                    onClick = onRequestFullSpaceMode,
                    modifier = Modifier.padding(32.dp)
                )
            }
        }
    }
}

@Composable
fun MainContent2D(modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.80f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Image(
            painter = painterResource(id = R.drawable.caulkgun),
            contentDescription = "app thumbnail image",
            modifier = modifier
        )
        Text(
            text = "change to full space mode to watch the video",
            modifier = modifier,
            fontSize = 30.sp
        )
    }
}

@Composable
fun FullSpaceModeIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(id = R.drawable.ic_full_space_mode_switch),
            contentDescription = stringResource(R.string.switch_to_full_space_mode)
        )
    }
}

@Composable
fun HomeSpaceModeIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalIconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(id = R.drawable.ic_home_space_mode_switch),
            contentDescription = stringResource(R.string.switch_to_home_space_mode)
        )
    }
}

@PreviewLightDark
@Composable
fun My2dContentPreview() {
    XRVideoModelTheme {
        My2DContent(onRequestFullSpaceMode = {})
    }
}

@Preview(showBackground = true)
@Composable
fun FullSpaceModeButtonPreview() {
    XRVideoModelTheme {
        FullSpaceModeIconButton(onClick = {})
    }
}

@PreviewLightDark
@Composable
fun HomeSpaceModeButtonPreview() {
    XRVideoModelTheme {
        HomeSpaceModeIconButton(onClick = {})
    }
}