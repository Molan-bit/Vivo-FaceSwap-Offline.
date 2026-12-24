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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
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
    var selectedImage by remember { mutableStateOf<Uri?>(null) }
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImage = uri
        if (uri != null) selectedVideo = null
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedVideo = uri
        if (uri != null) selectedImage = null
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
                    "Pilih foto atau video untuk melihat pratinjau sebelum diproses.",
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
                            if (selectedImage != null) "Pratinjau Foto" else "Pratinjau Video (gambar awal)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            bitmap = previewBitmap!!.asImageBitmap(),
                            contentDescription = "Pratinjau media terpilih",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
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
                Text(
                    "Pratinjau video menampilkan satu frame, bukan memutar seluruh video.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Aplikasi hanya mengakses media yang kamu pilih.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
