package com.example.xrvideomodel.ui.Volume

import android.R
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState

import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.xr.compose.platform.LocalSession
import androidx.xr.compose.spatial.Subspace
import androidx.xr.compose.subspace.Volume
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.offset
import androidx.xr.compose.subspace.layout.rotate
import androidx.xr.compose.subspace.layout.scale
import androidx.xr.runtime.math.Quaternion
import androidx.xr.runtime.math.Vector3
import androidx.xr.scenecore.GltfModel
import androidx.xr.scenecore.GltfModelEntity
import androidx.xr.scenecore.InputEvent
import androidx.xr.scenecore.InteractableComponent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.guava.await
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun DisplayVolume(modelName: String, scale: Float, offset: Vector3,startRotation: Vector3, hidden: Boolean, onReady: ()->Unit)
{
    var session = checkNotNull(LocalSession.current);
    var rot by remember { mutableStateOf(startRotation) };
    val hide by rememberUpdatedState(newValue = hidden);
    var gltfEntity: GltfModelEntity?=null;
    var coScope = rememberCoroutineScope();
    suspend fun showOrHide(){
        while(true) {
            gltfEntity?.setHidden(hide);
            delay(10);
        }
    }

    suspend fun rotation()
    {
        while(true) {
            rot = Vector3(rot.x , rot.y+1, rot.z);
            if(rot.y>360)
            {
                rot = Vector3(rot.x , 0f, rot.z);
                rot = Vector3(rot.x , 0f, rot.z);

            }
            delay(10);
        }

    }

    LaunchedEffect(modelName) {
       val task1 = launch{showOrHide()}
       val task2 = launch{rotation()}

    }

    Subspace {

        Volume(
            modifier = SubspaceModifier
                .scale(scale)
                .offset(x=offset.x.dp,y=offset.y.dp,z=offset.z.dp)
                .rotate(Quaternion.fromEulerAngles(rot))
        )
        { parent ->
            coScope.launch {
                val model = GltfModel.create(session, modelName).await();
                gltfEntity = GltfModelEntity.create(session, model);
                gltfEntity.setParent(parent);
                onReady()


            }
        }

    }

}