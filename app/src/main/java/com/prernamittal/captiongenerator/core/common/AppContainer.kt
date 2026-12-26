package com.prernamittal.captiongenerator.core.common

import android.content.Context
import com.prernamittal.captiongenerator.ai.nativebridge.DefaultNativeLibraryLoader
import com.prernamittal.captiongenerator.ai.nativebridge.NativeLibraryLoader
import com.prernamittal.captiongenerator.core.database.AppDatabase
import com.prernamittal.captiongenerator.data.local.ModelInstallationDao
import com.prernamittal.captiongenerator.data.local.ProjectDao
import com.prernamittal.captiongenerator.data.repositories.DataStoreSettingsRepository
import com.prernamittal.captiongenerator.data.repositories.LocalExportRepository
import com.prernamittal.captiongenerator.data.repositories.LocalProjectRepository
import com.prernamittal.captiongenerator.data.repositories.OfflineModelRepository
import com.prernamittal.captiongenerator.data.repositories.PlayBillingRepository
import com.prernamittal.captiongenerator.data.repositories.StaticLanguageRepository
import com.prernamittal.captiongenerator.domain.repositories.BillingRepository
import com.prernamittal.captiongenerator.domain.repositories.ExportRepository
import com.prernamittal.captiongenerator.domain.repositories.LanguageRepository
import com.prernamittal.captiongenerator.domain.repositories.ModelRepository
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import com.prernamittal.captiongenerator.domain.repositories.SettingsRepository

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
    val storageManager: com.prernamittal.captiongenerator.core.files.StorageManager
    val audioExtractor: com.prernamittal.captiongenerator.media.audio.AudioExtractor
    val modelDownloader: com.prernamittal.captiongenerator.ai.download.ModelDownloader
    val videoExporter: com.prernamittal.captiongenerator.media.rendering.VideoExporter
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
        LocalProjectRepository(
            projectDao,
            com.prernamittal.captiongenerator.core.files.ProjectVideoStore(context),
            com.prernamittal.captiongenerator.core.files.ProjectAudioStore(context)
        )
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

    override val storageManager: com.prernamittal.captiongenerator.core.files.StorageManager by lazy {
        com.prernamittal.captiongenerator.core.files.StorageManager(context)
    }

    override val audioExtractor: com.prernamittal.captiongenerator.media.audio.AudioExtractor by lazy {
        com.prernamittal.captiongenerator.media.audio.FfmpegAudioExtractor(context)
    }

    override val modelDownloader: com.prernamittal.captiongenerator.ai.download.ModelDownloader by lazy {
        com.prernamittal.captiongenerator.ai.download.DefaultModelDownloader(context)
    }

    override val videoExporter: com.prernamittal.captiongenerator.media.rendering.VideoExporter by lazy {
        com.prernamittal.captiongenerator.media.rendering.TransformerVideoExporter(context)
    }
}
