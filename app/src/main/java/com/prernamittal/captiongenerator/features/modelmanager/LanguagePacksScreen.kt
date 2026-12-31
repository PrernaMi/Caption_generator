package com.prernamittal.captiongenerator.features.modelmanager

import com.prernamittal.captiongenerator.core.analytics.Analytics
import android.content.Context
import android.text.format.Formatter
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.ai.manager.ModelManager
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.DangerRed
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** A language pack found in the app's storage. */
data class InstalledPack(val folder: File, val title: String, val detail: String, val sizeBytes: Long)

/** Finds and deletes the language packs kept in the app's storage. */
object LanguagePacks {

    private fun baseDir(context: Context) = File(context.filesDir, "models")

    suspend fun installed(context: Context): List<InstalledPack> = withContext(Dispatchers.IO) {
        baseDir(context).listFiles { file -> file.isDirectory && file.name != SHARED_FOLDER }
            .orEmpty()
            .map { folder -> describe(folder.name).let { (title, detail) -> InstalledPack(folder, title, detail, sizeOf(folder)) } }
            // Leftovers of a download that never started have nothing worth listing
            .filter { it.sizeBytes > 0L }
            .sortedByDescending { it.sizeBytes }
    }

    suspend fun delete(pack: InstalledPack) = withContext(Dispatchers.IO) {
        pack.folder.deleteRecursively()
        Unit
    }

    /** Title and one line about what the pack in a storage folder is for. */
    fun describe(folderName: String): Pair<String, String> = when (folderName) {
        "whisper-multilingual-swift" ->
            "Global languages" to "Spanish, French, German and more, auto detect and translation to English"
        "hi-hinglish-swift" -> "Hinglish" to "Mixed Hindi and English speech"
        "en" -> "English" to "Captions for English speech"
        else -> {
            val name = ModelManager.getDetailedModelInfo(folderName).name.removeSuffix(" Language Pack")
            name to "Captions for $name speech"
        }
    }

    private fun sizeOf(folder: File): Long = folder.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    private const val SHARED_FOLDER = "shared"
}

/** Lists the downloaded language packs with their size and lets the user delete them. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePacksScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var packs by remember { mutableStateOf<List<InstalledPack>?>(null) }
    var pendingDelete by remember { mutableStateOf<InstalledPack?>(null) }

    LaunchedEffect(Unit) { packs = LanguagePacks.installed(context) }

    Scaffold(
        containerColor = GlobalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GlobalBackground),
                title = {
                    Text(
                        text = "Language packs",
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
        val list = packs
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                StudioCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SurfaceRaised),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(AppIcons.HardDrive, contentDescription = null, tint = TextAndIconWhite, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = if (list == null) "Checking storage" else Formatter.formatShortFileSize(context, list.sumOf { it.sizeBytes }),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextAndIconWhite
                            )
                            Text(
                                text = "Used by language packs on this phone",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            if (list != null && list.isEmpty()) item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(AppIcons.Languages, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No language packs yet", style = MaterialTheme.typography.titleSmall, color = TextAndIconWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "A pack is downloaded the first time you make captions in a language.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            items(list.orEmpty(), key = { it.folder.name }) { pack ->
                StudioCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pack.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = TextAndIconWhite
                            )
                            Text(text = pack.detail, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatter.formatShortFileSize(context, pack.sizeBytes),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextAndIconWhite
                            )
                        }
                        IconButton(onClick = { pendingDelete = pack }) {
                            Icon(AppIcons.Trash2, contentDescription = "Delete ${pack.title}", tint = TextMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            if (!list.isNullOrEmpty()) item {
                Text(
                    text = "A deleted pack is downloaded again the next time you need it. Your videos and captions are not affected.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }

    pendingDelete?.let { pack ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SurfaceCardBackground,
            title = { Text("Delete ${pack.title}?", style = MaterialTheme.typography.titleMedium, color = TextAndIconWhite) },
            text = {
                Text(
                    "Frees ${Formatter.formatShortFileSize(context, pack.sizeBytes)}. You will need the internet to download it again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDelete = null
                        scope.launch {
                            Analytics.log("pack_deleted", "pack" to pack.folder.name)
                            LanguagePacks.delete(pack)
                            packs = LanguagePacks.installed(context)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = TextAndIconWhite),
                    shape = RoundedCornerShape(6.dp)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(shape = RoundedCornerShape(6.dp), onClick = { pendingDelete = null }) { Text("Cancel", color = TextMuted) }
            }
        )
    }
}
