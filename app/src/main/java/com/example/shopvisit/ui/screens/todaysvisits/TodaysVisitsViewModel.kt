package com.example.shopvisit.ui.screens.todaysvisits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.SyncStatus
import com.example.shopvisit.data.remote.NetworkMode
import com.example.shopvisit.domain.repository.VisitRepository
import com.example.shopvisit.domain.usecase.GetTodaysVisitsUseCase
import com.example.shopvisit.domain.usecase.SetNetworkModeUseCase
import com.example.shopvisit.domain.usecase.SyncVisitsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodaysVisitsUiState(
    val visits: List<ShopVisit> = emptyList(),
    val networkMode: NetworkMode = NetworkMode.ONLINE,
    val isSyncing: Boolean = false,
    val pendingSyncCount: Int = 0,
    val snackbarMessage: String? = null
)

class TodaysVisitsViewModel(
    getTodaysVisitsUseCase: GetTodaysVisitsUseCase,
    private val syncVisitsUseCase: SyncVisitsUseCase,
    private val setNetworkModeUseCase: SetNetworkModeUseCase,
    repository: VisitRepository
) : ViewModel() {

    private val _isSyncing = MutableStateFlow(false)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TodaysVisitsUiState> = combine(
        getTodaysVisitsUseCase(),
        repository.networkModeFlow,
        _isSyncing,
        _snackbarMessage
    ) { visits, networkMode, isSyncing, message ->
        val pendingCount = visits.count { it.syncStatus != SyncStatus.SYNCED }
        TodaysVisitsUiState(
            visits = visits,
            networkMode = networkMode,
            isSyncing = isSyncing,
            pendingSyncCount = pendingCount,
            snackbarMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodaysVisitsUiState()
    )

    fun syncPendingVisits() {
        viewModelScope.launch {
            _isSyncing.value = true
            val result = syncVisitsUseCase()
            _isSyncing.value = false

            if (result.totalAttempted == 0) {
                _snackbarMessage.value = "All visits are synced!"
            } else if (result.failedCount == 0) {
                _snackbarMessage.value = "Successfully synced ${result.syncedCount} visit(s)!"
            } else {
                _snackbarMessage.value = "Synced ${result.syncedCount}/${result.totalAttempted}. ${result.failedCount} failed."
            }
        }
    }

    fun setNetworkMode(mode: NetworkMode) {
        setNetworkModeUseCase(mode)
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
