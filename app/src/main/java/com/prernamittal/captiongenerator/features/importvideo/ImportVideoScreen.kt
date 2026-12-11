package com.prernamittal.captiongenerator.features.importvideo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VideoFile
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
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.VnBackground
import com.prernamittal.captiongenerator.core.theme.VnCyanAccent
import com.prernamittal.captiongenerator.core.theme.VnOutline
import com.prernamittal.captiongenerator.core.theme.VnOutlineLuminous
import com.prernamittal.captiongenerator.core.theme.VnPrimaryViolet
import com.prernamittal.captiongenerator.core.theme.VnSuccess
import com.prernamittal.captiongenerator.core.theme.VnSurface
import com.prernamittal.captiongenerator.core.theme.VnSurfaceVariant
import com.prernamittal.captiongenerator.core.theme.VnTextPrimary
import com.prernamittal.captiongenerator.core.theme.VnTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportVideoScreen(
    onBack: () -> Unit,
    onCreateProject: (name: String, sourceUri: String) -> Unit
) {
    var projectName by remember { mutableStateOf("") }
    var videoUri by remember { mutableStateOf("content://media/external/video/media/sample_clip.mp4") }

    Scaffold(
        containerColor = VnBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VnBackground),
                title = {
                    Text(
                        text = "Import Video",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = VnTextPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VnSurfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryButtonColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoFile,
                            contentDescription = null,
                            tint = TextAndIconWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Media Processing Pipeline",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VnTextPrimary
                        )
                        Text(
                            text = "Supports MP4, MOV, MKV, WebM. Audio will be extracted at 16kHz Mono for speech recognition.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnTextSecondary
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VnSurface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Project Configuration",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )

                    OutlinedTextField(
                        value = projectName,
                        onValueChange = { projectName = it },
                        label = { Text("Project Title") },
                        placeholder = { Text("e.g. Travel Vlog Episode 1") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VnCyanAccent,
                            unfocusedBorderColor = VnOutline,
                            focusedTextColor = VnTextPrimary,
                            unfocusedTextColor = VnTextPrimary
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = videoUri,
                        onValueChange = { videoUri = it },
                        label = { Text("Source Video URI") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VnCyanAccent,
                            unfocusedBorderColor = VnOutline,
                            focusedTextColor = VnTextPrimary,
                            unfocusedTextColor = VnTextPrimary
                        ),
                        singleLine = true
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = VnSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "On-Device Storage • No Network Required",
                            style = MaterialTheme.typography.labelSmall,
                            color = VnSuccess
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val name = projectName.ifBlank { "New Project" }
                    onCreateProject(name, videoUri)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VnPrimaryViolet),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Initialize Project in Local DB",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}
