package com.example.racingcargame

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.racingcargame.databinding.ActivityMainBinding
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import androidx.appcompat.app.AlertDialog
import com.google.mediapipe.tasks.core.Delegate

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private var handLandmarker: HandLandmarker? = null
    private lateinit var cameraExecutor: ExecutorService

    // Add these lines at the top of your MainActivity class
    companion object {
        private const val DELEGATE_CPU = 0
        private const val DELEGATE_GPU = 1
        private const val DELEGATE_NPU = 2 // We'll treat this as the default option
    }
    private var selectedDelegate: Int = DELEGATE_NPU // Default to NPU/Automatic
    private val TAG = "HandGestureGame"

    private var lastLabel: String = "NONE"

    private var classifier: GestureClassifier? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera()
            else binding.resultText.text = "Camera permission required"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Load classifier
        try {
            classifier = GestureClassifier(applicationContext, "gesture.tflite", "labels.txt")
            Log.d(TAG, "GestureClassifier loaded")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load classifier", e)
            binding.resultText.text = "Classifier init failed: ${e.localizedMessage}"
        }

        setupTouchControls()
        startSpeedUpdater()

// Show the delegate selector to the user
        showDelegateSelectorDialog()
    }

    /** MediaPipe HandLandmarker setup */
    private fun setupHandLandmarker() {
        try {
            val baseOptionsBuilder = BaseOptions.builder()
                .setModelAssetPath("hand_landmarker.task")

            // Set the delegate based on the user's selection
            when (selectedDelegate) {
                DELEGATE_CPU -> {
                    baseOptionsBuilder.setDelegate(Delegate.CPU)
                    Log.d(TAG, "MediaPipe delegate set to CPU")
                }
                DELEGATE_GPU -> {
                    baseOptionsBuilder.setDelegate(Delegate.GPU)
                    Log.d(TAG, "MediaPipe delegate set to GPU")
                }
                DELEGATE_NPU -> {
                    // Not setting a delegate allows MediaPipe to default to the best
                    // available hardware accelerator, often the NNAPI delegate (NPU).
                    Log.d(TAG, "MediaPipe delegate set to Automatic (Default/NPU)")
                }
            }

            val baseOptions = baseOptionsBuilder.build()

            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumHands(2)
                .setResultListener { result: HandLandmarkerResult, _ ->
                    processLandmarks(result)
                }
                .build()
            handLandmarker = HandLandmarker.createFromOptions(this, options)
            Log.d(TAG, "HandLandmarker initialized")
        } catch (e: Exception) {
            Log.e(TAG, "HandLandmarker init failed", e)
            binding.resultText.text = "HandLandmarker init failed: ${e.localizedMessage}"
        }
    }

    private fun showDelegateSelectorDialog() {
        val options = arrayOf("CPU", "GPU", "NPU (Default)")
        AlertDialog.Builder(this)
            .setTitle("Select MediaPipe Delegate")
            .setItems(options) { dialog, which ->
                selectedDelegate = when (which) {
                    0 -> DELEGATE_CPU
                    1 -> DELEGATE_GPU
                    else -> DELEGATE_NPU
                }
                // Now that the delegate is chosen, initialize everything
                setupHandLandmarker()
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    startCamera()
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    /** Process landmarks and map gestures to game actions */
    private fun processLandmarks(result: HandLandmarkerResult) {
        val landmarksList = result.landmarks()
        if (landmarksList.isEmpty()) {
            runOnUiThread { mapLabelToGame("Stop") }
            runOnUiThread { binding.resultText.text = "No hands detected" }
            return
        }

        // Build feature vector
        val features = FloatArray(126) { 0f }
        val handednessList = result.handednesses()
        for ((handIdx, landmarks) in landmarksList.withIndex()) {
            val handCategory = handednessList[handIdx][0]
            val offset = if (handCategory.categoryName() == "Left") 63 else 0
            for ((i, lm) in landmarks.withIndex()) {
                features[offset + i * 3] = lm.x()
                features[offset + i * 3 + 1] = lm.y()
                features[offset + i * 3 + 2] = lm.z()
            }
        }

        cameraExecutor.execute {
            try {
                val (label, confidence) = classifier?.classify(features) ?: Pair("Unknown", 0f)
                runOnUiThread {
                    binding.resultText.text = "$label (${String.format("%.2f", confidence)})"
                    if (label != lastLabel) {
                        clearAllGameControls()
                        mapLabelToGame(label)
                        lastLabel = label
                    } else {
                        mapLabelToGame(label) // continuous actions
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Classification failed", e)
            }
        }
    }

    /** Map classifier label to GameView functions */
    private fun mapLabelToGame(label: String) {
        val gameView = binding.gameView
        when (label) {
            "Right" -> gameView.startTurningRight(true)
            "Left" -> gameView.startTurningLeft(true)
            "Accelerate" -> gameView.startAccelerating(true)
            "Stop" -> clearAllGameControls()
            "Acc+Left" -> {
                gameView.startAccelerating(true)
                gameView.startTurningLeft(true)
            }
            "Acc+Right" -> {
                gameView.startAccelerating(true)
                gameView.startTurningRight(true)
            }
            "Stop+Left" -> {
                gameView.startBraking(true)
                gameView.startTurningLeft(true)
            }
            "Stop+Right" -> {
                gameView.startBraking(true)
                gameView.startTurningRight(true)
            }
            else -> clearAllGameControls()
        }
    }

    private fun clearAllGameControls() {
        val gameView = binding.gameView
        gameView.startAccelerating(false)
        gameView.startBraking(false)
        gameView.startTurningLeft(false)
        gameView.startTurningRight(false)
    }

    /** Touch buttons for manual control */
    private fun setupTouchControls() {
        val gameView = binding.gameView

        binding.btnAccelerate.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> gameView.startAccelerating(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> gameView.startAccelerating(false)
            }
            true
        }
        binding.btnDecelerate.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> gameView.startBraking(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> gameView.startBraking(false)
            }
            true
        }
        binding.btnLeft.setOnClickListener { gameView.moveLeft() }
        binding.btnRight.setOnClickListener { gameView.moveRight() }
    }

    /** Update speed text continuously */
    private fun startSpeedUpdater() {
        val gameView = binding.gameView
        Thread {
            try {
                while (true) {
                    runOnUiThread {
                        val maxSpeed = gameView.maxSpeed
                        val displaySpeed = (gameView.speed / maxSpeed) * 300
                        binding.speedText.text = "Speed: ${displaySpeed.toInt()} km/h"
                    }
                    Thread.sleep(50)
                }
            } catch (_: InterruptedException) {
            }
        }.start()
    }

    /** Camera setup */
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // Check available cameras
            var frontCameraAvailable = false
            var backCameraAvailable = false
            for (cameraId in cameraProvider.availableCameraInfos) {
                val cameraSelector = CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_FRONT).build()
                try {
                    cameraProvider.bindToLifecycle(this, cameraSelector) // just test bind
                    frontCameraAvailable = true
                    cameraProvider.unbindAll()
                } catch (_: Exception) {}

                val backSelector = CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build()
                try {
                    cameraProvider.bindToLifecycle(this, backSelector)
                    backCameraAvailable = true
                    cameraProvider.unbindAll()
                } catch (_: Exception) {}
            }

            // Determine which camera to use
            if (frontCameraAvailable) {
                // Ask user for front camera
                AlertDialog.Builder(this)
                    .setTitle("Camera Selection")
                    .setMessage("Front camera is available. Do you want to use it?")
                    .setPositiveButton("Yes") { _, _ ->
                        bindCamera(cameraProvider, CameraSelector.LENS_FACING_FRONT)
                    }
                    .setNegativeButton("No") { _, _ ->
                        if (backCameraAvailable) bindCamera(cameraProvider, CameraSelector.LENS_FACING_BACK)
                    }
                    .setCancelable(false)
                    .show()
            } else if (backCameraAvailable) {
                bindCamera(cameraProvider, CameraSelector.LENS_FACING_BACK)
            } else {
                binding.resultText.text = "No camera available"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    /** Binds camera with desired lens facing */
    private fun bindCamera(cameraProvider: ProcessCameraProvider, lensFacing: Int) {
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(binding.previewView.surfaceProvider)
        }
        val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()

        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
            val bitmap = imageProxy.toBitmap()
            if (bitmap != null && handLandmarker != null) {
                try {
                    val flippedBitmap = android.graphics.Bitmap.createBitmap(
                        bitmap, 0, 0, bitmap.width, bitmap.height,
                        android.graphics.Matrix().apply { preScale(-1f, 1f) }, true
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
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis)
        } catch (e: Exception) {
            Log.e(TAG, "Camera bind failed", e)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        handLandmarker?.close()
        classifier?.close()
    }
}
