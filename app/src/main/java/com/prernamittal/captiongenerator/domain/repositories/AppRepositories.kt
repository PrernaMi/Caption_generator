package com.prernamittal.captiongenerator.domain.repositories

import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.ExportJob
import com.prernamittal.captiongenerator.domain.models.PurchaseEntitlement
import kotlinx.coroutines.flow.Flow

interface ExportRepository {
    fun getExportJobs(): Flow<List<ExportJob>>
    suspend fun getExportJob(jobId: String): ExportJob?
    suspend fun startExport(config: ExportConfiguration): Result<ExportJob>
    suspend fun cancelExport(jobId: String)
}

data class UserSettings(
    val defaultLanguageCode: String = "en",
    val defaultModelId: String = "whisper-tiny-en",
    val autoHighlightWords: Boolean = true,
    val highContrastCaptions: Boolean = true,
    val maxLinesPerCaption: Int = 2,
    val defaultFontSizeSp: Float = 22f,
    val exportResolution: String = "1080p",
    val darkThemeOnly: Boolean = true
)

interface SettingsRepository {
    fun getSettings(): Flow<UserSettings>
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
}

interface BillingRepository {
    fun getEntitlements(): Flow<PurchaseEntitlement>
    suspend fun purchasePro(): Result<Unit>
    suspend fun restorePurchases(): Result<Unit>
}
