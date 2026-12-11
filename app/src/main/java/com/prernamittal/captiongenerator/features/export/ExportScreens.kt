package com.prernamittal.captiongenerator.features.export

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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prernamittal.captiongenerator.core.theme.VnBackground
import com.prernamittal.captiongenerator.core.theme.VnCyanAccent
import com.prernamittal.captiongenerator.core.theme.VnGold
import com.prernamittal.captiongenerator.core.theme.VnPrimaryViolet
import com.prernamittal.captiongenerator.core.theme.VnSuccess
import com.prernamittal.captiongenerator.core.theme.VnSurface
import com.prernamittal.captiongenerator.core.theme.VnSurfaceElevated
import com.prernamittal.captiongenerator.core.theme.VnSurfaceVariant
import com.prernamittal.captiongenerator.core.theme.VnTextPrimary
import com.prernamittal.captiongenerator.core.theme.VnTextSecondary
import com.prernamittal.captiongenerator.core.theme.VnTextTertiary
import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.ExportResolution
import com.prernamittal.captiongenerator.domain.models.ExportStatus
import com.prernamittal.captiongenerator.domain.repositories.ExportRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportConfigScreen(
    projectId: String,
    exportRepository: ExportRepository,
    onBack: () -> Unit,
    onExportStarted: (jobId: String) -> Unit,
    onNavigateToPremium: () -> Unit
) {
    var selectedResolution by remember { mutableStateOf(ExportResolution.FHD_1080P) }
    var burnSubtitles by remember { mutableStateOf(true) }
    var exportSrt by remember { mutableStateOf(true) }
    var exportVtt by remember { mutableStateOf(false) }
    var is60Fps by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = VnBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VnBackground),
                title = {
                    Text(
                        text = "Export Video",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Resolution Selector
                item {
                    Text(
                        text = "Resolution & Quality",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExportResolution.values().forEach { res ->
                            val isSelected = res == selectedResolution
                            val is4K = res == ExportResolution.UHD_4K

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (is4K) onNavigateToPremium() else selectedResolution = res
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) VnSurfaceElevated else VnSurface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = res.label,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                                ),
                                                color = if (isSelected) VnCyanAccent else VnTextPrimary
                                            )
                                            if (is4K) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(VnGold.copy(alpha = 0.2f))
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "PRO",
                                                        color = VnGold,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${res.width} x ${res.height}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VnTextTertiary
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected",
                                            tint = VnCyanAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Subtitle Options
                item {
                    Text(
                        text = "Subtitle Rendering",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = VnSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SwitchRow(
                                title = "Burn Subtitles into Video",
                                subtitle = "Hardcodes animated karaoke captions directly onto the video frames",
                                checked = burnSubtitles,
                                onCheckedChange = { burnSubtitles = it }
                            )
                            SwitchRow(
                                title = "Export .SRT Subtitle File",
                                subtitle = "Standard SubRip file with start and end timestamps",
                                checked = exportSrt,
                                onCheckedChange = { exportSrt = it }
                            )
                            SwitchRow(
                                title = "Export .VTT Web Subtitle File",
                                subtitle = "WebVTT caption file compatible with web players",
                                checked = exportVtt,
                                onCheckedChange = { exportVtt = it }
                            )
                            SwitchRow(
                                title = "60 FPS High Smoothness",
                                subtitle = "Render animations at 60 frames per second",
                                checked = is60Fps,
                                onCheckedChange = { is60Fps = it }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Start Export Action
            Button(
                onClick = {
                    coroutineScope.launch {
                        val config = ExportConfiguration(
                            projectId = projectId,
                            resolution = selectedResolution,
                            burnSubtitles = burnSubtitles,
                            exportSrtFile = exportSrt,
                            exportVttFile = exportVtt,
                            frameRate = if (is60Fps) 60 else 30
                        )
                        val result = exportRepository.startExport(config)
                        result.onSuccess { job ->
                            onExportStarted(job.id)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VnPrimaryViolet),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.IosShare,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Begin Offline Video Export",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = VnTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VnTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VnCyanAccent,
                checkedTrackColor = VnPrimaryViolet
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportProgressScreen(
    jobId: String,
    exportRepository: ExportRepository,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val jobs by exportRepository.getExportJobs().collectAsState(initial = emptyList())
    val currentJob = jobs.find { it.id == jobId }

    Scaffold(
        containerColor = VnBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VnBackground),
                title = {
                    Text(
                        text = "Export Status",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                // Status Graphic
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(VnSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = VnSuccess,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Export Queued Successfully",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = VnTextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Video rendering pipeline initialized locally on device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VnTextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Summary Specs Card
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
                            text = "Output Details",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VnTextPrimary
                        )
                        Text(
                            text = "Target Resolution: 1080p FHD (1920x1080)\nContainer: MP4 (H.264 / AAC)\nSubtitles: Burned-in + SRT file saved to Movies folder",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnTextSecondary
                        )
                    }
                }
            }

            // Bottom Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VnPrimaryViolet),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Return to Projects",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}
