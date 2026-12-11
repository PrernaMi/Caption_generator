package com.example.offlinecaption.domain.models

data class PurchaseEntitlement(
    val isProUser: Boolean = false,
    val canExport4K: Boolean = false,
    val hasWatermarkRemoved: Boolean = false,
    val hasUnlimitedExports: Boolean = false,
    val entitlementToken: String? = null,
    val expiryEpochMs: Long? = null
)
