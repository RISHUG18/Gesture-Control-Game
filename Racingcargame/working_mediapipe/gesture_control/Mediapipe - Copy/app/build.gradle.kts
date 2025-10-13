plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.mediapipe"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mediapipe"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    aaptOptions {
        noCompress  += "tflite"
        noCompress  += "lite"
        noCompress  += "task"
    }
}

dependencies {

    // Compose BOM controls versions for all Compose artifacts
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))

    // Core Compose UI
    implementation("androidx.compose.ui:ui")

    // ✅ This brings in androidx.compose.ui.graphics.Color
    implementation("androidx.compose.ui:ui-graphics")

    // For @Preview and tooling
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Material3
    implementation("androidx.compose.material3:material3")

    implementation("androidx.activity:activity-ktx:1.9.2")
    // ✅ TensorFlow Lite core
    implementation ("org.tensorflow:tensorflow-lite:2.12.0")

    // ✅ GPU delegate (available on Maven)
    implementation ("org.tensorflow:tensorflow-lite-gpu:2.12.0")

    // ✅ (Optional) support libraries
    implementation ("org.tensorflow:tensorflow-lite-support:0.4.4")
    implementation ("org.tensorflow:tensorflow-lite-metadata:0.4.4")

    // ✅ MediaPipe Tasks
    implementation ("com.google.mediapipe:tasks-vision:0.10.14")

    // ✅ CameraX
    implementation ("androidx.camera:camera-core:1.4.2")
    implementation ("androidx.camera:camera-camera2:1.4.2")
    implementation ("androidx.camera:camera-lifecycle:1.4.2")
    implementation ("androidx.camera:camera-view:1.4.2")
    implementation(libs.litert.gpu.api)
}

