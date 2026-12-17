package com.example.shopvisit.data.model

data class SyncResult(
    val totalAttempted: Int,
    val syncedCount: Int,
    val failedCount: Int
)
