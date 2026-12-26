package com.prernamittal.captiongenerator.features.importvideo

import android.net.Uri
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.R
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.DangerRed
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.core.theme.VnBackground
import com.prernamittal.captiongenerator.core.theme.VnPrimaryViolet
import com.prernamittal.captiongenerator.core.theme.VnSurface
import com.prernamittal.captiongenerator.core.theme.VnSurfaceElevated
import com.prernamittal.captiongenerator.core.theme.VnTextPrimary
import com.prernamittal.captiongenerator.core.theme.VnTextSecondary
import com.prernamittal.captiongenerator.core.theme.VnTextTertiary
import com.prernamittal.captiongenerator.domain.models.VideoProject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPickerScreen(
    onBack: () -> Unit,
    onVideoSelected: (uri: String, name: String) -> Unit,
    onVideoAndLanguageSelected: (uri: String, name: String, languageCode: String, modelId: String) -> Unit = { u, n, _, _ -> onVideoSelected(u, n) },
    historyProjects: List<VideoProject> = emptyList(),
    onOpenProject: (projectId: String) -> Unit = {},
    onDeleteProject: (projectId: String) -> Unit = {},
    onRenameProject: (projectId: String, newName: String) -> Unit = { _, _ -> },
    onOpenLanguagePacks: (() -> Unit)? = null
) {
    var selectedVideoUri by remember { mutableStateOf<String?>(null) }
    var selectedVideoName by remember { mutableStateOf<String?>(null) }
    var showLanguageBottomSheet by remember { mutableStateOf(false) }
    var projectPendingDelete by remember { mutableStateOf<VideoProject?>(null) }
    var projectPendingRename by remember { mutableStateOf<VideoProject?>(null) }
    var renameText by remember { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val shownProjects = remember(historyProjects, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) historyProjects
        else historyProjects.filter { it.name.contains(query, ignoreCase = true) }
    }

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
        com.prernamittal.captiongenerator.features.languages.LanguageSetupBottomSheet(
            onDismiss = { showLanguageBottomSheet = false },
            onProcessVideo = { langCode, modelId ->
                showLanguageBottomSheet = false
                val vUri = selectedVideoUri ?: return@LanguageSetupBottomSheet
                val vName = selectedVideoName ?: "Video.mp4"
                onVideoAndLanguageSelected(vUri, vName, langCode, modelId)
            }
        )
    }

    projectPendingDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { projectPendingDelete = null },
            containerColor = VnSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Delete project?",
                    color = VnTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Do you really want to delete \"${project.name}\"? Its captions will be permanently removed.",
                    color = VnTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        projectPendingDelete = null
                        onDeleteProject(project.id)
                    }
                ) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectPendingDelete = null }) {
                    Text(text = "Cancel", color = VnTextPrimary)
                }
            }
        )
    }

    projectPendingRename?.let { project ->
        val confirm = {
            onRenameProject(project.id, renameText)
            projectPendingRename = null
        }
        AlertDialog(
            onDismissRequest = { projectPendingRename = null },
            containerColor = VnSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(text = "Rename video", color = VnTextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (renameText.isNotBlank()) confirm() }),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = VnTextPrimary,
                        unfocusedTextColor = VnTextPrimary,
                        focusedBorderColor = VnPrimaryViolet,
                        unfocusedBorderColor = OutlineSubtle,
                        cursorColor = VnPrimaryViolet
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { confirm() }, enabled = renameText.isNotBlank()) {
                    Text(text = "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectPendingRename = null }) {
                    Text(text = "Cancel", color = VnTextPrimary)
                }
            }
        )
    }

    val launchPicker = {
        pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }

    Scaffold(containerColor = VnBackground) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = VnTextPrimary
                        )
                        Text(
                            text = "Captions for any video, made on your phone",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnTextSecondary
                        )
                    }
                    if (onOpenLanguagePacks != null) {
                        IconButton(onClick = onOpenLanguagePacks) {
                            Icon(
                                imageVector = AppIcons.Languages,
                                contentDescription = "Language packs",
                                tint = VnTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            item { ImportCard(onImport = launchPicker) }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Projects",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                    if (historyProjects.isNotEmpty()) {
                        Text(
                            text = if (historyProjects.size == 1) "1 video" else "${historyProjects.size} videos",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnTextSecondary
                        )
                    }
                }
            }

            if (historyProjects.isEmpty()) {
                item { EmptyProjects() }
            } else {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        placeholder = {
                            Text("Search projects", style = MaterialTheme.typography.bodyLarge, color = VnTextTertiary)
                        },
                        leadingIcon = {
                            Icon(
                                AppIcons.Search,
                                contentDescription = null,
                                tint = VnTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        AppIcons.X,
                                        contentDescription = "Clear search",
                                        tint = VnTextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VnTextPrimary,
                            unfocusedTextColor = VnTextPrimary,
                            focusedContainerColor = VnSurface,
                            unfocusedContainerColor = VnSurface,
                            focusedBorderColor = VnPrimaryViolet,
                            unfocusedBorderColor = OutlineSubtle,
                            cursorColor = VnPrimaryViolet
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (shownProjects.isEmpty()) {
                    item {
                        Text(
                            text = "No project matches \"${searchQuery.trim()}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VnTextSecondary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                        )
                    }
                }

                items(shownProjects, key = { it.id }) { project ->
                    ProjectRow(
                        project = project,
                        onOpen = { onOpenProject(project.id) },
                        onRename = {
                            renameText = project.name
                            projectPendingRename = project
                        },
                        onDelete = { projectPendingDelete = project }
                    )
                }
            }
        }
    }
}

/** The top card: what the app does and the one button that starts a new project. */
@Composable
private fun ImportCard(onImport: () -> Unit) {
    StudioCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Add captions to",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VnTextPrimary
                    )
                    Text(
                        text = "your video",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VnPrimaryViolet
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Pick a video, choose the spoken language and get captions you can edit and style.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VnTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                CaptionedFramePicture(modifier = Modifier.size(width = 68.dp, height = 96.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryButton(
                text = "Import Video",
                icon = AppIcons.Video,
                onClick = onImport,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "MP4, MOV, MKV or WebM, up to 4K",
                style = MaterialTheme.typography.bodySmall,
                color = VnTextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Small drawing of a vertical video with two caption lines, one word highlighted. */
@Composable
private fun CaptionedFramePicture(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val line = 1.5.dp.toPx()
        val corner = CornerRadius(12.dp.toPx())
        drawRoundRect(color = SurfaceRaised, cornerRadius = corner)
        drawRoundRect(color = OutlineSubtle, cornerRadius = corner, style = Stroke(line))

        // Play mark in the middle of the frame
        val centre = Offset(size.width / 2f, size.height * 0.36f)
        val half = 7.dp.toPx()
        drawPath(
            path = Path().apply {
                moveTo(centre.x - half * 0.7f, centre.y - half)
                lineTo(centre.x + half, centre.y)
                lineTo(centre.x - half * 0.7f, centre.y + half)
                close()
            },
            color = TextFaint
        )

        val barHeight = 6.dp.toPx()
        val barCorner = CornerRadius(barHeight / 2f)
        val left = size.width * 0.16f
        val firstY = size.height * 0.66f
        val secondY = firstY + barHeight * 1.9f
        drawRoundRect(TextAndIconWhite, Offset(left, firstY), Size(size.width * 0.30f, barHeight), barCorner)
        drawRoundRect(
            PrimaryButtonColor,
            Offset(left + size.width * 0.35f, firstY),
            Size(size.width * 0.33f, barHeight),
            barCorner
        )
        drawRoundRect(
            TextAndIconWhite,
            Offset(size.width * 0.26f, secondY),
            Size(size.width * 0.48f, barHeight),
            barCorner
        )
    }
}

@Composable
private fun EmptyProjects() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(AppIcons.Clapperboard, contentDescription = null, tint = VnTextTertiary, modifier = Modifier.size(36.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No projects yet",
            style = MaterialTheme.typography.titleSmall,
            color = VnTextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Videos you caption will be listed here.",
            style = MaterialTheme.typography.bodySmall,
            color = VnTextSecondary
        )
    }
}

@Composable
private fun ProjectRow(
    project: VideoProject,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val edited = remember(project.modifiedAtEpochMs) {
        val now = System.currentTimeMillis()
        if (now - project.modifiedAtEpochMs < DateUtils.MINUTE_IN_MILLIS) {
            "Just now"
        } else {
            DateUtils.getRelativeTimeSpanString(
                project.modifiedAtEpochMs,
                now,
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE
            ).toString()
        }
    }
    val captionCount = project.segments.size

    StudioCard(modifier = Modifier.fillMaxWidth(), onClick = onOpen) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VnSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                VideoThumbnail(videoUri = project.sourceVideoUri)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = VnTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${if (captionCount == 1) "1 caption" else "$captionCount captions"}  ·  $edited",
                    style = MaterialTheme.typography.bodySmall,
                    color = VnTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        AppIcons.EllipsisVertical,
                        contentDescription = "More actions for ${project.name}",
                        tint = VnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = VnSurfaceElevated,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename", style = MaterialTheme.typography.bodyLarge, color = VnTextPrimary) },
                        leadingIcon = {
                            Icon(AppIcons.Pencil, contentDescription = null, tint = VnTextPrimary, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuOpen = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", style = MaterialTheme.typography.bodyLarge, color = DangerRed) },
                        leadingIcon = {
                            Icon(AppIcons.Trash2, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
