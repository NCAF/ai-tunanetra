package com.example.aplikasi_deteksi_jalan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ObjectDetectorHelper(
    private val context: Context,
    private val modelName: String = "model_deteksi_objek.tflite",
    private val threshold: Float = 0.3f,
    private val maxResults: Int = 5
) {

    private var interpreter: Interpreter? = null

    // tetap 640 sesuai model train/export
    private val inputSize = 640

    private val labels = listOf(
        "kendaraan",
        "kursi",
        "lemari",
        "meja",
        "pintu"
    )

    init {

        try {

            val model = loadModelFile(modelName)

            interpreter = Interpreter(model)

            Log.d("OBJ_MODEL", "MODEL LOADED")

            Log.d(
                "OBJ_MODEL",
                interpreter?.getOutputTensor(0)
                    ?.shape()
                    ?.contentToString() ?: ""
            )

        } catch (e: Exception) {

            Log.e("OBJ_MODEL", "ERROR", e)
        }
    }

    fun detectObjects(
        bitmap: Bitmap
    ): List<DetectionResult> {

        val resized = Bitmap.createScaledBitmap(
            bitmap,
            inputSize,
            inputSize,
            true
        )

        val input = convertBitmapToByteBuffer(resized)

        // 4 bbox + 5 class
        val output = Array(1) {
            Array(9) {
                FloatArray(8400)
            }
        }

        interpreter?.run(input, output)

        val results = mutableListOf<DetectionResult>()

        for (i in 0 until 8400) {

            val x = output[0][0][i]
            val y = output[0][1][i]
            val w = output[0][2][i]
            val h = output[0][3][i]

            var bestScore = 0f
            var bestLabel = ""

            for (c in labels.indices) {

                val score = output[0][4 + c][i]

                if (score > bestScore) {

                    bestScore = score
                    bestLabel = labels[c]
                }
            }
            Log.d(
                "MODEL_RAW",
                "Label=$bestLabel Score=$bestScore"
            )
            if (bestScore < threshold) continue

            val left = (x - w / 2) * bitmap.width
            val top = (y - h / 2) * bitmap.height
            val right = (x + w / 2) * bitmap.width
            val bottom = (y + h / 2) * bitmap.height

            val rect = RectF(
                left,
                top,
                right,
                bottom
            )
            if (bestLabel == "kendaraan" && bestScore < 0.75f) {
                continue
            }
            results.add(
                DetectionResult(
                    boundingBox = rect,
                    label = bestLabel,
                    confidence = bestScore
                )
            )
        }

        val finalResults = mutableListOf<DetectionResult>()

        val sorted = results.sortedByDescending {
            it.confidence
        }

        for (result in sorted) {

            var shouldAdd = true

            for (existing in finalResults) {

                if (
                    iou(
                        result.boundingBox,
                        existing.boundingBox
                    ) > 0.5f
                ) {
                    shouldAdd = false
                    break
                }
            }

            if (shouldAdd) {
                finalResults.add(result)
            }

            if (finalResults.size >= maxResults) break
        }

        return finalResults
    }

    private fun convertBitmapToByteBuffer(
        bitmap: Bitmap
    ): ByteBuffer {

        val buffer = ByteBuffer.allocateDirect(
            4 * inputSize * inputSize * 3
        )

        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(
            inputSize * inputSize
        )

        bitmap.getPixels(
            pixels,
            0,
            inputSize,
            0,
            0,
            inputSize,
            inputSize
        )

        for (pixel in pixels) {

            buffer.putFloat(
                ((pixel shr 16 and 0xFF) / 255f)
            )

            buffer.putFloat(
                ((pixel shr 8 and 0xFF) / 255f)
            )

            buffer.putFloat(
                ((pixel and 0xFF) / 255f)
            )
        }

        return buffer
    }

    private fun loadModelFile(
        modelName: String
    ): ByteBuffer {

        val fileDescriptor =
            context.assets.openFd(modelName)

        val inputStream =
            fileDescriptor.createInputStream()

        val fileChannel =
            inputStream.channel

        return fileChannel.map(
            java.nio.channels.FileChannel.MapMode.READ_ONLY,
            fileDescriptor.startOffset,
            fileDescriptor.declaredLength
        )
    }

    fun close() {
        interpreter?.close()
    }

    private fun sigmoid(x: Float): Float {
        return (1f / (1f + Math.exp(-x.toDouble()))).toFloat()
    }

    private fun iou(a: RectF, b: RectF): Float {

        val areaA = a.width() * a.height()
        val areaB = b.width() * b.height()

        val left = maxOf(a.left, b.left)
        val top = maxOf(a.top, b.top)
        val right = minOf(a.right, b.right)
        val bottom = minOf(a.bottom, b.bottom)

        val intersection =
            maxOf(0f, right - left) *
                    maxOf(0f, bottom - top)

        return intersection / (areaA + areaB - intersection)
    }
}