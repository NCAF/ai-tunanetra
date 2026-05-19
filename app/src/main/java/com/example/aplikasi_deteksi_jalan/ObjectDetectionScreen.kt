package com.example.aplikasi_deteksi_jalan

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.aplikasi_deteksi_jalan.ui.theme.YellowPrimary
import com.example.aplikasi_deteksi_jalan.utils.toBitmap
import com.google.accompanist.permissions.*
import java.util.Locale
import java.util.concurrent.Executors

@OptIn(
    ExperimentalPermissionsApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun ObjectDetectionScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val permissionState =
        rememberPermissionState(
            Manifest.permission.CAMERA
        )

    val objectDetector = remember {
        ObjectDetectorHelper(context)
    }

    val executor = remember {
        Executors.newSingleThreadExecutor()
    }

    var detections by remember {
        mutableStateOf<List<DetectionResult>>(emptyList())
    }

    var fps by remember {
        mutableStateOf(0)
    }

    var frameCount by remember {
        mutableStateOf(0)
    }

    var lastFpsTime by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    var tts by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    var isTtsReady by remember {
        mutableStateOf(false)
    }

    var lastSpeakTime by remember {
        mutableStateOf(0L)
    }

    DisposableEffect(Unit) {

        tts = TextToSpeech(context) { status ->

            if (status == TextToSpeech.SUCCESS) {

                tts?.language = Locale("id", "ID")

                isTtsReady = true
                tts?.speak(
                    "Sistem suara aktif",
                    TextToSpeech.QUEUE_FLUSH,
                    null
                )
            }
        }

        onDispose {

            objectDetector.close()

            executor.shutdown()

            tts?.shutdown()
        }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        "Deteksi Posisi Objek",
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(onClick = onBack) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = YellowPrimary,
                    titleContentColor = Color.White
                )
            )
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            if (permissionState.status.isGranted) {

                val lifecycleOwner =
                    LocalLifecycleOwner.current

                AndroidView(

                    factory = {

                        val previewView =
                            PreviewView(context)

                        previewView.scaleType =
                            PreviewView.ScaleType.FILL_CENTER

                        val preview =
                            Preview.Builder()
                                .build()

                        preview.setSurfaceProvider(
                            previewView.surfaceProvider
                        )

                        val imageAnalysis =
                            ImageAnalysis.Builder()

                                // 🔥 lebih ringan
                                .setTargetResolution(
                                    android.util.Size(320, 320)
                                )

                                .setBackpressureStrategy(
                                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                                )

                                .build()

                        imageAnalysis.setAnalyzer(
                            executor
                        ) { imageProxy ->

                            try {

                                val bitmap =
                                    imageProxy.toBitmap()

                                val rotated =
                                    rotateBitmap(
                                        bitmap,
                                        imageProxy.imageInfo.rotationDegrees.toFloat()
                                    )

                                val results =
                                    objectDetector.detectObjects(rotated)

                                Handler(
                                    Looper.getMainLooper()
                                ).post {

                                    detections = results

                                    // FPS
                                    frameCount++

                                    val now =
                                        System.currentTimeMillis()

                                    if (
                                        now - lastFpsTime >= 1000
                                    ) {

                                        fps = frameCount

                                        frameCount = 0

                                        lastFpsTime = now
                                    }

                                    // TTS
                                    val best =
                                        results.maxByOrNull {
                                            it.confidence
                                        }

                                    if (
                                        now - lastSpeakTime > 3000 &&
                                        isTtsReady
                                    ) {

                                        val message =
                                            if (best != null) {

                                                val centerX =
                                                    best.boundingBox.centerX()

                                                val direction = when {

                                                    centerX < rotated.width / 3f ->
                                                        "di sebelah kiri"

                                                    centerX > rotated.width * 2f / 3f ->
                                                        "di sebelah kanan"

                                                    else ->
                                                        "di depan"
                                                }

                                                when (direction) {

                                                    "di sebelah kiri" ->
                                                        "Ada ${best.label} di sebelah kiri. Geser sedikit ke kanan."

                                                    "di sebelah kanan" ->
                                                        "Ada ${best.label} di sebelah kanan. Geser sedikit ke kiri."

                                                    else ->
                                                        "Ada ${best.label} di depan."
                                                }

                                            } else {

                                                "Tidak ada objek terdeteksi."
                                            }

                                        tts?.speak(
                                            message,
                                            TextToSpeech.QUEUE_FLUSH,
                                            null,
                                            "OBJECT_TTS"
                                        )

                                        Log.d(
                                            "OBJECT_TTS",
                                            message
                                        )

                                        lastSpeakTime = now
                                    }
                                }

                                rotated.recycle()
                                bitmap.recycle()

                            } catch (e: Exception) {

                                Log.e(
                                    "OBJECT_SCREEN",
                                    "ERROR",
                                    e
                                )

                            } finally {

                                imageProxy.close()
                            }
                        }

                        val cameraProviderFuture =
                            ProcessCameraProvider.getInstance(context)

                        cameraProviderFuture.addListener({

                            val cameraProvider =
                                cameraProviderFuture.get()

                            cameraProvider.unbindAll()

                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageAnalysis
                            )

                        }, ContextCompat.getMainExecutor(context))

                        previewView
                    },

                    modifier = Modifier.fillMaxSize()
                )

                // Overlay
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {

                    detections.forEach { detection ->

                        val box = detection.boundingBox

                        // Bounding box
                        drawRect(
                            color = Color.Green,

                            topLeft = Offset(
                                box.left,
                                box.top
                            ),

                            size = Size(
                                box.width(),
                                box.height()
                            ),

                            style = Stroke(width = 6f)
                        )

                        // Background label
                        drawRect(
                            color = Color.Black,

                            topLeft = Offset(
                                box.left,
                                box.top - 60f
                            ),

                            size = Size(
                                220f,
                                50f
                            )
                        )

                        // Text label
                        drawContext.canvas.nativeCanvas.apply {

                            drawText(
                                "${detection.label} ${(detection.confidence * 100).toInt()}%",

                                box.left + 12f,

                                box.top - 20f,

                                android.graphics.Paint().apply {

                                    color = android.graphics.Color.WHITE

                                    textSize = 36f

                                    isFakeBoldText = true
                                }
                            )
                        }
                    }
                }

                // FPS

                Card(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text(
                        "$fps FPS",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (detections.isNotEmpty()) {

                    ObjectDetectionPanel(

                        results = detections,

                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            } else {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF5F5F5)),

                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            Icons.Default.CenterFocusStrong,
                            contentDescription = null,
                            tint = YellowPrimary,
                            modifier = Modifier.size(80.dp)
                        )

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        Text(
                            "Izin Kamera Dibutuhkan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Button(
                            onClick = {
                                permissionState.launchPermissionRequest()
                            }
                        ) {
                            Text("Izinkan Kamera")
                        }
                    }
                }
            }
        }
    }
}

private fun rotateBitmap(
    bitmap: Bitmap,
    degrees: Float
): Bitmap {

    val matrix = Matrix()

    matrix.postRotate(degrees)

    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrix,
        true
    )
}
@Composable
fun ObjectDetectionPanel(
    results: List<DetectionResult>,
    modifier: Modifier
) {

    Card(
        modifier = modifier,

        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Objek Terdeteksi",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            results.take(5).forEach {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = it.label,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "${(it.confidence * 100).toInt()}%",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}