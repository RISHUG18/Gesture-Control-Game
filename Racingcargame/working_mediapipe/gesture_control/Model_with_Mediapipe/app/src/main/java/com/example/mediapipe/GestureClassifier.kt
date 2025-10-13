package com.example.mediapipe

import android.content.Context
import android.graphics.PointF
import com.google.mediapipe.tasks.components.containers.Category
import org.tensorflow.lite.Interpreter
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.io.FileInputStream

class GestureClassifier(
    context: Context,
    modelAsset: String = "gesture.tflite",
    labelsAsset: String = "labels.txt"
) {

    private val interpreter: Interpreter
    private val labels: List<String>
    val inputShape: IntArray
    private val outputShape: IntArray

    init {
        val model = loadModelFile(context, modelAsset)
        interpreter = Interpreter(model)
        labels = loadLabels(context, labelsAsset)
        inputShape = interpreter.getInputTensor(0).shape() // e.g. [1, 126]
        outputShape = interpreter.getOutputTensor(0).shape() // e.g. [1, numLabels]
    }

    private fun loadModelFile(context: Context, assetName: String): MappedByteBuffer {
        val fd = context.assets.openFd(assetName)
        val stream = FileInputStream(fd.fileDescriptor)
        val channel = stream.channel
        return channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
    }

    private fun loadLabels(context: Context, assetName: String): List<String> {
        return try {
            val reader = BufferedReader(InputStreamReader(context.assets.open(assetName)))
            reader.readLines().map { it.trim() }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            listOf()
        }
    }

    /**
     * handsPts: List of hands, each hand = List<PointF> (normalized coordinates [0..1], same as mediapipe)
     * handsZ: optional z coordinates for each hand
     * handedness: list of left/right labels (one Category per hand)
     * Returns Pair<label, confidence>
     *
     * IMPORTANT: This packs features exactly like your Python pipeline:
     * - Left hand coords go into indices [0..62]
     * - Right hand coords go into indices [63..125]
     * - Missing hands are left as zeros.
     */
    fun classifyFeatures(
        handsPts: List<List<PointF>>,
        handsZ: List<List<Float>>? = null,
        handedness: List<List<Category>>? = null
    ): Pair<String, Float> {
        val expectedFeatures = inputShape.last() // should be 126
        val inputArr = FloatArray(expectedFeatures) { 0f }

        // Fill arrays exactly as training code:
        // If handedness available -> use it to decide left vs right slot.
        // Otherwise try best-effort: use index 0 -> Left slot, index 1 -> Right slot.
        for ((hi, hand) in handsPts.withIndex()) {
            val zCoords = handsZ?.getOrNull(hi)
            val label = handedness
                ?.getOrNull(hi)
                ?.firstOrNull()
                ?.categoryName()
                ?: when (hi) {
                    0 -> "Left"
                    1 -> "Right"
                    else -> "Unknown"
                }

            if (label.equals("Left", ignoreCase = true)) {
                // Left -> first 63 floats
                for (i in hand.indices) {
                    val offset = i * 3
                    if (offset + 2 < 63) {
                        inputArr[offset] = hand[i].x
                        inputArr[offset + 1] = hand[i].y
                        inputArr[offset + 2] = zCoords?.getOrNull(i) ?: 0f
                    }
                }
            } else if (label.equals("Right", ignoreCase = true)) {
                // Right -> last 63 floats
                for (i in hand.indices) {
                    val offset = 63 + i * 3
                    if (offset + 2 < expectedFeatures) {
                        inputArr[offset] = hand[i].x
                        inputArr[offset + 1] = hand[i].y
                        inputArr[offset + 2] = zCoords?.getOrNull(i) ?: 0f
                    }
                }
            } else {
                // Unknown: try to place by index fallback
                if (hi == 0) {
                    for (i in hand.indices) {
                        val offset = i * 3
                        if (offset + 2 < 63) {
                            inputArr[offset] = hand[i].x
                            inputArr[offset + 1] = hand[i].y
                            inputArr[offset + 2] = zCoords?.getOrNull(i) ?: 0f
                        }
                    }
                } else if (hi == 1) {
                    for (i in hand.indices) {
                        val offset = 63 + i * 3
                        if (offset + 2 < expectedFeatures) {
                            inputArr[offset] = hand[i].x
                            inputArr[offset + 1] = hand[i].y
                            inputArr[offset + 2] = zCoords?.getOrNull(i) ?: 0f
                        }
                    }
                }
            }
        }

        // TFLite expects shape [1,126] (float32)
        val input = arrayOf(inputArr)
        val outDim = outputShape.last()
        val output = Array(1) { FloatArray(outDim) }
        interpreter.run(input, output)

        val scores = output[0]
        val maxIdx = scores.indices.maxByOrNull { scores[it] } ?: -1
        val label = if (maxIdx >= 0 && maxIdx < labels.size) labels[maxIdx] else "Gesture_$maxIdx"
        val confidence = if (maxIdx >= 0) scores[maxIdx] else 0f

        return Pair(label, confidence)
    }

    fun classifyArray(inputArr: FloatArray): Pair<String, Float> {
        val input = arrayOf(inputArr)
        val outDim = outputShape.last()
        val output = Array(1) { FloatArray(outDim) }
        interpreter.run(input, output)

        val scores = output[0]
        val maxIdx = scores.indices.maxByOrNull { scores[it] } ?: -1
        val label = if (maxIdx >= 0 && maxIdx < labels.size) labels[maxIdx] else "Gesture_$maxIdx"
        val confidence = if (maxIdx >= 0) scores[maxIdx] else 0f

        return Pair(label, confidence)
    }


    fun close() {
        interpreter.close()
    }
}
