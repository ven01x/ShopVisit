package com.example.shopvisit.data.model

import java.util.UUID

data class ShopVisit(
    val id: String = UUID.randomUUID().toString(),
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val lastSyncAttempt: Long? = null,
    val syncErrorMessage: String? = null
)
