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
    private val threshold: Float = 0.25f,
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
            Log.e("NAV_MODEL", "Model error", e)
        }
    }

    fun detect(bitmap: Bitmap): List<DetectionResult> {

        val resized = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val input = convertBitmapToByteBuffer(resized)

        val output = Array(1) { Array(8400) { FloatArray(6) } }

        interpreter?.run(input, output)

        val results = mutableListOf<DetectionResult>()

        for (i in 0 until 8400) {

            val x = output[0][i][0]
            val y = output[0][i][1]
            val w = output[0][i][2]
            val h = output[0][i][3]

            val scoreHambatan = output[0][i][4]
            val scoreAman = output[0][i][5]

            val label: String
            val conf: Float

            if (scoreHambatan > scoreAman) {
                label = "hambatan"
                conf = scoreHambatan
            } else {
                label = "jalur_aman"
                conf = scoreAman
            }

            if (conf < 0.2f) continue

            val rect = RectF(
                (x - w / 2) * inputSize,
                (y - h / 2) * inputSize,
                (x + w / 2) * inputSize,
                (y + h / 2) * inputSize
            )

            results.add(
                DetectionResult(rect, label, conf)
            )
        }

        return results
            .sortedByDescending { it.confidence }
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