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

    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) {
            tts?.language = Locale("id", "ID")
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

                        // ================= FILTER =================
                        val obstacles = results.filter { it.label == "hambatan" }
                        val safeZones = results.filter { it.label == "jalur_aman" }

                        // ================= PRIORITAS =================
                        val finalDetection = obstacles.maxByOrNull {
                            it.boundingBox.width() * it.boundingBox.height()
                        }

                        // reset dulu biar gak stuck
                        detectionResults = emptyList()

                        if (finalDetection != null) {
                            detectionResults = listOf(finalDetection)
                        }



                        // ================= SUARA =================
                        finalDetection?.let { det ->

                            val box = det.boundingBox

                            val centerX = box.centerX()
                            val direction = when {
                                centerX < 640 / 3 -> "di kiri"
                                centerX > 640 * 2 / 3 -> "di kanan"
                                else -> "di depan"
                            }

                            val area = box.width() * box.height()
                            val ratio = area / (640f * 640f)

                            val message = when {

                                det.label == "hambatan" && ratio > 0.25 ->
                                    "BERHENTI! Hambatan $direction"

                                det.label == "hambatan" && ratio > 0.10 ->
                                    "Hambatan $direction, perlambat langkah"

                                det.label == "hambatan" ->
                                    "Awas, ada hambatan $direction"

                                else ->
                                    "Jalur aman, silakan lurus"
                            }

                            if (now - lastSpeakTime > 3000) {
                                tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "NAV")
                                lastSpeakTime = now
                            }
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

                analyzer.setAnalyzer(cameraExecutor) { image ->
                    Log.d("NAV_FLOW", "FRAME MASUK")
                    try {
                        val bitmap = image.toBitmap()
                        val results = detector.detect(bitmap)
                        onResults(results)
                    } catch (e: Exception) {
                        Log.e("NAV_FLOW", "DETECT ERROR", e)
                        Log.e("NAV", "error", e)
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