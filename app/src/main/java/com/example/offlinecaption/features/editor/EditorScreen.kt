package com.example.offlinecaption.features.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinecaption.core.theme.VnBackground
import com.example.offlinecaption.core.theme.VnCyanAccent
import com.example.offlinecaption.core.theme.VnOutline
import com.example.offlinecaption.core.theme.VnOutlineLuminous
import com.example.offlinecaption.core.theme.VnPrimaryViolet
import com.example.offlinecaption.core.theme.VnSurface
import com.example.offlinecaption.core.theme.VnSurfaceElevated
import com.example.offlinecaption.core.theme.VnSurfaceVariant
import com.example.offlinecaption.core.theme.VnTextPrimary
import com.example.offlinecaption.core.theme.VnTextSecondary
import com.example.offlinecaption.core.theme.VnTextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val project = uiState.project

    Scaffold(
        containerColor = VnBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VnBackground),
                title = {
                    Text(
                        text = project?.name ?: "Editor",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary,
                        maxLines = 1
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
                },
                actions = {
                    IconButton(onClick = { /* Export configuration in export phase */ }) {
                        Icon(
                            imageVector = Icons.Default.IosShare,
                            contentDescription = "Export",
                            tint = VnCyanAccent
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
            // Media Preview Frame
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .border(1.dp, VnOutlineLuminous, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // VN Video Player Display Container
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(25.dp))
                                .background(VnPrimaryViolet.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Media3 ExoPlayer Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = VnTextSecondary
                        )
                    }

                    // Live Subtitle Overlay Preview
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(project?.style?.backgroundColorHex ?: 0x66000000))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "OFFLINE AI CAPTIONS LIVE PREVIEW",
                            color = Color(project?.style?.highlightColorHex ?: 0xFF00E5FF),
                            fontSize = (project?.style?.fontSizeSp ?: 20f).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Style Customization Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VnOutline, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = VnSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = null,
                                tint = VnCyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Font Scale",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = VnTextPrimary
                            )
                        }
                        Text(
                            text = "${project?.style?.fontSizeSp?.toInt() ?: 22} sp",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = VnCyanAccent
                        )
                    }
                    Slider(
                        value = project?.style?.fontSizeSp ?: 22f,
                        onValueChange = { newSize ->
                            project?.let {
                                viewModel.updateCaptionStyle(it.style.copy(fontSizeSp = newSize))
                            }
                        },
                        valueRange = 14f..36f,
                        steps = 22,
                        colors = SliderDefaults.colors(
                            thumbColor = VnCyanAccent,
                            activeTrackColor = VnPrimaryViolet
                        )
                    )
                }
            }

            // Segments Header
            Text(
                text = "Caption Segments (${project?.segments?.size ?: 0})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = VnTextPrimary
            )

            if (project?.segments.isNullOrEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, VnOutline, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = VnSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Captions Generated Yet",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VnTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Offline Whisper inference engine will extract words and timestamps in the speech recognition phase.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(project.segments, key = { it.id }) { seg ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, VnOutline, RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = VnSurface),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${seg.startMs}ms - ${seg.endMs}ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VnTextTertiary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = seg.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = VnTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
