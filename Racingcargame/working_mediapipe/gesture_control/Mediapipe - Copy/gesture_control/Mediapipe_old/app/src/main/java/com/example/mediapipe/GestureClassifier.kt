package com.example.mediapipe

import android.content.Context
import android.graphics.PointF
import org.tensorflow.lite.Interpreter
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.io.FileInputStream

class GestureClassifier(context: Context, modelAsset: String = "gesture.tflite", labelsAsset: String = "labels.txt") {

    private val interpreter: Interpreter
    private val labels: List<String>
    private val inputShape: IntArray
    private val outputShape: IntArray

    init {
        val model = loadModelFile(context, modelAsset)
        interpreter = Interpreter(model)
        labels = loadLabels(context, labelsAsset)
        inputShape = interpreter.getInputTensor(0).shape() // e.g. [1, 42]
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
            // fallback: empty labels
            listOf()
        }
    }

    /**
     * landmarksList: single hand landmarks as List<PointF> (normalized x,y).
     * Returns Pair<label, confidence>
     */
    fun classify(landmarksList: List<PointF>): Pair<String, Float> {
        // Flatten landmarks to float array in a consistent order: x,y,x,y...
        val numLandmarks = landmarksList.size
        val expectedFeatures = inputShape.last() // second dimension
        val inputArr = FloatArray(expectedFeatures)

        val maxPairs = expectedFeatures / 2
        for (i in 0 until maxPairs) {
            if (i < numLandmarks) {
                val p = landmarksList[i]
                inputArr[i * 2] = p.x
                inputArr[i * 2 + 1] = p.y
            } else {
                inputArr[i * 2] = 0f
                inputArr[i * 2 + 1] = 0f
            }
        }

        // model expects shape [1, N]
        val input = arrayOf(inputArr)
        // prepare output [1, numLabels]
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
