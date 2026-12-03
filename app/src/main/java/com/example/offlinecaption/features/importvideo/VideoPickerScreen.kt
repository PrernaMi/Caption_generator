package com.example.offlinecaption.features.importvideo

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.offlinecaption.R
import com.example.offlinecaption.core.theme.VnBackground
import com.example.offlinecaption.core.theme.VnSurfaceVariant
import com.example.offlinecaption.core.theme.VnTextPrimary
import com.example.offlinecaption.core.theme.VnTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPickerScreen(
    onBack: () -> Unit,
    onVideoSelected: (uri: String, name: String) -> Unit,
    onVideoAndLanguageSelected: (uri: String, name: String, languageCode: String, modelId: String) -> Unit = { u, n, _, _ -> onVideoSelected(u, n) }
) {
    var selectedVideoUri by remember { mutableStateOf<String?>(null) }
    var selectedVideoName by remember { mutableStateOf<String?>(null) }
    var showLanguageBottomSheet by remember { mutableStateOf(false) }

    // Android Photo Picker Launcher for Video
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val name = "Video_${System.currentTimeMillis() % 10000}.mp4"
            selectedVideoUri = uri.toString()
            selectedVideoName = name
            showLanguageBottomSheet = true
        }
    }

    if (showLanguageBottomSheet && selectedVideoUri != null) {
        com.example.offlinecaption.features.languages.LanguageSetupBottomSheet(
            onDismiss = { showLanguageBottomSheet = false },
            onProcessVideo = { langCode, modelId ->
                showLanguageBottomSheet = false
                val vUri = selectedVideoUri ?: return@LanguageSetupBottomSheet
                val vName = selectedVideoName ?: "Video.mp4"
                onVideoAndLanguageSelected(vUri, vName, langCode, modelId)
            }
        )
    }

    Scaffold(
        containerColor = VnBackground,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = VnBackground),
                title = {
                    Text(
                        text = "Select Video",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Main Gallery Picker Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        pickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                colors = CardDefaults.cardColors(containerColor = VnSurfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.folder),
                        contentDescription = "Choose video",
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Choose from Device Gallery",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Supports MP4, MOV, MKV, WebM up to 4K",
                        style = MaterialTheme.typography.bodySmall,
                        color = VnTextSecondary
                    )
                }
            }
        }
    }
}
