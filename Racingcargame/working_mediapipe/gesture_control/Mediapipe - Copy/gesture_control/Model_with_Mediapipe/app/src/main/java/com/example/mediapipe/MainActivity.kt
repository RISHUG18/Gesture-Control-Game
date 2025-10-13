package com.example.mediapipe

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.*
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.components.containers.Category
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var overlay: OverlayView
    private lateinit var resultText: TextView

    private var handLandmarker: HandLandmarker? = null
    private lateinit var classifier: GestureClassifier
    private lateinit var cameraExecutor: ExecutorService
    private val TAG = "HandGesture"

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera()
            else resultText.text = "Camera permission required"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.previewView)
        overlay = findViewById(R.id.overlay)
        resultText = findViewById(R.id.resultText)

        // Mirror the preview & overlay to match Python cv2.flip(frame,1)
        previewView.scaleX = -1f
        overlay.scaleX = -1f

        cameraExecutor = Executors.newSingleThreadExecutor()
        classifier = GestureClassifier(applicationContext, "gesture.tflite", "labels.txt")

        setupHandLandmarker()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun setupHandLandmarker() {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("hand_landmarker.task")
                .build()

            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumHands(2)
                .setResultListener { result: HandLandmarkerResult, _ ->
                    processLandmarks(result)
                }
                .build()

            handLandmarker = HandLandmarker.createFromOptions(this, options)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating hand landmarker", e)
            resultText.text = "HandLandmarker init failed: ${e.localizedMessage}"
        }
    }

    private fun processLandmarks(result: HandLandmarkerResult) {
        val handsPts = mutableListOf<List<PointF>>()
        val handsZ = mutableListOf<List<Float>>()
        val handednessList: List<List<Category>> = result.handedness() ?: emptyList()

        // Convert landmarks to Points, flip x for back camera mirroring
        // Convert landmarks to Points, flip x for back camera mirroring, then rotate 90° clockwise
        result.landmarks()?.forEach { landmarks ->
            val handPts = landmarks.map { pt ->
                val x = 1f - pt.x()  // mirror for back camera
                val y = pt.y()
                // rotate 90° clockwise
                PointF(y, 1f - x)
            }
            handsPts.add(handPts)
            handsZ.add(landmarks.map { it.z() })
        }


        // Draw overlay
        runOnUiThread { overlay.hands = handsPts }

        // Classify gesture
        if (handsPts.isNotEmpty()) {
            cameraExecutor.execute {
                val (label, confidence) =
                    classifier.classifyFeatures(handsPts, handsZ, handednessList)
                runOnUiThread {
                    resultText.text = "$label (${String.format("%.2f", confidence)})"
                }
            }
        } else {
            runOnUiThread { resultText.text = "No hands" }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                // Convert ImageProxy -> Bitmap
                val bmp = imageProxy.toBitmap()
                if (bmp != null && handLandmarker != null) {
                    try {
                        val mpImage: MPImage = BitmapImageBuilder(bmp).build()
                        val timestamp = System.currentTimeMillis()
                        handLandmarker?.detectAsync(mpImage, timestamp)
                    } catch (e: Exception) {
                        Log.e(TAG, "detectAsync error", e)
                    }
                }
                imageProxy.close()
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Log.e(TAG, "Camera bind failed", e)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        handLandmarker?.close()
        classifier.close()
    }
}
