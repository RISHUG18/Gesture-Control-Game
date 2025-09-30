package com.example.mediapipe

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.PointF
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
    private var classifier: GestureClassifier? = null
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
        cameraExecutor = Executors.newSingleThreadExecutor()

        try {
            classifier = GestureClassifier(applicationContext, "gesture.tflite", "labels.txt")
            Log.d(TAG, "Classifier loaded successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load gesture classifier", e)
            resultText.text = "Classifier init failed: ${e.localizedMessage}"
        }

        setupHandLandmarker()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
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
                .setResultListener { result: HandLandmarkerResult, _ -> // FIXED: Using '_' for unused timestamp parameter
                    processLandmarks(result)
                }
                .build()

            handLandmarker = HandLandmarker.createFromOptions(this, options)
            Log.d(TAG, "HandLandmarker initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error creating hand landmarker", e)
            resultText.text = "HandLandmarker init failed: ${e.localizedMessage}"
        }
    }

    /**
     * Corrected feature extraction logic. The offset for handedness is reversed
     * to match the likely training order of the TFLite model (Right Hand features first).
     */
    private fun processLandmarks(result: HandLandmarkerResult) {
        val handsPts = mutableListOf<List<PointF>>()
        val landmarksList = result.landmarks()

        if (landmarksList.isNotEmpty()) {
            for (landmarks in landmarksList) {
                val pts = landmarks.map { lm -> PointF(lm.x(), lm.y()) }
                handsPts.add(pts)
            }
        }

        runOnUiThread { overlay.setHands(handsPts) }

        if (landmarksList.isNotEmpty() && classifier != null) {
            // Feature vector for two hands (2 * 21 landmarks * 3 coordinates (x,y,z)) = 126
            val features = FloatArray(126) { 0f }

            for ((handIdx, landmarks) in landmarksList.withIndex()) {
                val handednessList = result.handednesses()
                val handCategory = handednessList[handIdx][0]

                // CRITICAL FIX FOR WRONG OUTPUT: Reversing the offset assumption.
                // If MediaPipe labels it "Left", map to the second slot (63-125).
                // If MediaPipe labels it "Right", map to the first slot (0-62).
                val offset = if (handCategory.categoryName() == "Left") 63 else 0

                // Flatten the 21 (x, y, z) landmarks into 63 features
                for ((i, lm) in landmarks.withIndex()) {
                    features[offset + i * 3] = lm.x()
                    features[offset + i * 3 + 1] = lm.y()
                    features[offset + i * 3 + 2] = lm.z()
                }
            }

            cameraExecutor.execute {
                try {
                    val (label, confidence) = classifier!!.classify(features)
                    runOnUiThread {
                        resultText.text = "$label (${String.format("%.2f", confidence)})"
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Classification failed", e)
                    runOnUiThread { resultText.text = "Classification failed" }
                }
            }
        } else {
            runOnUiThread { resultText.text = "No hands detected" }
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
                val bitmap = imageProxy.toBitmap()
                if (bitmap != null && handLandmarker != null) {
                    try {
                        // Flip the bitmap horizontally (mirror correction)
                        val flippedBitmap = android.graphics.Bitmap.createBitmap(
                            bitmap,
                            0, 0, bitmap.width, bitmap.height,
                            android.graphics.Matrix().apply { preScale(-1f, 1f) },
                            true
                        )

                        val mpImage: MPImage = BitmapImageBuilder(flippedBitmap).build()
                        handLandmarker?.detectAsync(mpImage, System.currentTimeMillis())
                    } catch (e: Exception) {
                        Log.e(TAG, "detectAsync error", e)
                    }
                }

                imageProxy.close()
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis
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
        classifier?.close()
    }
}
