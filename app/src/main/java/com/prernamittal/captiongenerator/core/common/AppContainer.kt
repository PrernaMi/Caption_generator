package com.example.offlinecaption.core.common

import android.content.Context
import com.example.offlinecaption.ai.nativebridge.DefaultNativeLibraryLoader
import com.example.offlinecaption.ai.nativebridge.NativeLibraryLoader
import com.example.offlinecaption.core.database.AppDatabase
import com.example.offlinecaption.data.local.ModelInstallationDao
import com.example.offlinecaption.data.local.ProjectDao
import com.example.offlinecaption.data.repositories.DataStoreSettingsRepository
import com.example.offlinecaption.data.repositories.LocalExportRepository
import com.example.offlinecaption.data.repositories.LocalProjectRepository
import com.example.offlinecaption.data.repositories.OfflineModelRepository
import com.example.offlinecaption.data.repositories.PlayBillingRepository
import com.example.offlinecaption.data.repositories.StaticLanguageRepository
import com.example.offlinecaption.domain.repositories.BillingRepository
import com.example.offlinecaption.domain.repositories.ExportRepository
import com.example.offlinecaption.domain.repositories.LanguageRepository
import com.example.offlinecaption.domain.repositories.ModelRepository
import com.example.offlinecaption.domain.repositories.ProjectRepository
import com.example.offlinecaption.domain.repositories.SettingsRepository

/**
 * Clean dependency injection container providing singletons and repositories
 * across the application lifecycle. Easily swappable for test environments.
 */
interface AppContainer {
    val database: AppDatabase
    val projectDao: ProjectDao
    val modelInstallationDao: ModelInstallationDao
    val projectRepository: ProjectRepository
    val modelRepository: ModelRepository
    val languageRepository: LanguageRepository
    val settingsRepository: SettingsRepository
    val exportRepository: ExportRepository
    val billingRepository: BillingRepository
    val nativeLibraryLoader: NativeLibraryLoader
    val storageManager: com.example.offlinecaption.core.files.StorageManager
    val audioExtractor: com.example.offlinecaption.media.audio.AudioExtractor
    val modelDownloader: com.example.offlinecaption.ai.download.ModelDownloader
    val videoExporter: com.example.offlinecaption.media.rendering.VideoExporter
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    override val projectDao: ProjectDao by lazy {
        database.projectDao()
    }

    override val modelInstallationDao: ModelInstallationDao by lazy {
        database.modelInstallationDao()
    }

    override val projectRepository: ProjectRepository by lazy {
        LocalProjectRepository(projectDao, com.example.offlinecaption.core.files.ProjectVideoStore(context))
    }

    override val modelRepository: ModelRepository by lazy {
        OfflineModelRepository(context, modelInstallationDao)
    }

    override val languageRepository: LanguageRepository by lazy {
        StaticLanguageRepository()
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(context)
    }

    override val exportRepository: ExportRepository by lazy {
        LocalExportRepository()
    }

    override val billingRepository: BillingRepository by lazy {
        PlayBillingRepository()
    }

    override val nativeLibraryLoader: NativeLibraryLoader by lazy {
        DefaultNativeLibraryLoader()
    }

    override val storageManager: com.example.offlinecaption.core.files.StorageManager by lazy {
        com.example.offlinecaption.core.files.StorageManager(context)
    }

    override val audioExtractor: com.example.offlinecaption.media.audio.AudioExtractor by lazy {
        com.example.offlinecaption.media.audio.FfmpegAudioExtractor(context)
    }

    override val modelDownloader: com.example.offlinecaption.ai.download.ModelDownloader by lazy {
        com.example.offlinecaption.ai.download.DefaultModelDownloader(context)
    }

    override val videoExporter: com.example.offlinecaption.media.rendering.VideoExporter by lazy {
        com.example.offlinecaption.media.rendering.TransformerVideoExporter(context)
    }
}
