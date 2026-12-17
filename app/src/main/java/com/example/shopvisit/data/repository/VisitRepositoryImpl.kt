package com.example.shopvisit.data.repository

import com.example.shopvisit.data.local.RoomShopVisitLocalDataSource
import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.SyncResult
import com.example.shopvisit.data.model.SyncStatus
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.data.remote.ConnectivityObserver
import com.example.shopvisit.data.remote.NetworkMode
import com.example.shopvisit.data.remote.VisitRemoteApi
import com.example.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VisitRepositoryImpl(
    private val localDataSource: RoomShopVisitLocalDataSource,
    private val remoteApi: VisitRemoteApi,
    private val connectivityObserver: ConnectivityObserver? = null,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : VisitRepository {

    override val visitsFlow: Flow<List<ShopVisit>> = localDataSource.visitsFlow
    override val networkModeFlow: StateFlow<NetworkMode> = remoteApi.networkModeFlow

    init {
        connectivityObserver?.let { observer ->
            scope.launch {
                observer.isConnectedFlow.collect { isConnected ->
                    val newMode = if (isConnected) NetworkMode.ONLINE else NetworkMode.OFFLINE
                    setNetworkMode(newMode)
                }
            }
        }
    }

    override suspend fun logVisit(
        shopName: String,
        outcome: VisitOutcome,
        note: String,
        photoUri: String?
    ): ShopVisit {
        val visit = ShopVisit(
            shopName = shopName,
            outcome = outcome,
            note = note,
            photoUri = photoUri,
            syncStatus = SyncStatus.PENDING
        )

        localDataSource.insertVisit(visit)

        // Attempt immediate background sync
        scope.launch {
            syncPendingVisits()
        }

        return visit
    }

    override suspend fun syncPendingVisits(): SyncResult = withContext(Dispatchers.IO) {
        val pendingOrFailed = localDataSource.getPendingOrFailedVisits()
        if (pendingOrFailed.isEmpty()) {
            return@withContext SyncResult(0, 0, 0)
        }

        var synced = 0
        var failed = 0

        for (visit in pendingOrFailed) {
            val result = remoteApi.syncVisit(visit)
            if (result.isSuccess) {
                localDataSource.updateSyncStatus(visit.id, SyncStatus.SYNCED)
                synced++
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Unknown sync error"
                localDataSource.updateSyncStatus(visit.id, SyncStatus.FAILED, errorMsg)
                failed++
            }
        }

        SyncResult(
            totalAttempted = pendingOrFailed.size,
            syncedCount = synced,
            failedCount = failed
        )
    }

    override fun setNetworkMode(mode: NetworkMode) {
        remoteApi.setNetworkMode(mode)
        if (mode == NetworkMode.ONLINE) {
            scope.launch {
                syncPendingVisits()
            }
        }
    }
}
