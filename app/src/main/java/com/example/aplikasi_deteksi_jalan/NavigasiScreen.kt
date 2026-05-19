package com.example.aplikasi_deteksi_jalan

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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.aplikasi_deteksi_jalan.ui.theme.*
import com.example.aplikasi_deteksi_jalan.utils.toBitmap
import com.google.accompanist.permissions.*
import java.util.*
import java.util.concurrent.Executors
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import androidx.compose.ui.platform.LocalConfiguration

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun NavigasiScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val vibrator = context.getSystemService(Vibrator::class.java)
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    var detectionResults by remember { mutableStateOf<List<DetectionResult>>(emptyList()) }

    val detector = remember { NavigationDetectorHelper(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // FPS
    var fps by remember { mutableStateOf(0f) }
    var frameCount by remember { mutableStateOf(0) }
    var lastFpsUpdate by remember { mutableStateOf(System.currentTimeMillis()) }

    // TTS
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var lastSpeakTime by remember { mutableStateOf(0L) }
    var lastObstacleTime by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        tts = android.speech.tts.TextToSpeech(context) { status ->

            if (status == android.speech.tts.TextToSpeech.SUCCESS) {

                val result = tts?.setLanguage(
                    java.util.Locale("id", "ID")
                )

                if (
                    result != android.speech.tts.TextToSpeech.LANG_MISSING_DATA &&
                    result != android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED
                ) {

                    tts?.speak(
                        "Sistem navigasi suara aktif",
                        android.speech.tts.TextToSpeech.QUEUE_FLUSH,
                        null,
                        "SYSTEM_READY"
                    )

                    Log.d(
                        "TTS",
                        "Sistem suara aktif"
                    )
                }

            } else {

                Log.e(
                    "TTS",
                    "Inisialisasi TTS gagal"
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            detector.close()
            cameraExecutor.shutdown()
            tts?.shutdown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Navigasi Jalan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = YellowPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            if (cameraPermissionState.status.isGranted) {
                val configuration = LocalConfiguration.current
                val screenWidth = configuration.screenWidthDp.toFloat()
                NavigationCameraPreview(
                    detector = detector,
                    cameraExecutor = cameraExecutor,
                    onResults = { results ->

                        val now = System.currentTimeMillis()

                        // ================= FPS =================
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            frameCount++

                            if (now - lastFpsUpdate >= 1000) {
                                fps = frameCount.toFloat()
                                frameCount = 0
                                lastFpsUpdate = now
                            }
                        }

                        // ================= HAMBATAN =================
                        val obstacle = results.maxByOrNull {
                            it.boundingBox.width() * it.boundingBox.height()
                        }

                        if (obstacle != null) {
                            lastObstacleTime = now
                            detectionResults = listOf(obstacle)
                        } else {

                            // tahan obstacle 2 detik
                            if (now - lastObstacleTime < 2000) {
                                return@NavigationCameraPreview
                            }

                            detectionResults = emptyList()
                        }

                        // ================= MESSAGE =================
                        val hasObstacle = now - lastObstacleTime < 2000

                        val message = if (hasObstacle && obstacle != null) {

                            val box = obstacle.boundingBox
                            val centerX = box.centerX()

                            when {

                                centerX < 640f / 3f -> {
                                    "Ada hambatan di sebelah kiri. Geser sedikit ke kanan."
                                }

                                centerX > 640f * 2f / 3f -> {
                                    "Ada hambatan di sebelah kanan. Geser sedikit ke kiri."
                                }

                                else -> {
                                    "Ada hambatan di depan. Kurangi langkah."
                                }
                            }

                        } else {
                            "Jalur aman, silakan lanjut."
                        }

                        // ================= SPEAK =================
                        if (now - lastSpeakTime > 2500) {
                            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, null)
                            lastSpeakTime = now
                        }
                    }
                )

                // OVERLAY BOX
                NavigationDetectionOverlay(
                    detectionResults = detectionResults,
                    modifier = Modifier.fillMaxSize()
                )

                // FPS
                Card(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "⚡ ${fps.toInt()} FPS",
                        modifier = Modifier.padding(8.dp)
                    )
                }

                // PANEL BAWAH
                if (detectionResults.isNotEmpty()) {
                    NavigationPanel(
                        detectionResults,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }

            } else {
                Button(
                    onClick = { cameraPermissionState.launchPermissionRequest() },
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text("Izinkan Kamera")
                }
            }
        }
    }
}

@Composable
fun NavigationCameraPreview(
    detector: NavigationDetectorHelper,
    cameraExecutor: java.util.concurrent.ExecutorService,
    onResults: (List<DetectionResult>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = {
            val previewView = PreviewView(it)

            val providerFuture = ProcessCameraProvider.getInstance(it)
            providerFuture.addListener({

                val provider = providerFuture.get()

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                val analyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                var frameCounter = 0
                var lastDetectionTime = 0L
                var detectInterval = 100L
                analyzer.setAnalyzer(cameraExecutor) { image ->

                    frameCounter++
                    val now = System.currentTimeMillis()

                    if (now - lastDetectionTime < detectInterval) {
                        image.close()
                        return@setAnalyzer
                    }

                    lastDetectionTime = now

                    try {
                        val bitmap = image.toBitmap()
                        val results = detector.detect(bitmap)

                        detectInterval = if (results.isNotEmpty()) 100L else 300L

                        onResults(results)

                    } catch (e: Exception) {
                        Log.e("NAV_FLOW", "DETECT ERROR", e)
                    } finally {
                        image.close()
                    }
                }

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analyzer
                )

            }, ContextCompat.getMainExecutor(it))

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun NavigationDetectionOverlay(
    detectionResults: List<DetectionResult>,
    modifier: Modifier
) {
    Canvas(modifier = modifier) {

        detectionResults.forEach {
            drawRect(
                color = Color.Red,
                topLeft = Offset(it.boundingBox.left, it.boundingBox.top),
                size = Size(
                    it.boundingBox.width(),
                    it.boundingBox.height()
                ),
                style = Stroke(width = 5f)
            )
        }
    }
}

@Composable
fun NavigationPanel(
    results: List<DetectionResult>,
    modifier: Modifier
) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text("Navigasi", fontWeight = FontWeight.Bold)

            results.take(3).forEach {
                Text("${it.label} (${(it.confidence * 100).toInt()}%)")
            }
        }
    }
}