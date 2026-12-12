package com.prernamittal.captiongenerator.features.languages

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prernamittal.captiongenerator.R
import com.prernamittal.captiongenerator.ai.manager.AIModelInfo
import com.prernamittal.captiongenerator.ai.manager.ModelManager
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.domain.models.LanguageOption
import kotlinx.coroutines.launch

/**
 * Screen 2: Language Setup BottomSheet
 *
 * Requirements:
 * - Dynamic Download Logic:
 *   Select language (e.g. Hindi, Hinglish, English, etc.)
 *   Check if required model is downloaded in context.filesDir/models/{modelName}.
 *   If not, show 'Download Model (190MB)' button.
 *   Progress bar updates with #2a5ed0 color.
 *   Model extracts and saves to phone internal storage.
 *   'Process Video' proceeds to Screen 3 (Processing Loader).
 *
 * Strict Theme:
 * - Background: #17191d
 * - Surface Cards: #313339
 * - Primary Buttons / Progress: #2a5ed0
 * - Text and Icons: #ffffff
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSetupBottomSheet(
    onDismiss: () -> Unit,
    onProcessVideo: (languageCode: String, modelId: String) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedLangCode by remember { mutableStateOf("hi") }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    // Download state
    var isDownloading by remember { mutableStateOf(false) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadStatusText by remember { mutableStateOf("") }
    var downloadError by remember { mutableStateOf<String?>(null) }
    var modelReadyTrigger by remember { mutableStateOf(0) }

    // Languages Catalog
    val allLanguages = remember {
        listOf(
            // Indian (AI4Bharat IndicConformer)
            LanguageOption("hi", "Hindi", "हिन्दी", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("hinglish", "Hinglish (Hindi+English)", "Hinglish", true, ModelManager.MODEL_HINGLISH_WHISPER),
            LanguageOption("mr", "Marathi", "मराठी", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("bn", "Bengali", "বাংলা", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("ta", "Tamil", "தமிழ்", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("te", "Telugu", "తెలుగు", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("gu", "Gujarati", "ગુજરાતી", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("kn", "Kannada", "ಕನ್ನಡ", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("ml", "Malayalam", "മലയാളം", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("pa", "Punjabi", "ਪੰਜਾਬੀ", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("or", "Odia", "ଓଡ଼ିଆ", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("as", "Assamese", "অসমীয়া", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("ur", "Urdu", "اردو", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("sa", "Sanskrit", "संस्कृतम्", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("ne", "Nepali", "नेपाली", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("sd", "Sindhi", "سنڌي", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("kok", "Konkani", "कोंकणी", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("mai", "Maithili", "मैथिली", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("doi", "Dogri", "डोगरी", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("brx", "Bodo", "बर'", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("ks", "Kashmiri", "کٲشُر", true, ModelManager.MODEL_INDIC_CONFORMER),
            LanguageOption("mni", "Manipuri", "মৈতৈলোন্", true, ModelManager.MODEL_INDIC_CONFORMER),

            // Global (Whisper)
            LanguageOption("en", "English", "English", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("es", "Spanish", "Español", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("fr", "French", "Français", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("de", "German", "Deutsch", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("ja", "Japanese", "日本語", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("zh", "Chinese", "中文", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("pt", "Portuguese", "Português", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("it", "Italian", "Italiano", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("ru", "Russian", "Русский", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("ko", "Korean", "한국어", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("ar", "Arabic", "العربية", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("nl", "Dutch", "Nederlands", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("tr", "Turkish", "Türkçe", true, ModelManager.MODEL_WHISPER_GLOBAL),
            LanguageOption("vi", "Vietnamese", "Tiếng Việt", true, ModelManager.MODEL_WHISPER_GLOBAL)
        )
    }

    val selectedModelInfo: AIModelInfo = remember(selectedLangCode) {
        ModelManager.getDetailedModelInfo(selectedLangCode)
    }

    val modelDownloader = remember { com.prernamittal.captiongenerator.ai.download.DefaultModelDownloader(context) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var downloadDialogState by remember { mutableStateOf<com.prernamittal.captiongenerator.ai.download.ModelDownloadState>(com.prernamittal.captiongenerator.ai.download.ModelDownloadState.Idle) }

    // Check if model files exist strictly for the selected language
    var isModelDownloaded by remember(selectedLangCode, modelReadyTrigger) {
        mutableStateOf(modelDownloader.isModelDownloaded(selectedLangCode))
    }

    // Refresh model check
    LaunchedEffect(selectedLangCode, modelReadyTrigger) {
        isModelDownloaded = modelDownloader.isModelDownloaded(selectedLangCode)
    }

    val filteredLanguages = remember(allLanguages, selectedCategory, searchQuery) {
        allLanguages.filter { lang ->
            val matchesCategory = when (selectedCategory) {
                "Indian" -> ModelManager.INDIC_LANGUAGES.contains(lang.code)
                "Hinglish" -> lang.code == "hinglish"
                "Global" -> ModelManager.GLOBAL_LANGUAGES.contains(lang.code)
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                    lang.displayName.contains(searchQuery, ignoreCase = true) ||
                    lang.nativeName.contains(searchQuery, ignoreCase = true) ||
                    lang.code.contains(searchQuery, ignoreCase = true)

            matchesCategory && matchesSearch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlobalBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SurfaceCardBackground)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            // Header
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Language Setup",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite
                )
                Text(
                    text = "Select speech recognition language",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextAndIconWhite.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Categories Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                val categories = listOf("All", "Indian", "Hinglish", "Global")
                items(categories) { cat ->
                    val isCatSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isCatSelected) PrimaryButtonColor else SurfaceCardBackground)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = TextAndIconWhite,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar (compact height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCardBackground)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.search_icon),
                    contentDescription = null,
                    tint = TextAndIconWhite.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search Hindi, Hinglish, English...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextAndIconWhite.copy(alpha = 0.5f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextAndIconWhite),
                        cursorBrush = SolidColor(PrimaryButtonColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Languages Grid/List
            // Keeps the sheet still: scrolling past the top or bottom of the list must not drag it down
            val keepSheetStill = remember {
                object : NestedScrollConnection {
                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available
                    override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .nestedScroll(keepSheetStill),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredLanguages, key = { it.code }) { lang ->
                    val isSelected = lang.code == selectedLangCode
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLangCode = lang.code },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryButtonColor.copy(alpha = 0.25f) else SurfaceCardBackground
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = lang.displayName,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = TextAndIconWhite
                                )
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextAndIconWhite.copy(alpha = 0.65f)
                                )
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryButtonColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = TextAndIconWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Model Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${allLanguages.find { it.code == selectedLangCode }?.displayName ?: selectedLangCode} Language Pack",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextAndIconWhite
                            )
                            Text(
                                text = "Size: ${selectedModelInfo.sizeDisplay} • Runs 100% Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextAndIconWhite.copy(alpha = 0.7f)
                            )
                        }

                        // Status Badge
                        if (isModelDownloaded) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2E7D32))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = TextAndIconWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Downloaded",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextAndIconWhite
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryButtonColor.copy(alpha = 0.25f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Needs Download",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextAndIconWhite
                                )
                            }
                        }
                    }

                    // Download Progress Indicator
                    if (isDownloading) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = PrimaryButtonColor,
                            trackColor = GlobalBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = downloadStatusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextAndIconWhite.copy(alpha = 0.8f)
                        )
                    }

                    downloadError?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Error: $err",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF5252)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            if (!isModelDownloaded) {
                // Download Model Button
                Button(
                    onClick = {
                        showConfirmDialog = true
                    },
                    enabled = !isDownloading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryButtonColor,
                        contentColor = TextAndIconWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudDownload,
                        contentDescription = null,
                        tint = TextAndIconWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDownloading) "Downloading..." else "Download (${selectedModelInfo.sizeDisplay})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextAndIconWhite
                    )
                }
            } else {
                // Process Video Button
                Button(
                    onClick = {
                        onProcessVideo(selectedLangCode, selectedModelInfo.id)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryButtonColor,
                        contentColor = TextAndIconWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.processing),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Process Video",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextAndIconWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Confirmation Dialog
    if (showConfirmDialog) {
        val selectedLang = allLanguages.find { it.code == selectedLangCode }
        com.prernamittal.captiongenerator.ai.download.ModelDownloadConfirmDialog(
            languageDisplayName = selectedLang?.displayName ?: selectedLangCode,
            modelSizeDisplay = selectedModelInfo.sizeDisplay,
            onConfirmDownload = {
                showConfirmDialog = false
                isDownloading = true
                downloadJob?.cancel()
                downloadJob = coroutineScope.launch {
                    try {
                        val result = modelDownloader.downloadLanguageModel(selectedLangCode) { state ->
                            downloadDialogState = state
                        }
                        if (result.isSuccess) {
                            isModelDownloaded = true
                            modelReadyTrigger++
                        }
                    } finally {
                        isDownloading = false
                    }
                }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }

    // Real-Time Download Progress Dialog
    com.prernamittal.captiongenerator.ai.download.ModelDownloadProgressDialog(
        state = downloadDialogState,
        languageDisplayName = allLanguages.find { it.code == selectedLangCode }?.displayName ?: selectedLangCode,
        onDismissRequest = {
            downloadJob?.cancel()
            downloadJob = null
            downloadDialogState = com.prernamittal.captiongenerator.ai.download.ModelDownloadState.Idle
            isDownloading = false
        },
        onCancel = {
            downloadJob?.cancel()
            downloadJob = null
            downloadDialogState = com.prernamittal.captiongenerator.ai.download.ModelDownloadState.Idle
            isDownloading = false
        }
    )
}
