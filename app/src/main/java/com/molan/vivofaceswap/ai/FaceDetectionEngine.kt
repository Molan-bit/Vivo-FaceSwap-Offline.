package com.molan.vivofaceswap.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facedetector.FaceDetector

data class DetectedFace(
    val bounds: RectF
)

/**
 * On-device face detector using the bundled MediaPipe BlazeFace short-range model.
 * The model is downloaded during build and SHA-256 checked by app/build.gradle.kts.
 */
class FaceDetectionEngine(context: Context) : AutoCloseable {
    private val detector: FaceDetector

    init {
        val options = FaceDetector.FaceDetectorOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("face_detection_short_range.tflite")
                    .build()
            )
            .setRunningMode(RunningMode.IMAGE)
            .setMinDetectionConfidence(0.5f)
            .build()

        detector = FaceDetector.createFromOptions(context.applicationContext, options)
    }

    fun detect(bitmap: Bitmap): List<DetectedFace> {
        require(bitmap.width > 0 && bitmap.height > 0) { "Gambar kosong atau tidak valid." }
        val image = BitmapImageBuilder(bitmap).build()
        return detector.detect(image).detections().map { detection ->
            DetectedFace(RectF(detection.boundingBox()))
        }
    }

    override fun close() {
        detector.close()
    }
}
