import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.molan.vivofaceswap"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.molan.vivofaceswap"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        noCompress += "tflite"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    // Face detection and future local model inference.
    implementation("com.google.mediapipe:tasks-vision:0.10.33")
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

val faceDetectorModel = layout.projectDirectory.file("src/main/assets/face_detection_short_range.tflite")
val downloadFaceDetectorModel = tasks.register("downloadFaceDetectorModel") {
    outputs.file(faceDetectorModel)
    onlyIf { !faceDetectorModel.asFile.exists() }
    doLast {
        val destination = faceDetectorModel.asFile
        destination.parentFile.mkdirs()
        val temporary = File(destination.absolutePath + ".tmp")
        try {
            uri("https://huggingface.co/litert-community/MediaPipe-FaceDetector-BlazeFace-Short-Range/resolve/main/blaze_face_short_range.tflite")
                .toURL().openStream().use { input ->
                    temporary.outputStream().use { output -> input.copyTo(output) }
                }
            val digest = MessageDigest.getInstance("SHA-256")
            val actualHash = temporary.inputStream().use { input ->
                val buffer = ByteArray(8192)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
                digest.digest().joinToString("") { "%02x".format(it) }
            }
            val expectedHash = "b4578f35940bf5a1a655214a1cce5cab13eba73c1297cd78e1a04c2380b0152f"
            check(actualHash == expectedHash) {
                "Face detector model checksum mismatch. Expected $expectedHash, got $actualHash"
            }
            temporary.copyTo(destination, overwrite = true)
        } finally {
            temporary.delete()
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn(downloadFaceDetectorModel)
}
