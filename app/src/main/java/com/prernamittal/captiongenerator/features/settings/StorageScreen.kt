package com.prernamittal.captiongenerator.features.settings

import android.text.format.Formatter
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.core.files.StorageBreakdown
import com.prernamittal.captiongenerator.core.files.StorageManager
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.SecondaryButton
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Shows what the app keeps on the phone and lets the user free the space that is safe to free. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageScreen(
    storageManager: StorageManager,
    onBack: () -> Unit,
    onOpenLanguagePacks: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var usage by remember { mutableStateOf<StorageBreakdown?>(null) }
    var freedBytes by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { usage = withContext(Dispatchers.IO) { storageManager.getStorageBreakdown() } }

    fun size(bytes: Long?) = if (bytes == null) "Checking" else Formatter.formatShortFileSize(context, bytes)

    Scaffold(
        containerColor = GlobalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GlobalBackground),
                title = {
                    Text(
                        text = "Storage",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextAndIconWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(AppIcons.ArrowLeft, contentDescription = "Back", tint = TextAndIconWhite)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StorageRow(
                icon = AppIcons.Languages,
                title = "Language packs",
                detail = "Needed to make captions. Delete the ones you no longer use.",
                size = size(usage?.modelsSizeBytes),
                actionLabel = "Manage",
                actionIcon = AppIcons.ChevronRight,
                onAction = onOpenLanguagePacks
            )
            StorageRow(
                icon = AppIcons.Eraser,
                title = "Temporary files",
                detail = freedBytes?.let { "Freed ${size(it)}." }
                    ?: "Left over from making captions and exports. Safe to clear.",
                size = size(usage?.cacheSizeBytes),
                actionLabel = "Clear",
                actionIcon = AppIcons.Trash2,
                onAction = {
                    scope.launch {
                        freedBytes = withContext(Dispatchers.IO) { storageManager.clearTemporaryCache() }
                        usage = withContext(Dispatchers.IO) { storageManager.getStorageBreakdown() }
                    }
                }
            )
            Text(
                text = "Exported videos are saved in your gallery, and your projects stay until you delete them.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun StorageRow(
    icon: ImageVector,
    title: String,
    detail: String,
    size: String,
    actionLabel: String,
    actionIcon: ImageVector,
    onAction: () -> Unit
) {
    StudioCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = TextAndIconWhite, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = TextAndIconWhite,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = size,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextAndIconWhite
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = detail, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(actionLabel, onClick = onAction, icon = actionIcon, modifier = Modifier.fillMaxWidth())
        }
    }
}
