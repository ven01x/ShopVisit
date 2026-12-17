package com.example.shopvisit.data.remote

import com.example.shopvisit.data.model.ShopVisit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import kotlin.random.Random

interface VisitRemoteApi {
    val networkModeFlow: StateFlow<NetworkMode>
    fun setNetworkMode(mode: NetworkMode)
    suspend fun syncVisit(visit: ShopVisit): Result<Unit>
}

class FakeVisitRemoteApi(
    initialMode: NetworkMode = NetworkMode.ONLINE
) : VisitRemoteApi {

    private val _networkModeFlow = MutableStateFlow(initialMode)
    override val networkModeFlow: StateFlow<NetworkMode> = _networkModeFlow.asStateFlow()

    private val syncedVisitIds = mutableSetOf<String>()

    override fun setNetworkMode(mode: NetworkMode) {
        _networkModeFlow.value = mode
    }

    override suspend fun syncVisit(visit: ShopVisit): Result<Unit> {
        // Simulate network latency
        delay(300)

        return when (_networkModeFlow.value) {
            NetworkMode.OFFLINE -> {
                Result.failure(IOException("No network connection (Offline Mode)"))
            }
            NetworkMode.FLAKY -> {
                if (Random.nextBoolean()) {
                    syncedVisitIds.add(visit.id)
                    Result.success(Unit)
                } else {
                    Result.failure(IOException("Server error: Connection dropped (500)"))
                }
            }
            NetworkMode.ONLINE -> {
                syncedVisitIds.add(visit.id)
                Result.success(Unit)
            }
        }
    }

    fun isVisitSyncedOnServer(id: String): Boolean = syncedVisitIds.contains(id)
}
