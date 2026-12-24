package com.molan.vivofaceswap

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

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

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Vivo FaceSwap Offline",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    "Pilih foto sumber atau video dari galeri. Pemrosesan FaceSwap akan ditambahkan pada tahap berikutnya.",
                    modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
                )

                Button(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pilih Foto")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pilih Video")
                }

                Spacer(modifier = Modifier.height(24.dp))

                when {
                    selectedImage != null -> {
                        Text("Foto terpilih", style = MaterialTheme.typography.titleMedium)
                        Text(
                            selectedImage?.lastPathSegment ?: "Foto berhasil dipilih",
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            "Format: ${context.contentResolver.getType(selectedImage!!).orEmpty().ifBlank { "tidak diketahui" }}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    selectedVideo != null -> {
                        Text("Video terpilih", style = MaterialTheme.typography.titleMedium)
                        Text(
                            selectedVideo?.lastPathSegment ?: "Video berhasil dipilih",
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            "Format: ${context.contentResolver.getType(selectedVideo!!).orEmpty().ifBlank { "tidak diketahui" }}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    else -> {
                        Text(
                            "Belum ada media yang dipilih.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Privasi: aplikasi hanya meminta akses ke media yang kamu pilih melalui pemilih media Android.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
