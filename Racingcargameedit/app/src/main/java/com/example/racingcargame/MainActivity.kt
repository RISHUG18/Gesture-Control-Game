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
import com.google.mediapipe.tasks.core.Delegate
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import com.qualcomm.qti.QnnDelegate
import java.io.FileInputStream
import java.nio.channels.FileChannel


class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private var handLandmarker: HandLandmarker? = null
    private lateinit var cameraExecutor: ExecutorService

    // These are all correct
    private var handDetectorInterpreter: Interpreter? = null
    private var handLandmarkInterpreter: Interpreter? = null
    private var qnnHandPipeline: QnnHandPipeline? = null
    private var classifier: GestureClassifier? = null

    // ... (Companion Object is correct) ...
    companion object {
        const val EXTRA_DELEGATE = "EXTRA_DELEGATE"
        const val EXTRA_CAMERA = "EXTRA_CAMERA"
        const val EXTRA_FLIP_CAMERA = "EXTRA_FLIP_CAMERA"
        const val DELEGATE_CPU = 0
        const val DELEGATE_GPU = 1
        const val DELEGATE_NPU = 2
        const val DELEGATE_QNN = 3
        const val CAMERA_FRONT = 0
        const val CAMERA_BACK = 1
        private const val TAG = "HandGestureGame"
    }

    private var selectedDelegate: Int = DELEGATE_NPU
    private val TAG = "HandGestureGame"
    private var selectedCamera: Int = CAMERA_FRONT
    private var shouldFlipCamera: Boolean = true
    private var lastLabel: String = "NONE"

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera()
            else binding.resultText.text = "Camera permission required"
        }

    // ... (onCreate is correct) ...
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        cameraExecutor = Executors.newSingleThreadExecutor()
        try {
            classifier = GestureClassifier(applicationContext, "gesture.tflite", "labels.txt")
            Log.d(TAG, "GestureClassifier loaded")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load classifier", e)
            binding.resultText.text = "Classifier init failed: ${e.localizedMessage}"
        }
        setupTouchControls()
        startSpeedUpdater()
        setupHandLandmarker()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }


    /** MediaPipe HandLandmarker setup */
    private fun setupHandLandmarker() {
        // --- MODIFICATION 1: ADD qnnHandPipeline = null ---
        handLandmarker?.close()
        handLandmarker = null
        handDetectorInterpreter?.close()
        handDetectorInterpreter = null
        handLandmarkInterpreter?.close()
        handLandmarkInterpreter = null
        qnnHandPipeline = null // <-- YOU MISSED THIS
        // --- END MODIFICATION ---

        try {
            when (selectedDelegate) {
                DELEGATE_CPU, DELEGATE_GPU, DELEGATE_NPU -> {
                    // ... (Your original .task code is correct) ...
                    Log.d(TAG, "Using MediaPipe .task library for CPU/GPU/NNAPI")
                    val baseOptionsBuilder = BaseOptions.builder()
                        .setModelAssetPath("hand_landmarker.task")

                    if (selectedDelegate == DELEGATE_CPU) {
                        baseOptionsBuilder.setDelegate(Delegate.CPU)
                        Log.d(TAG, "MediaPipe delegate set to CPU")
                    } else if (selectedDelegate == DELEGATE_GPU) {
                        baseOptionsBuilder.setDelegate(Delegate.GPU)
                        Log.d(TAG, "MediaPipe delegate set to GPU")
                    } else {
                        Log.d(TAG, "MediaPipe delegate set to Automatic (Default/NNAPI)")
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
                    Log.d(TAG, "HandLandmarker (.task) initialized")
                }

                DELEGATE_QNN -> {
                    // --- MODIFICATION 2: INITIALIZE THE QNN PIPELINE ---
                    // This is the block you were missing.
                    Log.i(TAG, "Initializing custom QNN Interpreters for Hand Detection.")

                    // 1. Create the interpreters
                    handDetectorInterpreter = createQnnInterpreter("mediapipe_hand-handdetector.tflite")
                    handLandmarkInterpreter = createQnnInterpreter("mediapipe_hand-handlandmarkdetector.tflite")

                    // 2. Create the pipeline manager
                    qnnHandPipeline = QnnHandPipeline(
                        applicationContext,
                        handDetectorInterpreter!!,
                        handLandmarkInterpreter!!
                    )

                    Log.i(TAG, "QNN Hand Pipeline initialized successfully.")
                    // --- END MODIFICATION ---
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "HandLandmarker init failed", e)
            binding.resultText.text = "HandLandmarker init failed: ${e.localizedMessage}"
        }
    }

    // ... (createQnnInterpreter is correct) ...
    private fun createQnnInterpreter(modelPath: String): Interpreter {
        val qnnOptions = QnnDelegate.Options()
        // --- CORRECT ---
        qnnOptions.setBackendType(QnnDelegate.Options.BackendType.HTP_BACKEND)
        qnnOptions.setLogLevel(QnnDelegate.Options.LogLevel.LOG_LEVEL_WARN)
        qnnOptions.setSkelLibraryDir(applicationInfo.nativeLibraryDir)

        val qnnDelegate: QnnDelegate
        try {
            qnnDelegate = QnnDelegate(qnnOptions)
        } catch (e: UnsupportedOperationException) {
            Log.e(TAG, "Failed to create QNN Delegate: ${e.message}", e)
            throw e
        }

        val interpreterOptions = Interpreter.Options()
        interpreterOptions.addDelegate(qnnDelegate)
        interpreterOptions.numThreads = 4

        Log.i(TAG, "Attempting to initialize QNN Interpreter for: $modelPath")
        val assetFileDescriptor = assets.openFd(modelPath)
        val fileInputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = fileInputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        val modelBuffer = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
        val interpreter = Interpreter(modelBuffer, interpreterOptions)
        Log.i(TAG, "Successfully initialized QNN Interpreter for: $modelPath")
        fileInputStream.close()
        assetFileDescriptor.close()
        return interpreter
    }

    // ... (processLandmarks is correct) ...
    private fun processLandmarks(result: HandLandmarkerResult) {
        val landmarksList = result.landmarks()
        if (landmarksList.isEmpty()) {
            runOnUiThread { mapLabelToGame("Stop") }
            runOnUiThread { binding.resultText.text = "No hands detected" }
            return
        }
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

    // ... (processQnnResult is correct) ...
    private fun processQnnResult(results: List<HandLandmarkResult>) {
        if (results.isEmpty()) {
            runOnUiThread { mapLabelToGame("Stop") }
            runOnUiThread { binding.resultText.text = "No hands detected (QNN)" }
            return
        }
        val features = FloatArray(126) { 0f }
        var leftHandProcessed = false
        var rightHandProcessed = false
        for (hand in results) {
            val isRightHand = hand.handedness
            val landmarks = hand.landmarks
            if (isRightHand && !rightHandProcessed) {
                landmarks.copyInto(features, destinationOffset = 0)
                rightHandProcessed = true
            } else if (!isRightHand && !leftHandProcessed) {
                landmarks.copyInto(features, destinationOffset = 63)
                leftHandProcessed = true
            }
            if (leftHandProcessed && rightHandProcessed) break
        }
        cameraExecutor.execute {
            try {
                val (label, confidence) = classifier?.classify(features) ?: Pair("Unknown", 0f)
                runOnUiThread {
                    binding.resultText.text = "$label (${String.format("%.2f", confidence)}) [QNN]"
                    if (label != lastLabel) {
                        clearAllGameControls()
                        mapLabelToGame(label)
                        lastLabel = label
                    } else {
                        mapLabelToGame(label)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Classification failed (QNN)", e)
            }
        }
    }


    // ... (mapLabelToGame, clearAllGameControls, setupTouchControls, startSpeedUpdater, startCamera are all correct) ...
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

    private fun startSpeedUpdater() {
        val gameView = binding.gameView
        lifecycleScope.launch(Dispatchers.Default) {
            try {
                while (isActive) {
                    val maxSpeed = gameView.maxSpeed
                    val displaySpeed = (gameView.speed / maxSpeed) * 300
                    val speedString = "Speed: ${displaySpeed.toInt()} km/h"
                    withContext(Dispatchers.Main) {
                        binding.speedText.text = speedString
                    }
                    delay(50)
                }
            } catch (e: CancellationException) {
                Log.d(TAG, "SpeedUpdater coroutine cancelled.")
            }
        }
        selectedDelegate = intent.getIntExtra(EXTRA_DELEGATE, DELEGATE_NPU)
        selectedCamera = intent.getIntExtra(EXTRA_CAMERA, CAMERA_FRONT)
        shouldFlipCamera = intent.getBooleanExtra(EXTRA_FLIP_CAMERA, true)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val lensFacing = if (selectedCamera == CAMERA_BACK) {
                CameraSelector.LENS_FACING_BACK
            } else {
                CameraSelector.LENS_FACING_FRONT
            }
            bindCamera(cameraProvider, lensFacing)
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

        // --- MODIFICATION 3: THIS IS THE CORRECT ANALYZER BLOCK ---
        // You were missing the entire "else if (qnnHandPipeline != null)" block
        imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
            val bitmap = imageProxy.toBitmap()
            val timestamp = System.currentTimeMillis()

            // Conditionally flip the image
            val bitmapToProcess: Bitmap
            if (shouldFlipCamera) {
                bitmapToProcess = android.graphics.Bitmap.createBitmap(
                    bitmap, 0, 0, bitmap.width, bitmap.height,
                    android.graphics.Matrix().apply { preScale(-1f, 1f) }, true
                )
            } else {
                bitmapToProcess = bitmap
            }

            try {
                // PATH 1: Existing MediaPipe .task library
                if (handLandmarker != null) {
                    val mpImage: MPImage = BitmapImageBuilder(bitmapToProcess).build()
                    handLandmarker?.detectAsync(mpImage, timestamp)
                }
                // PATH 2: NEW QNN Interpreter pipeline
                else if (qnnHandPipeline != null) {

                    // Run our full custom pipeline
                    val qnnResults = qnnHandPipeline!!.process(bitmapToProcess)

                    // Process the results
                    processQnnResult(qnnResults)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Image processing error", e)
            } finally {
                // This MUST be in a finally block
                imageProxy.close()
                // We must manually recycle the flipped bitmap if we created one
                if (shouldFlipCamera && !bitmapToProcess.isRecycled) {
                    bitmapToProcess.recycle()
                }
            }
        }
        // --- END MODIFICATION ---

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
        classifier?.close()

        // --- MODIFICATION 4: CLOSE ALL INTERPRETERS ---
        // You were missing the last two lines
        handLandmarker?.close()
        handDetectorInterpreter?.close()
        handLandmarkInterpreter?.close()
        // --- END MODIFICATION ---
    }
}