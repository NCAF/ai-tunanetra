package com.example.aplikasi_deteksi_jalan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class NavigationDetectorHelper(
    private val context: Context,
    private val modelName: String = "model_navigasi_jalan.tflite",
    private val threshold: Float = 0.1f,
    private val maxResults: Int = 3
) {

    private var interpreter: Interpreter? = null
    private val inputSize = 640

    init {
        try {
            val model = loadModelFile(modelName)
            interpreter = Interpreter(model)
            Log.d("NAV_MODEL", "Model loaded")
        } catch (e: Exception) {
            Log.e("NAV_MODEL", "Error load model", e)
        }
    }

    fun detect(bitmap: Bitmap): List<DetectionResult> {

        val resized = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val input = convertBitmapToByteBuffer(resized)

        val output = Array(1) { Array(6) { FloatArray(8400) } }

        interpreter?.run(input, output)

        val results = mutableListOf<DetectionResult>()

        for (i in 0 until 8400) {

            val confidence = output[0][4][i]
            if (confidence < 0.05f) continue
            if (confidence < threshold) continue

            val x = output[0][0][i]
            val y = output[0][1][i]
            val w = output[0][2][i]
            val h = output[0][3][i]
            val classId = output[0][5][i].toInt()

            val label = mapLabel(classId)

            if (label != "hambatan" && label != "jalur_aman") continue

            val centerY = y * inputSize
            val area = w * h
            val centerX = x * inputSize
            if (centerY < inputSize * 0.55f) continue
            if (area < 0.04f) continue
            if (centerX < inputSize * 0.2f || centerX > inputSize * 0.8f) continue
            val rect = RectF(
                (x - w / 2) * inputSize,
                (y - h / 2) * inputSize,
                (x + w / 2) * inputSize,
                (y + h / 2) * inputSize
            )

            Log.d("NAV_DEBUG", "label=$label conf=$confidence y=$centerY")

            results.add(
                DetectionResult(
                    boundingBox = rect,
                    label = label,
                    confidence = confidence
                )
            )
        }

        return results
            .sortedByDescending { it.boundingBox.width() * it.boundingBox.height() }
            .take(maxResults)
    }

    private fun mapLabel(classId: Int): String {
        return when (classId) {
            0 -> "hambatan"
            1 -> "jalur_aman"
            else -> "unknown"
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        for (pixel in pixels) {
            buffer.putFloat(((pixel shr 16 and 0xFF) / 255f))
            buffer.putFloat(((pixel shr 8 and 0xFF) / 255f))
            buffer.putFloat(((pixel and 0xFF) / 255f))
        }

        return buffer
    }

    private fun loadModelFile(modelName: String): ByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = fileDescriptor.createInputStream()
        val fileChannel = inputStream.channel

        return fileChannel.map(
            java.nio.channels.FileChannel.MapMode.READ_ONLY,
            fileDescriptor.startOffset,
            fileDescriptor.declaredLength
        )
    }

    fun close() {
        interpreter?.close()
    }
}