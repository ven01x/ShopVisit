package com.example.shopvisit.domain.repository

import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.SyncResult
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.data.remote.NetworkMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface VisitRepository {
    val visitsFlow: Flow<List<ShopVisit>>
    val networkModeFlow: StateFlow<NetworkMode>

    suspend fun logVisit(
        shopName: String,
        outcome: VisitOutcome,
        note: String,
        photoUri: String? = null
    ): ShopVisit

    suspend fun syncPendingVisits(): SyncResult

    fun setNetworkMode(mode: NetworkMode)
}
