package com.example.shopvisit.repository

import com.example.shopvisit.data.local.RoomShopVisitLocalDataSource
import com.example.shopvisit.data.local.ShopVisitDao
import com.example.shopvisit.data.local.ShopVisitEntity
import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.SyncStatus
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.data.remote.FakeVisitRemoteApi
import com.example.shopvisit.data.remote.NetworkMode
import com.example.shopvisit.data.repository.VisitRepositoryImpl
import com.example.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VisitRepositoryTest {

    private lateinit var fakeLocalDataSource: FakeLocalDataSource
    private lateinit var fakeRemoteApi: FakeVisitRemoteApi
    private lateinit var repository: VisitRepository
    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeLocalDataSource = FakeLocalDataSource()
        fakeRemoteApi = FakeVisitRemoteApi(initialMode = NetworkMode.ONLINE)
        repository = VisitRepositoryImpl(
            localDataSource = fakeLocalDataSource,
            remoteApi = fakeRemoteApi,
            scope = testScope
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun logVisit_savesVisitLocallyWithPendingStatus() = runTest(testDispatcher) {
        val visit = repository.logVisit(
            shopName = "Corner Store",
            outcome = VisitOutcome.SALE,
            note = "Bought 5 items"
        )

        assertNotNull(visit.id)
        assertEquals("Corner Store", visit.shopName)
        assertEquals(VisitOutcome.SALE, visit.outcome)

        val savedVisits = fakeLocalDataSource.visitsFlow.first()
        assertEquals(1, savedVisits.size)
        val saved = savedVisits.first()
        assertEquals("Corner Store", saved.shopName)
    }

    @Test
    fun syncPendingVisits_whenOnline_updatesStatusToSynced() = runTest(testDispatcher) {
        fakeRemoteApi.setNetworkMode(NetworkMode.ONLINE)

        repository.logVisit(
            shopName = "Bakery",
            outcome = VisitOutcome.FOLLOW_UP,
            note = "Check back tomorrow"
        )

        val syncResult = repository.syncPendingVisits()

        assertEquals(1, syncResult.totalAttempted)
        assertEquals(1, syncResult.syncedCount)
        assertEquals(0, syncResult.failedCount)

        val savedVisits = fakeLocalDataSource.visitsFlow.first()
        assertEquals(SyncStatus.SYNCED, savedVisits.first().syncStatus)
        assertTrue(fakeRemoteApi.isVisitSyncedOnServer(savedVisits.first().id))
    }

    @Test
    fun syncPendingVisits_whenOffline_failsAndUpdatesStatusToFailed() = runTest(testDispatcher) {
        fakeRemoteApi.setNetworkMode(NetworkMode.OFFLINE)

        repository.logVisit(
            shopName = "Pharmacy",
            outcome = VisitOutcome.CLOSED,
            note = "Store closed"
        )

        val syncResult = repository.syncPendingVisits()

        assertEquals(1, syncResult.totalAttempted)
        assertEquals(0, syncResult.syncedCount)
        assertEquals(1, syncResult.failedCount)

        val savedVisits = fakeLocalDataSource.visitsFlow.first()
        assertEquals(SyncStatus.FAILED, savedVisits.first().syncStatus)
        assertNotNull(savedVisits.first().syncErrorMessage)
    }

    @Test
    fun retrySync_whenNetworkRestored_syncsPendingVisitsSuccessfully() = runTest(testDispatcher) {
        // Step 1: Log visit while OFFLINE
        fakeRemoteApi.setNetworkMode(NetworkMode.OFFLINE)

        val visit = repository.logVisit(
            shopName = "Hardware Shop",
            outcome = VisitOutcome.NO_SALE,
            note = "Out of stock"
        )

        val initialSyncResult = repository.syncPendingVisits()
        assertEquals(1, initialSyncResult.failedCount)
        assertEquals(SyncStatus.FAILED, fakeLocalDataSource.getVisitById(visit.id)?.syncStatus)

        // Step 2: Restore network connection to ONLINE
        repository.setNetworkMode(NetworkMode.ONLINE)

        // Step 3: Trigger retry sync
        val retryResult = repository.syncPendingVisits()
        assertEquals(1, retryResult.syncedCount)
        assertEquals(0, retryResult.failedCount)

        // Step 4: Verify local data is updated to SYNCED and stored on server
        assertEquals(SyncStatus.SYNCED, fakeLocalDataSource.getVisitById(visit.id)?.syncStatus)
        assertTrue(fakeRemoteApi.isVisitSyncedOnServer(visit.id))
    }
}

class FakeLocalDataSource : RoomShopVisitLocalDataSource(DummyDao()) {

    private val visitsMap = mutableMapOf<String, ShopVisit>()
    private val _flow = MutableStateFlow<List<ShopVisit>>(emptyList())
    override val visitsFlow: Flow<List<ShopVisit>> = _flow.asStateFlow()

    override suspend fun insertVisit(visit: ShopVisit): Long {
        visitsMap[visit.id] = visit
        _flow.value = visitsMap.values.sortedByDescending { it.createdAt }
        return 1L
    }

    override suspend fun updateSyncStatus(
        id: String,
        status: SyncStatus,
        errorMessage: String?
    ): Int {
        val existing = visitsMap[id] ?: return 0
        val updated = existing.copy(
            syncStatus = status,
            lastSyncAttempt = System.currentTimeMillis(),
            syncErrorMessage = errorMessage
        )
        visitsMap[id] = updated
        _flow.value = visitsMap.values.sortedByDescending { it.createdAt }
        return 1
    }

    override suspend fun getPendingOrFailedVisits(): List<ShopVisit> {
        return visitsMap.values.filter { it.syncStatus != SyncStatus.SYNCED }
    }

    override suspend fun getVisitById(id: String): ShopVisit? {
        return visitsMap[id]
    }
}

private class DummyDao : ShopVisitDao {
    override fun getAllVisitsFlow(): Flow<List<ShopVisitEntity>> = MutableStateFlow(emptyList())
    override suspend fun insertVisit(entity: ShopVisitEntity): Long = 1L
    override suspend fun updateSyncStatus(
        id: String,
        status: String,
        lastAttempt: Long,
        errorMessage: String?
    ): Int = 1
    override suspend fun getPendingOrFailedVisits(): List<ShopVisitEntity> = emptyList()
    override suspend fun getVisitById(id: String): ShopVisitEntity? = null
}
