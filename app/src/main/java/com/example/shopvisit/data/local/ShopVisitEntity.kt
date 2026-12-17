package com.example.shopvisit.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.SyncStatus
import com.example.shopvisit.data.model.VisitOutcome

@Entity(tableName = "visits")
data class ShopVisitEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "shop_name")
    val shopName: String,

    @ColumnInfo(name = "outcome")
    val outcome: String,

    @ColumnInfo(name = "note")
    val note: String,

    @ColumnInfo(name = "photo_uri")
    val photoUri: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "sync_status")
    val syncStatus: String,

    @ColumnInfo(name = "last_sync_attempt")
    val lastSyncAttempt: Long? = null,

    @ColumnInfo(name = "sync_error_message")
    val syncErrorMessage: String? = null
)

fun ShopVisitEntity.toDomain(): ShopVisit {
    return ShopVisit(
        id = id,
        shopName = shopName,
        outcome = VisitOutcome.fromString(outcome),
        note = note,
        photoUri = photoUri,
        createdAt = createdAt,
        syncStatus = try {
            SyncStatus.valueOf(syncStatus)
        } catch (e: Exception) {
            SyncStatus.PENDING
        },
        lastSyncAttempt = lastSyncAttempt,
        syncErrorMessage = syncErrorMessage
    )
}

fun ShopVisit.toEntity(): ShopVisitEntity {
    return ShopVisitEntity(
        id = id,
        shopName = shopName,
        outcome = outcome.name,
        note = note,
        photoUri = photoUri,
        createdAt = createdAt,
        syncStatus = syncStatus.name,
        lastSyncAttempt = lastSyncAttempt,
        syncErrorMessage = syncErrorMessage
    )
}
