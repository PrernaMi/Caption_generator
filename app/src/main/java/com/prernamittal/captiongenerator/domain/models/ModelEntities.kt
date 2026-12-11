package com.prernamittal.captiongenerator.domain.models

data class LanguageOption(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isSupportedOffline: Boolean = true,
    val recommendedModelId: String
)

data class SpeechModelMetadata(
    val id: String,
    val name: String,
    val description: String,
    val languageCode: String,
    val sizeBytes: Long,
    val downloadUrl: String,
    val checksumSha256: String,
    val architecture: String,
    val isQuantized: Boolean = true,
    val isMultilingual: Boolean = false,
    val memoryRequirementMb: Int = 256
)

enum class InstallationStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    INSTALLED,
    FAILED,
    CORRUPTED
}

data class ModelInstallation(
    val modelId: String,
    val installedPath: String?,
    val status: InstallationStatus,
    val installedAtEpochMs: Long? = null,
    val modelSizeBytes: Long = 0L
)

enum class DownloadStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class ModelDownloadProgress(
    val modelId: String,
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val progressPercentage: Float = if (totalBytes > 0) (bytesDownloaded.toFloat() / totalBytes.toFloat()) * 100f else 0f,
    val status: DownloadStatus = DownloadStatus.IN_PROGRESS,
    val errorMessage: String? = null
)
