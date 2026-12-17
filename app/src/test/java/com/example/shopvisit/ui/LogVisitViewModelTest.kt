package com.example.shopvisit.ui

import com.example.shopvisit.data.model.SyncStatus
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.data.remote.FakeVisitRemoteApi
import com.example.shopvisit.data.repository.VisitRepositoryImpl
import com.example.shopvisit.domain.usecase.LogVisitUseCase
import com.example.shopvisit.repository.FakeLocalDataSource
import com.example.shopvisit.ui.screens.logvisit.LogVisitViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LogVisitViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private lateinit var viewModel: LogVisitViewModel
    private lateinit var repository: VisitRepositoryImpl
    private lateinit var localDataSource: FakeLocalDataSource

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        localDataSource = FakeLocalDataSource()
        val remoteApi = FakeVisitRemoteApi()
        repository = VisitRepositoryImpl(
            localDataSource = localDataSource,
            remoteApi = remoteApi,
            scope = testScope
        )
        val logVisitUseCase = LogVisitUseCase(repository)
        viewModel = LogVisitViewModel(logVisitUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveVisit_whenShopNameIsBlank_showsError() = runTest(testDispatcher) {
        viewModel.onShopNameChanged("   ")
        viewModel.saveVisit()

        val state = viewModel.formState.value
        assertEquals("Shop name is required", state.shopNameError)
        assertEquals(false, state.isSavedSuccess)
    }

    @Test
    fun saveVisit_withShopNameOutcomeAndNote_savesSuccessfully() = runTest(testDispatcher) {
        viewModel.onShopNameChanged("Mama's Grocery Store")
        viewModel.onOutcomeSelected(VisitOutcome.SALE)
        viewModel.onNoteChanged("Restocked 15 sodas")
        viewModel.saveVisit()

        val state = viewModel.formState.value
        assertNull(state.shopNameError)
        assertTrue(state.isSavedSuccess)

        val savedVisits = localDataSource.visitsFlow.first()
        assertEquals(1, savedVisits.size)
        val visit = savedVisits.first()
        assertEquals("Mama's Grocery Store", visit.shopName)
        assertEquals(VisitOutcome.SALE, visit.outcome)
        assertEquals("Restocked 15 sodas", visit.note)

        // Trigger repository sync explicitly to verify sync update
        repository.syncPendingVisits()
        val syncedVisit = localDataSource.visitsFlow.first().first()
        assertEquals(SyncStatus.SYNCED, syncedVisit.syncStatus)
    }
}
