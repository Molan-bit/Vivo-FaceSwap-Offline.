package com.molan.vivofaceswap

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.molan.vivofaceswap.ai.FaceDetectionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FaceSwapApp() }
    }
}

@Composable
private fun FaceSwapApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedImage by remember { mutableStateOf<Uri?>(null) }
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var detectionMessage by remember { mutableStateOf("Deteksi wajah belum dijalankan.") }
    var isDetecting by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImage = uri
        if (uri != null) {
            selectedVideo = null
            detectionMessage = "Media berubah. Jalankan deteksi wajah lagi."
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedVideo = uri
        if (uri != null) {
            selectedImage = null
            detectionMessage = "Media berubah. Jalankan deteksi wajah lagi."
        }
    }

    val previewUri = selectedImage ?: selectedVideo
    val previewBitmap by produceState<Bitmap?>(initialValue = null, key1 = previewUri) {
        value = null
        if (previewUri != null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    if (selectedImage != null) {
                        context.contentResolver.openInputStream(previewUri)?.use {
                            BitmapFactory.decodeStream(it)
                        }
                    } else {
                        val retriever = MediaMetadataRetriever()
                        try {
                            retriever.setDataSource(context, previewUri)
                            retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        } finally {
                            retriever.release()
                        }
                    }
                }.getOrNull()
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Vivo FaceSwap Offline", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Pilih foto atau video, lalu jalankan deteksi wajah secara offline.",
                    modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
                )

                Button(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pilih Foto") }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pilih Video") }

                Spacer(modifier = Modifier.height(20.dp))

                when {
                    previewUri == null -> Text("Belum ada media yang dipilih.")
                    previewBitmap != null -> {
                        Text(
                            if (selectedImage != null) "Pratinjau Foto" else "Pratinjau Video (frame pertama)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            bitmap = previewBitmap!!.asImageBitmap(),
                            contentDescription = "Pratinjau media terpilih",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Format: ${context.contentResolver.getType(previewUri).orEmpty().ifBlank { "tidak diketahui" }}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    else -> Text(
                        "Pratinjau tidak dapat dimuat. Coba pilih file lain.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    enabled = previewBitmap != null && !isDetecting,
                    onClick = {
                        val bitmap = previewBitmap ?: return@Button
                        coroutineScope.launch {
                            isDetecting = true
                            detectionMessage = "Sedang mendeteksi wajah..."
                            detectionMessage = try {
                                val faces = withContext(Dispatchers.Default) {
                                    FaceDetectionEngine(context).use { engine ->
                                        engine.detect(bitmap)
                                    }
                                }
                                if (faces.isEmpty()) {
                                    "Tidak ada wajah terdeteksi pada media ini."
                                } else {
                                    "Terdeteksi ${faces.size} wajah pada ${if (selectedImage != null) "foto" else "frame pertama video"}."
                                }
                            } catch (error: Exception) {
                                "Deteksi gagal: ${error.localizedMessage ?: "kesalahan tidak diketahui"}"
                            }
                            isDetecting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isDetecting) "Mendeteksi..." else "Deteksi Wajah")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(detectionMessage, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Video saat ini dianalisis dari frame pertama saja. Pemrosesan seluruh frame video akan dibuat pada tahap berikutnya.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Pemrosesan deteksi berjalan di perangkat. Gunakan media dan wajah orang yang memberi izin.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
