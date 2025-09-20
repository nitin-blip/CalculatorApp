package com.example.cameraxapp

import android.content.Context
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Composable
fun CameraScreen() {
    val context = LocalContext.current

    val  lifecycleOwner = LocalLifecycleOwner.current
    val  previewView = remember { PreviewView(context) }




    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

    val preview = Preview.Builder().build()

    val imageCapture = remember { ImageCapture.Builder().build() }

    LaunchedEffect(Unit) {
        val cameraProvider = context.getCameraProvider()

        try {

            cameraProvider.unbind()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )
            preview.setSurfaceProvider {previewView.surfaceProvider}

        }catch (e : Exception){
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }


    }
    Box (
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ){
        AndroidView(
            factory = {previewView},
            modifier =  Modifier.fillMaxSize()
        )
    }


}

private suspend fun  Context.getCameraProvider(): ProcessCameraProvider = suspendCoroutine {

    val cameraProviderFuture =  ProcessCameraProvider.getInstance(this)

    cameraProviderFuture.addListener({
      it.resume(cameraProviderFuture.get())

    }, ContextCompat.getMainExecutor(this))
}

