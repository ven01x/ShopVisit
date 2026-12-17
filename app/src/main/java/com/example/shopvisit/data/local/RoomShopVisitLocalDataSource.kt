package com.example.shopvisit.data.local

import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

open class RoomShopVisitLocalDataSource(
    private val dao: ShopVisitDao
) {
    open val visitsFlow: Flow<List<ShopVisit>> = dao.getAllVisitsFlow().map { list ->
        list.map { it.toDomain() }
    }

    open suspend fun insertVisit(visit: ShopVisit): Long {
        return dao.insertVisit(visit.toEntity())
    }

    open suspend fun updateSyncStatus(
        id: String,
        status: SyncStatus,
        errorMessage: String? = null
    ): Int {
        return dao.updateSyncStatus(
            id = id,
            status = status.name,
            lastAttempt = System.currentTimeMillis(),
            errorMessage = errorMessage
        )
    }

    open suspend fun getPendingOrFailedVisits(): List<ShopVisit> {
        return dao.getPendingOrFailedVisits().map { it.toDomain() }
    }

    open suspend fun getVisitById(id: String): ShopVisit? {
        return dao.getVisitById(id)?.toDomain()
    }
}
