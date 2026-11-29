package com.facepuzzlemania

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors

@Composable
fun CameraGamePreview(modifier:Modifier=Modifier) {
    val context=LocalContext.current
    val owner=LocalLifecycleOwner.current
    var allowed by remember { mutableStateOf(ContextCompat.checkSelfPermission(context,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) }
    var detected by remember { mutableIntStateOf(0) }
    val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed=it }
    LaunchedEffect(Unit) { if (!allowed) request.launch(Manifest.permission.CAMERA) }
    if (!allowed) {
        Box(modifier.background(Color(0xFF302B50),RoundedCornerShape(24.dp)),contentAlignment=Alignment.Center) {
            Text("Camera permission is required for face gameplay.",color=Color.White)
        }
        return
    }
    val detector=remember { FaceDetection.getClient(FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST).setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL).enableTracking().build()) }
    val executor=remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { detector.close(); executor.shutdown() } }
    Box(modifier.background(Color.Black,RoundedCornerShape(24.dp))) {
        AndroidView(modifier=Modifier.fillMaxSize(),factory={ ctx ->
            val view=PreviewView(ctx)
            val future=ProcessCameraProvider.getInstance(ctx)
            future.addListener({
                val provider=future.get()
                val preview=Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                val analysis=ImageAnalysis.Builder().setTargetResolution(Size(640,480)).setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(executor) { proxy ->
                    val media=proxy.image
                    if (media==null) proxy.close() else {
                        detector.process(InputImage.fromMediaImage(media,proxy.imageInfo.rotationDegrees))
                            .addOnSuccessListener { detected=it.size }
                            .addOnFailureListener { detected=0 }
                            .addOnCompleteListener { proxy.close() }
                    }
                }
                try { provider.unbindAll(); provider.bindToLifecycle(owner,CameraSelector.DEFAULT_FRONT_CAMERA,preview,analysis) } catch (_:Exception) { detected=0 }
            },ContextCompat.getMainExecutor(ctx))
            view
        })
        Text(if(detected>0) "✓ Face detected" else "Looking for a face…",color=Color.White,modifier=Modifier.align(Alignment.BottomCenter).padding(16.dp).background(Color.Black.copy(alpha=.65f),RoundedCornerShape(12.dp)).padding(10.dp))
    }
}