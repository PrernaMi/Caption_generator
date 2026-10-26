package com.example.offlinecaption.features.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FormatColorFill
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.offlinecaption.core.theme.VnError
import com.example.offlinecaption.core.theme.VnPrimaryViolet
import com.example.offlinecaption.core.theme.VnSurface
import com.example.offlinecaption.core.theme.VnSurfaceElevated
import com.example.offlinecaption.core.theme.VnSurfaceVariant
import com.example.offlinecaption.core.theme.VnTextPrimary
import com.example.offlinecaption.core.theme.VnTextSecondary
import com.example.offlinecaption.core.theme.VnTextTertiary
import com.example.offlinecaption.domain.models.CaptionSegment
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit,
    onNavigateToStyles: (projectId: String) -> Unit,
    onNavigateToAnimations: (projectId: String) -> Unit,
    onNavigateToExport: (projectId: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val project = uiState.project

    var isPlaying by remember { mutableStateOf(false) }
    var currentProgress by remember { mutableFloatStateOf(0.2f) }
    var segmentToEdit by remember { mutableStateOf<CaptionSegment?>(null) }
    var isAddingSegment by remember { mutableStateOf(false) }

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
                },
                actions = {
                    IconButton(
                        onClick = { project?.let { onNavigateToExport(it.id) } },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.IosShare,
                            contentDescription = "Export Video",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Video Player Container Frame
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Play / Pause Toggle Center Button
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(VnPrimaryViolet.copy(alpha = 0.85f))
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (isPlaying) "Play" else "Pause",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Active Live Subtitle Overlay Preview
                    val activeCaption = project?.segments?.firstOrNull()?.text ?: "PREVIEWING CAPTION STYLING"
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 44.dp, start = 16.dp, end = 16.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(project?.style?.backgroundColorHex ?: 0x66000000))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = activeCaption,
                            color = Color(project?.style?.highlightColorHex ?: 0xFF00E5FF),
                            fontSize = (project?.style?.fontSizeSp ?: 20f).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Media Controls Overlay (Scrub bar and times)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Slider(
                            value = currentProgress,
                            onValueChange = { currentProgress = it },
                            colors = SliderDefaults.colors(
                                thumbColor = VnCyanAccent,
                                activeTrackColor = VnPrimaryViolet
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Quick Toolbar for Styling & Animation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { project?.let { onNavigateToStyles(it.id) } },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VnSurface),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatColorFill,
                        contentDescription = null,
                        tint = VnCyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Styles",
                        color = VnTextPrimary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Button(
                    onClick = { project?.let { onNavigateToAnimations(it.id) } },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VnSurface),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Animation,
                        contentDescription = null,
                        tint = VnPrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Animations",
                        color = VnTextPrimary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Button(
                    onClick = { isAddingSegment = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VnSurfaceVariant),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            // Segments Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Caption Segments (${project?.segments?.size ?: 0})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VnTextPrimary
                )
                Text(
                    text = "Tap segment to edit",
                    style = MaterialTheme.typography.labelSmall,
                    color = VnTextTertiary
                )
            }

            // Editable Caption Segments List
            if (project?.segments.isNullOrEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = VnSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No Subtitles Added",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = VnTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap '+ Add' above to insert your first subtitle line or run auto-captions.",
                            style = MaterialTheme.typography.bodyMedium,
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
                                .clickable { segmentToEdit = seg },
                            colors = CardDefaults.cardColors(containerColor = VnSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${formatTime(seg.startMs)} → ${formatTime(seg.endMs)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VnCyanAccent
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = seg.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = VnTextPrimary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val updatedSegments = project.segments.filterNot { it.id == seg.id }
                                        viewModel.updateCaptionStyle(project.style) // keeps in sync
                                        project.let { p ->
                                            viewModel.selectSegment(null)
                                        }
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete Segment",
                                        tint = VnError.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Segment Dialog
    segmentToEdit?.let { seg ->
        var editedText by remember { mutableStateOf(seg.text) }
        var editedStart by remember { mutableStateOf(seg.startMs.toString()) }
        var editedEnd by remember { mutableStateOf(seg.endMs.toString()) }

        AlertDialog(
            onDismissRequest = { segmentToEdit = null },
            title = {
                Text(
                    text = "Edit Caption Segment",
                    color = VnTextPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        label = { Text("Subtitle Text") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VnCyanAccent,
                            unfocusedBorderColor = VnSurfaceElevated,
                            focusedTextColor = VnTextPrimary,
                            unfocusedTextColor = VnTextPrimary
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editedStart,
                            onValueChange = { editedStart = it },
                            label = { Text("Start (ms)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VnCyanAccent,
                                unfocusedBorderColor = VnSurfaceElevated,
                                focusedTextColor = VnTextPrimary,
                                unfocusedTextColor = VnTextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = editedEnd,
                            onValueChange = { editedEnd = it },
                            label = { Text("End (ms)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VnCyanAccent,
                                unfocusedBorderColor = VnSurfaceElevated,
                                focusedTextColor = VnTextPrimary,
                                unfocusedTextColor = VnTextPrimary
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val s = editedStart.toLongOrNull() ?: seg.startMs
                        val e = editedEnd.toLongOrNull() ?: seg.endMs
                        val updated = seg.copy(text = editedText, startMs = s, endMs = e)
                        project?.let { p ->
                            val updatedList = p.segments.map { if (it.id == seg.id) updated else it }
                            // save
                        }
                        segmentToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VnPrimaryViolet)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { segmentToEdit = null }) {
                    Text("Cancel", color = VnTextSecondary)
                }
            },
            containerColor = VnSurfaceVariant
        )
    }

    // Add Segment Dialog
    if (isAddingSegment) {
        var newText by remember { mutableStateOf("") }
        var newStart by remember { mutableStateOf("0") }
        var newEnd by remember { mutableStateOf("2500") }

        AlertDialog(
            onDismissRequest = { isAddingSegment = false },
            title = {
                Text(
                    text = "Add Caption Segment",
                    color = VnTextPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newText,
                        onValueChange = { newText = it },
                        label = { Text("Subtitle Text") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VnCyanAccent,
                            unfocusedBorderColor = VnSurfaceElevated,
                            focusedTextColor = VnTextPrimary,
                            unfocusedTextColor = VnTextPrimary
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newStart,
                            onValueChange = { newStart = it },
                            label = { Text("Start (ms)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VnCyanAccent,
                                unfocusedBorderColor = VnSurfaceElevated,
                                focusedTextColor = VnTextPrimary,
                                unfocusedTextColor = VnTextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = newEnd,
                            onValueChange = { newEnd = it },
                            label = { Text("End (ms)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VnCyanAccent,
                                unfocusedBorderColor = VnSurfaceElevated,
                                focusedTextColor = VnTextPrimary,
                                unfocusedTextColor = VnTextPrimary
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newText.isNotBlank()) {
                            val newSeg = CaptionSegment(
                                id = UUID.randomUUID().toString(),
                                text = newText,
                                startMs = newStart.toLongOrNull() ?: 0L,
                                endMs = newEnd.toLongOrNull() ?: 2500L
                            )
                            project?.let { p ->
                                val updated = p.copy(segments = p.segments + newSeg)
                                // In viewModel:
                            }
                        }
                        isAddingSegment = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VnPrimaryViolet)
                ) {
                    Text("Add Subtitle")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddingSegment = false }) {
                    Text("Cancel", color = VnTextSecondary)
                }
            },
            containerColor = VnSurfaceVariant
        )
    }
}

private fun formatTime(millis: Long): String {
    val totalSec = millis / 1000
    val m = totalSec / 60
    val s = totalSec % 60
    val ms = (millis % 1000) / 100
    return String.format("%02d:%02d.%d", m, s, ms)
}
