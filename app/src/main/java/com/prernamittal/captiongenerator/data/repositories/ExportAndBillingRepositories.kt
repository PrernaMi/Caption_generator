package com.prernamittal.captiongenerator.data.repositories

import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.ExportJob
import com.prernamittal.captiongenerator.domain.models.ExportStatus
import com.prernamittal.captiongenerator.domain.models.PurchaseEntitlement
import com.prernamittal.captiongenerator.domain.repositories.BillingRepository
import com.prernamittal.captiongenerator.domain.repositories.ExportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class LocalExportRepository : ExportRepository {
    private val jobs = MutableStateFlow<List<ExportJob>>(emptyList())

    override fun getExportJobs(): Flow<List<ExportJob>> = jobs.asStateFlow()

    override suspend fun getExportJob(jobId: String): ExportJob? {
        return jobs.value.firstOrNull { it.id == jobId }
    }

    override suspend fun startExport(config: ExportConfiguration): Result<ExportJob> {
        val job = ExportJob(
            id = UUID.randomUUID().toString(),
            projectId = config.projectId,
            status = ExportStatus.QUEUED,
            progressPercentage = 0f
        )
        jobs.value = listOf(job) + jobs.value
        return Result.success(job)
    }

    override suspend fun cancelExport(jobId: String) {
        jobs.value = jobs.value.map {
            if (it.id == jobId) it.copy(status = ExportStatus.CANCELLED) else it
        }
    }
}

class PlayBillingRepository : BillingRepository {
    private val entitlementFlow = MutableStateFlow(
        PurchaseEntitlement(
            isProUser = false,
            canExport4K = false,
            hasWatermarkRemoved = false,
            hasUnlimitedExports = false
        )
    )

    override fun getEntitlements(): Flow<PurchaseEntitlement> = entitlementFlow.asStateFlow()

    override suspend fun purchasePro(): Result<Unit> {
        // Deferred to Phase 13 Google Play Billing integration
        return Result.success(Unit)
    }

    override suspend fun restorePurchases(): Result<Unit> {
        // Deferred to Phase 13
        return Result.success(Unit)
    }
}
