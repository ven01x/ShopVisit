package com.example.shopvisit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopVisitDao {

    @Query("SELECT * FROM visits ORDER BY created_at DESC")
    fun getAllVisitsFlow(): Flow<List<ShopVisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(entity: ShopVisitEntity): Long

    @Query("UPDATE visits SET sync_status = :status, last_sync_attempt = :lastAttempt, sync_error_message = :errorMessage WHERE id = :id")
    suspend fun updateSyncStatus(
        id: String,
        status: String,
        lastAttempt: Long,
        errorMessage: String?
    ): Int

    @Query("SELECT * FROM visits WHERE sync_status IN ('PENDING', 'FAILED') ORDER BY created_at ASC")
    suspend fun getPendingOrFailedVisits(): List<ShopVisitEntity>

    @Query("SELECT * FROM visits WHERE id = :id LIMIT 1")
    suspend fun getVisitById(id: String): ShopVisitEntity?
}
