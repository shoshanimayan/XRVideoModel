package com.example.xrvideomodel.ui.Volume

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.xr.compose.platform.LocalSession
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.spatial.Subspace
import androidx.xr.compose.subspace.SceneCoreEntity
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.offset
import androidx.xr.compose.subspace.layout.rotate
import androidx.xr.runtime.math.Quaternion
import androidx.xr.runtime.math.Vector3
import androidx.xr.scenecore.GltfModel
import androidx.xr.scenecore.GltfModelEntity
import androidx.xr.scenecore.scene
import java.nio.file.Paths
import kotlinx.coroutines.delay

@SuppressLint("RestrictedApi")
@Composable
fun DisplayVolume(
    modelName: String,
    scale: Float,
    offset: Vector3,
    startRotation: Vector3,
    hidden: Boolean,
    onReady: () -> Unit
) {
    val session = LocalSession.current
    val isSpatialUiEnabled = LocalSpatialCapabilities.current.isSpatialUiEnabled
    val shouldShow = isSpatialUiEnabled && !hidden

    var rot by remember(startRotation) { mutableStateOf(startRotation) }
    var gltfEntity by remember(modelName) { mutableStateOf<GltfModelEntity?>(null) }

    LaunchedEffect(modelName, session, isSpatialUiEnabled) {
        val currentSession = session ?: return@LaunchedEffect
        if (!isSpatialUiEnabled) {
            gltfEntity?.setEnabled(false)
            gltfEntity?.parent = null
            gltfEntity = null
            return@LaunchedEffect
        }

        val model = GltfModel.create(currentSession, Paths.get(modelName))
        val createdEntity = GltfModelEntity.create(currentSession, model)
        createdEntity.parent = currentSession.scene.activitySpace
        createdEntity.setScale(scale)
        createdEntity.setEnabled(shouldShow)
        gltfEntity = createdEntity
        onReady()
    }

    LaunchedEffect(shouldShow, gltfEntity) {
        gltfEntity?.setEnabled(shouldShow)
    }

    LaunchedEffect(scale, gltfEntity) {
        gltfEntity?.setScale(scale)
    }

    LaunchedEffect(startRotation, shouldShow) {
        if (!shouldShow) return@LaunchedEffect
        while (true) {
            val nextY = (rot.y + 1f) % 360f
            rot = Vector3(rot.x, nextY, rot.z)
            delay(16L)
        }
    }

    DisposableEffect(modelName) {
        onDispose {
            gltfEntity?.setEnabled(false)
            gltfEntity?.parent = null
            gltfEntity = null
        }
    }

    val loadedEntity = gltfEntity
    if (loadedEntity != null && isSpatialUiEnabled) {
        Subspace {
            SceneCoreEntity(
                factory = { loadedEntity },
                modifier = SubspaceModifier
                    .offset(
                        x = offset.x.dp,
                        y = offset.y.dp,
                        z = offset.z.dp
                    )
                    .rotate(Quaternion.fromEulerAngles(rot))
            )
        }
    }
}