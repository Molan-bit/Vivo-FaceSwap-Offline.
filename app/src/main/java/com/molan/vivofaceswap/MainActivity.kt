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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
    var sourceFaceUri by remember { mutableStateOf<Uri?>(null) }
    var targetVideoUri by remember { mutableStateOf<Uri?>(null) }
    var detectionMessage by remember { mutableStateOf("Pilih foto wajah sumber dan video target terlebih dahulu.") }
    var isDetecting by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        sourceFaceUri = uri
        detectionMessage = if (uri != null) {
            "Foto sumber berubah. Periksa pilihan media lalu jalankan deteksi lagi."
        } else {
            "Pemilihan foto sumber dibatalkan."
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        targetVideoUri = uri
        detectionMessage = if (uri != null) {
            "Video target berubah. Periksa pilihan media lalu jalankan deteksi lagi."
        } else {
            "Pemilihan video target dibatalkan."
        }
    }

    val sourceBitmap by produceState<Bitmap?>(initialValue = null, key1 = sourceFaceUri) {
        value = null
        val uri = sourceFaceUri
        if (uri != null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }.getOrNull()
            }
        }
    }

    val targetFrameBitmap by produceState<Bitmap?>(initialValue = null, key1 = targetVideoUri) {
        value = null
        val uri = targetVideoUri
        if (uri != null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, uri)
                        retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    } finally {
                        retriever.release()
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
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Vivo FaceSwap Offline", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Pilih foto untuk identitas wajah sumber, lalu pilih video yang wajahnya akan diganti.",
                    modifier = Modifier.padding(top = 12.dp, bottom = 20.dp)
                )

                Text("1. Foto Wajah Sumber", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Gunakan foto wajah yang jelas dan menghadap kamera.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
                Button(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pilih Foto Wajah") }

                MediaPreview(
                    bitmap = sourceBitmap,
                    emptyMessage = if (sourceFaceUri == null) "Belum ada foto wajah sumber." else "Pratinjau foto tidak dapat dimuat."
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text("2. Video Target", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Video ini akan menjadi media hasil setelah mesin Face Swap ditambahkan.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
                Button(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pilih Video Target") }

                MediaPreview(
                    bitmap = targetFrameBitmap,
                    emptyMessage = if (targetVideoUri == null) "Belum ada video target." else "Frame video tidak dapat dimuat.",
                    caption = "Pratinjau Video (frame pertama)"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    enabled = sourceBitmap != null && targetFrameBitmap != null && !isDetecting,
                    onClick = {
                        val source = sourceBitmap ?: return@Button
                        val target = targetFrameBitmap ?: return@Button
                        coroutineScope.launch {
                            isDetecting = true
                            detectionMessage = "Sedang mendeteksi wajah pada foto dan video..."
                            detectionMessage = try {
                                val counts = withContext(Dispatchers.Default) {
                                    FaceDetectionEngine(context).use { engine ->
                                        engine.detect(source).size to engine.detect(target).size
                                    }
                                }
                                "Deteksi selesai: ${counts.first} wajah pada foto sumber dan ${counts.second} wajah pada frame pertama video."
                            } catch (error: Exception) {
                                "Deteksi gagal: ${error.localizedMessage ?: "kesalahan tidak diketahui"}"
                            }
                            isDetecting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isDetecting) "Mendeteksi..." else "Deteksi Kedua Media")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(detectionMessage, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Tahap ini baru menyiapkan dua input dan memeriksa wajah pada foto serta frame pertama video. Penggantian wajah dan ekspor MP4 belum tersedia karena model Face Swap belum diintegrasikan.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Pemrosesan deteksi berjalan di perangkat. Gunakan foto dan video yang Anda miliki atau yang digunakan dengan izin pemiliknya.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun MediaPreview(
    bitmap: Bitmap?,
    emptyMessage: String,
    caption: String = "Pratinjau Foto"
) {
    Spacer(modifier = Modifier.height(10.dp))
    if (bitmap != null) {
        Text(caption, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = caption,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentScale = ContentScale.Fit
        )
    } else {
        Text(emptyMessage, style = MaterialTheme.typography.bodySmall)
    }
}
