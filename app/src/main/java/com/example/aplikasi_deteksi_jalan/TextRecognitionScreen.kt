@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalGetImage::class
)

package com.example.aplikasi_deteksi_jalan

import android.content.Context
import android.graphics.Bitmap
import android.speech.tts.TextToSpeech
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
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
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.*

@Composable
fun TextRecognitionScreen(onBack: () -> Unit) {
    var lineOffset by remember { mutableStateOf(0f) }
    var isTextExpanded by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            lineOffset += 5f
            if (lineOffset > 220f) lineOffset = 0f
            kotlinx.coroutines.delay(16)
        }
    }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var detectedText by remember { mutableStateOf("") }

    // 🔊 TTS
    var tts: TextToSpeech? by remember { mutableStateOf(null) }

    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("id", "ID"))
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    tts?.setLanguage(Locale.US)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    // 📸 ImageCapture
    val imageCapture = remember { ImageCapture.Builder().build() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan & Baca") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // 🎥 Camera Preview
            val previewView = remember { PreviewView(context) }

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { previewView }
            )

            LaunchedEffect(Unit) {
                val cameraProvider = ProcessCameraProvider.getInstance(context).get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            }

            // 🟩 Overlay kotak
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .border(3.dp, Color.White)
                ) {

                    // 🔴 Garis scan
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .offset(y = lineOffset.dp)
                            .background(Color.Red)
                    )
                }
            }


            // 📸 Tombol Scan
            Button(
                onClick = {
                    captureImage(context, imageCapture) { text ->
                        detectedText = text
                        speak(text)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
            ) {
                Text("Scan")
            }

            if (isTextExpanded) {
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(0.6f))
                        .wrapContentHeight()
                        .verticalScroll(scrollState)
                        .padding(12.dp)
                        .clickable() {
                            isTextExpanded = false
                        }
                ) {
                    Text(
                        text = if (detectedText.isEmpty())
                            "Arahkan teks ke kotak lalu tekan Scan"
                        else detectedText,
                        color = Color.White
                    )
                }
            }
            if (!isTextExpanded) {
                IconButton(
                    onClick = { isTextExpanded = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.ArrowUpward, null)
                }
            }
        }
    }
}
fun captureImage(
    context: Context,
    imageCapture: ImageCapture,
    onTextDetected: (String) -> Unit
) {
    val executor = ContextCompat.getMainExecutor(context)

    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {

            override fun onCaptureSuccess(image: ImageProxy) {

                val mediaImage = image.image
                if (mediaImage != null) {

                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        image.imageInfo.rotationDegrees
                    )

                    // 🔥 convert ke bitmap dulu
                    val bitmap = inputImage.bitmapInternal

                    if (bitmap != null) {

                        // 🔥 crop tengah (sesuai kotak)
                        val width = bitmap.width
                        val height = bitmap.height

                        val boxSize = 0.4f

                        val cropWidth = (width * boxSize).toInt()
                        val cropHeight = (height * boxSize).toInt()

                        val left = (width - cropWidth) / 2
                        val top = (height - cropHeight) / 2

                        val croppedBitmap = Bitmap.createBitmap(
                            bitmap,
                            left,
                            top,
                            cropWidth,
                            cropHeight
                        )

                        val croppedImage = InputImage.fromBitmap(
                            croppedBitmap,
                            0
                        )

                        val recognizer = TextRecognition.getClient(
                            TextRecognizerOptions.DEFAULT_OPTIONS
                        )

                        recognizer.process(croppedImage)
                            .addOnSuccessListener { result ->
                                val text = result.text
                                if (text.isNotEmpty()) {
                                    onTextDetected(text)
                                }
                            }
                            .addOnCompleteListener {
                                image.close()
                            }
                    } else {
                        image.close()
                    }
                } else {
                    image.close()
                }
            }
        }
    )
}