package com.example.racingcargame

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.racingcargame.databinding.ActivityConfigBinding // Make sure this import is correct

class ConfigActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConfigBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Setup view binding
        binding = ActivityConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set the click listener for our start button
        binding.btnStartGame.setOnClickListener {
            startGame()
        }
    }

    private fun startGame() {
        // Create an Intent to launch MainActivity
        val intent = Intent(this, MainActivity::class.java).apply {

            // 1. Get the selected delegate
            val delegate = when (binding.radioGroupDelegate.checkedRadioButtonId) {
                R.id.radioCpu -> DELEGATE_CPU
                R.id.radioGpu -> DELEGATE_GPU
                R.id.radioQnn -> DELEGATE_QNN // <-- ADD THIS LINE
                else -> DELEGATE_NPU // Default to NPU
            }

            // 2. Get the selected camera
            val camera = when (binding.radioGroupCamera.checkedRadioButtonId) {
                R.id.radioBackCamera -> CAMERA_BACK
                else -> CAMERA_FRONT // Default to Front
            }

            // 3. Get the camera flip setting
            val flipCamera = binding.switchFlipCamera.isChecked

            // 4. Put all these settings into the Intent as "extras"
            // These extras will be read by MainActivity
            putExtra(EXTRA_DELEGATE, delegate)
            putExtra(EXTRA_CAMERA, camera)
            putExtra(EXTRA_FLIP_CAMERA, flipCamera)
        }

        // Launch MainActivity
        startActivity(intent)

        // Finish this ConfigActivity so the user can't go "back" to it
        finish()
    }

    // We need to define the "keys" for our extras
    // We'll also define the values for camera/delegate choices
    // MainActivity will use these same definitions
    companion object {
        // Keys for Intent Extras
        const val EXTRA_DELEGATE = "EXTRA_DELEGATE"
        const val EXTRA_CAMERA = "EXTRA_CAMERA"
        const val EXTRA_FLIP_CAMERA = "EXTRA_FLIP_CAMERA"

        // Values for Delegate
        const val DELEGATE_CPU = 0
        const val DELEGATE_GPU = 1
        const val DELEGATE_NPU = 2
        const val DELEGATE_QNN = 3 // <-- ADD THIS LINE

        // Values for Camera
        const val CAMERA_FRONT = 0
        const val CAMERA_BACK = 1

        private const val TAG = "HandGestureGame" // (In MainActivity)
    }
}