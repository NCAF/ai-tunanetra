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

        val output = Array(1) { Array(6) { FloatArray(8400) } }

        interpreter?.run(input, output)
        Log.d("NAV_DEBUG", "Output shape: " +
                interpreter?.getOutputTensor(0)?.shape()?.contentToString())
        val results = mutableListOf<DetectionResult>()

//        for (i in 0 until 8400) {
//            val x = output[0][0][i]
//            val y = output[0][1][i]
//            val w = output[0][2][i]
//            val h = output[0][3][i]
//
//            val rawHambatan = output[0][4][i]
//            val rawAman = output[0][5][i]
//            val scoreHambatan = sigmoid(rawHambatan)
//            val scoreAman = sigmoid(rawAman)
//            if (i < 10) {
//                Log.d("NAV_DEBUG", "i=$i hambatan=$scoreHambatan aman=$scoreAman")
//            }
//            val label: String
//            val conf: Float
//
//            if (scoreHambatan > scoreAman) {
//                label = "hambatan"
//                conf = scoreHambatan
//            } else {
//                label = "jalur_aman"
//                conf = scoreAman
//            }
//            Log.d("LABEL", label)
//            if (conf < 0.1f) continue
//            Log.d("NAV_RESULT", "LABEL=$label CONF=$conf")
//            val left = (x - w / 2) * inputSize
//            val top = (y - h / 2) * inputSize
//            val right = (x + w / 2) * inputSize
//            val bottom = (y + h / 2) * inputSize
//
//            val scaleX = bitmap.width.toFloat() / inputSize
//            val scaleY = bitmap.height.toFloat() / inputSize
//
//            val rect = RectF(
//                left * scaleX,
//                top * scaleY,
//                right * scaleX,
//                bottom * scaleY
//            )
//
//            results.add(
//                DetectionResult(rect, label, conf)
//            )
//        }
        for (i in 0 until 8400) {

            val x = output[0][0][i]
            val y = output[0][1][i]
            val w = output[0][2][i]
            val h = output[0][3][i]

            // hanya ambil score hambatan
            val conf = output[0][4][i]

            // threshold
            if (conf < 0.5f) continue

            // fokus area depan
            val centerX = x * inputSize
            val centerY = y * inputSize

            if (centerY < inputSize * 0.4f) continue

            // estimasi jarak dekat (~1 meter)
            if (h < 0.15f) continue

            val rect = RectF(
                (x - w / 2) * inputSize,
                (y - h / 2) * inputSize,
                (x + w / 2) * inputSize,
                (y + h / 2) * inputSize
            )

            results.add(
                DetectionResult(
                    rect,
                    "hambatan",
                    conf
                )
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
    fun sigmoid(x: Float): Float {
        return (1f / (1f + Math.exp(-x.toDouble()))).toFloat()
    }
}