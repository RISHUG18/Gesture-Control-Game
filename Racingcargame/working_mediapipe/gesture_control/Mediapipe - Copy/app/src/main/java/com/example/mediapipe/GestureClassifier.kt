package com.example.mediapipe

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.CompatibilityList
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.gpu.GpuDelegateFactory
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class GestureClassifier(
    context: Context,
    modelAsset: String = "gesture.tflite",
    labelsAsset: String = "labels.txt"
) {
    private val interpreter: Interpreter
    private val labels: List<String>
    private val inputShape: IntArray
    private val outputShape: IntArray
    private var gpuDelegate: GpuDelegate? = null

    init {
        val model = loadModelFile(context, modelAsset)

        val compatList = CompatibilityList()
        val options = Interpreter.Options()

        if (compatList.isDelegateSupportedOnThisDevice) {
            Log.d("GestureClassifier", "Using GPU delegate")
            val delegateOptions = GpuDelegateFactory.Options().apply {
                isPrecisionLossAllowed = true // allow FP16 for faster inference
                setInferencePreference(
                    GpuDelegateFactory.Options.INFERENCE_PREFERENCE_SUSTAINED_SPEED
                )
            }
            gpuDelegate = GpuDelegate(delegateOptions)
            options.addDelegate(gpuDelegate)
        } else {
            Log.d("GestureClassifier", "Using CPU (4 threads)")
            options.setNumThreads(4)
        }

        interpreter = Interpreter(model, options)
        labels = loadLabels(context, labelsAsset)

        inputShape = interpreter.getInputTensor(0).shape()  // e.g. [1, 126]
        outputShape = interpreter.getOutputTensor(0).shape() // e.g. [1, numClasses]

        Log.d(
            "GestureClassifier",
            "Input: ${inputShape.contentToString()}, Output: ${outputShape.contentToString()}"
        )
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
            Log.e("GestureClassifier", "Error loading labels: ${e.message}")
            listOf()
        }
    }

    fun classify(features: FloatArray): Pair<String, Float> {
        val expectedFeatures = inputShape.last()
        val inputArr = if (features.size == expectedFeatures) features else {
            FloatArray(expectedFeatures) { i -> if (i < features.size) features[i] else 0f }
        }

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
        gpuDelegate?.close()
    }
}
