package com.molan.vivofaceswap.ai

import android.graphics.Bitmap

/**
 * Contract for a future on-device face replacement backend.
 *
 * This is an interface only: no face-swap model is bundled or invoked yet.
 * A concrete implementation must validate its model license, tensor shapes, input
 * normalization, memory use, and device performance before it can be enabled.
 */
interface FaceSwapEngine : AutoCloseable {
    /**
     * Replaces the selected target face using the identity from sourceFace.
     * Implementations must run locally, respect cancellation, and not mutate inputs.
     */
    suspend fun swap(
        sourceFace: Bitmap,
        targetImage: Bitmap,
        options: FaceSwapOptions = FaceSwapOptions()
    ): Bitmap
}

/** Controls for a future face-swap implementation. */
data class FaceSwapOptions(
    /** Zero-based index after target-face detection and ordering. */
    val targetFaceIndex: Int = 0,
    /** Maximum working-image dimension to limit peak RAM on mid-range phones. */
    val maxWorkingDimension: Int = 1024,
    /** Whether the backend should preserve the target image dimensions on output. */
    val preserveTargetDimensions: Boolean = true
) {
    init {
        require(targetFaceIndex >= 0) { "targetFaceIndex must be zero or greater." }
        require(maxWorkingDimension in 256..2048) {
            "maxWorkingDimension must be between 256 and 2048."
        }
    }
}