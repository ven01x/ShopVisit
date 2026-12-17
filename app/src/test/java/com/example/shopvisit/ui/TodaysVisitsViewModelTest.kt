package com.example.shopvisit.ui

import com.example.shopvisit.data.model.SyncStatus
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.data.remote.FakeVisitRemoteApi
import com.example.shopvisit.data.remote.NetworkMode
import com.example.shopvisit.data.repository.VisitRepositoryImpl
import com.example.shopvisit.domain.usecase.GetTodaysVisitsUseCase
import com.example.shopvisit.domain.usecase.SetNetworkModeUseCase
import com.example.shopvisit.domain.usecase.SyncVisitsUseCase
import com.example.shopvisit.repository.FakeLocalDataSource
import com.example.shopvisit.ui.screens.todaysvisits.TodaysVisitsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodaysVisitsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private lateinit var viewModel: TodaysVisitsViewModel
    private lateinit var repository: VisitRepositoryImpl
    private lateinit var localDataSource: FakeLocalDataSource
    private lateinit var remoteApi: FakeVisitRemoteApi

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        localDataSource = FakeLocalDataSource()
        remoteApi = FakeVisitRemoteApi(NetworkMode.OFFLINE)
        repository = VisitRepositoryImpl(
            localDataSource = localDataSource,
            remoteApi = remoteApi,
            scope = testScope
        )

        val getVisitsUseCase = GetTodaysVisitsUseCase(repository)
        val syncVisitsUseCase = SyncVisitsUseCase(repository)
        val setNetworkModeUseCase = SetNetworkModeUseCase(repository)

        viewModel = TodaysVisitsViewModel(
            getTodaysVisitsUseCase = getVisitsUseCase,
            syncVisitsUseCase = syncVisitsUseCase,
            setNetworkModeUseCase = setNetworkModeUseCase,
            repository = repository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_reflectsLoggedVisitsAndPendingCount() = runTest(testDispatcher) {
        backgroundScope.launch { viewModel.uiState.collect {} }

        repository.logVisit(
            shopName = "Bookstore",
            outcome = VisitOutcome.FOLLOW_UP,
            note = "Need catalog"
        )

        val state = viewModel.uiState.value
        assertEquals(1, state.visits.size)
        assertEquals("Bookstore", state.visits.first().shopName)
        assertEquals(NetworkMode.OFFLINE, state.networkMode)
        assertEquals(1, state.pendingSyncCount)
    }

    @Test
    fun syncPendingVisits_whenNetworkRestored_syncsAndUpdatesSnackbar() = runTest(testDispatcher) {
        backgroundScope.launch { viewModel.uiState.collect {} }

        repository.logVisit(
            shopName = "Supermarket",
            outcome = VisitOutcome.SALE,
            note = "Order placed"
        )

        // Restore network to online and trigger sync
        viewModel.setNetworkMode(NetworkMode.ONLINE)
        repository.syncPendingVisits()
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(0, state.pendingSyncCount)
        assertEquals(SyncStatus.SYNCED, state.visits.first().syncStatus)
    }
}
