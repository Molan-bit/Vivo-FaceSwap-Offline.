package com.molan.vivofaceswap.ai

import android.content.Context
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.io.File
import java.io.FileOutputStream

/**
 * Small offline ONNX Runtime wrapper.
 *
 * Put a validated .onnx file in app/src/main/assets/models before loading it.
 * This class deliberately does not assume any particular FaceSwap model's
 * tensor names, shapes, preprocessing, or output format.
 */
class OnnxModelRunner(context: Context) : AutoCloseable {
    private val appContext = context.applicationContext
    private val environment: OrtEnvironment = OrtEnvironment.getEnvironment()
    private var session: OrtSession? = null

    fun isModelAvailable(assetName: String): Boolean =
        runCatching {
            appContext.assets.open("models/$assetName").use { true }
        }.getOrDefault(false)

    @Synchronized
    fun loadModel(assetName: String) {
        require(assetName.endsWith(".onnx", ignoreCase = true)) {
            "Model harus berupa file .onnx"
        }

        val assetPath = "models/$assetName"
        val modelFile = File(appContext.cacheDir, assetName)

        appContext.assets.open(assetPath).use { input ->
            FileOutputStream(modelFile).use { output -> input.copyTo(output) }
        }

        val options = OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(2)
            setInterOpNumThreads(1)
        }

        val newSession = environment.createSession(modelFile.absolutePath, options)
        session?.close()
        session = newSession
        options.close()
    }

    fun inputNames(): Set<String> =
        checkNotNull(session) { "Model belum dimuat" }.inputNames

    fun outputNames(): Set<String> =
        checkNotNull(session) { "Model belum dimuat" }.outputNames

    /**
     * The caller owns and must close the returned Result and all input tensors.
     * Input tensors must match the selected model's documented names and shapes.
     */
    fun run(inputs: Map<String, OnnxTensor>): OrtSession.Result =
        checkNotNull(session) { "Model belum dimuat" }.run(inputs)

    override fun close() {
        session?.close()
        session = null
    }
}
