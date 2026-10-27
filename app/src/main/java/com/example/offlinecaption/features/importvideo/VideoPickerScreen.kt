package com.example.offlinecaption.features.importvideo

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinecaption.core.theme.VnBackground
import com.example.offlinecaption.core.theme.VnCyanAccent
import com.example.offlinecaption.core.theme.VnPrimaryViolet
import com.example.offlinecaption.core.theme.VnSuccess
import com.example.offlinecaption.core.theme.VnSurface
import com.example.offlinecaption.core.theme.VnSurfaceElevated
import com.example.offlinecaption.core.theme.VnSurfaceVariant
import com.example.offlinecaption.core.theme.VnTextPrimary
import com.example.offlinecaption.core.theme.VnTextSecondary
import com.example.offlinecaption.core.theme.VnTextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPickerScreen(
    onBack: () -> Unit,
    onVideoSelected: (uri: String, name: String) -> Unit,
    onVideoAndLanguageSelected: (uri: String, name: String, languageCode: String, modelId: String) -> Unit = { u, n, _, _ -> onVideoSelected(u, n) }
) {
    var manualUri by remember { mutableStateOf("") }
    var manualName by remember { mutableStateOf("") }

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
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VnBackground),
                title = {
                    Text(
                        text = "Select Video",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = VnTextPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Gallery Picker Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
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
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(VnPrimaryViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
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

            // Format Requirements Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = VnSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = VnCyanAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Video Specifications",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = VnTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FormatRequirementRow("Formats: MP4, MOV, MKV, WebM")
                        FormatRequirementRow("Audio Track: Stereo / Mono (Extracted at 16kHz)")
                        FormatRequirementRow("Processing: 100% on-device • Zero upload")
                    }
                }
            }

            // Quick Demo Samples Section
            item {
                Text(
                    text = "Or Choose a Demo Video",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VnTextPrimary
                )
            }

            item {
                DemoVideoTile(
                    title = "Test Hindi Reel (Phone Storage)",
                    specs = "1080x1920 • Hindi Speech • /sdcard/Download/test_hindi_reel.mp4",
                    onClick = {
                        selectedVideoUri = "/sdcard/Download/test_hindi_reel.mp4"
                        selectedVideoName = "Hindi Reel"
                        showLanguageBottomSheet = true
                    }
                )
            }

            item {
                DemoVideoTile(
                    title = "Tech Review Reel (Shorts 9:16)",
                    specs = "1080x1920 • 0:45 • English speech",
                    onClick = {
                        selectedVideoUri = "content://media/demo/tech_review_reel.mp4"
                        selectedVideoName = "Tech Review Reel"
                        showLanguageBottomSheet = true
                    }
                )
            }

            // Manual URI input fallback for testing or file paths
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = VnSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Custom File Path or Content URI",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = VnTextPrimary
                        )
                        OutlinedTextField(
                            value = manualName,
                            onValueChange = { manualName = it },
                            label = { Text("Project Name") },
                            placeholder = { Text("My Video") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VnCyanAccent,
                                unfocusedBorderColor = VnSurfaceElevated,
                                focusedTextColor = VnTextPrimary,
                                unfocusedTextColor = VnTextPrimary
                            ),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = manualUri,
                            onValueChange = { manualUri = it },
                            label = { Text("Content URI / File Path") },
                            placeholder = { Text("content://...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VnCyanAccent,
                                unfocusedBorderColor = VnSurfaceElevated,
                                focusedTextColor = VnTextPrimary,
                                unfocusedTextColor = VnTextPrimary
                            ),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                if (manualUri.isNotBlank()) {
                                    val name = manualName.ifBlank { "Custom Video" }
                                    selectedVideoUri = manualUri
                                    selectedVideoName = name
                                    showLanguageBottomSheet = true
                                }
                            },
                            enabled = manualUri.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VnPrimaryViolet),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Preview Video",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FormatRequirementRow(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircleOutline,
            contentDescription = null,
            tint = VnSuccess,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = VnTextSecondary
        )
    }
}

@Composable
private fun DemoVideoTile(
    title: String,
    specs: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = VnSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(VnSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Movie,
                    contentDescription = null,
                    tint = VnCyanAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = VnTextPrimary
                )
                Text(
                    text = specs,
                    style = MaterialTheme.typography.labelSmall,
                    color = VnTextTertiary
                )
            }
        }
    }
}
