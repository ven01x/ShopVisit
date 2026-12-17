package com.example.shopvisit.ui.screens.logvisit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.domain.usecase.LogVisitUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogVisitFormState(
    val shopName: String = "",
    val outcome: VisitOutcome = VisitOutcome.SALE,
    val note: String = "",
    val photoUri: String? = null,
    val isSaving: Boolean = false,
    val shopNameError: String? = null,
    val isSavedSuccess: Boolean = false
)

class LogVisitViewModel(
    private val logVisitUseCase: LogVisitUseCase
) : ViewModel() {

    private val _formState = MutableStateFlow(LogVisitFormState())
    val formState: StateFlow<LogVisitFormState> = _formState.asStateFlow()

    fun onShopNameChanged(name: String) {
        _formState.update {
            it.copy(
                shopName = name,
                shopNameError = if (name.isNotBlank()) null else it.shopNameError
            )
        }
    }

    fun onOutcomeSelected(outcome: VisitOutcome) {
        _formState.update { it.copy(outcome = outcome) }
    }

    fun onNoteChanged(note: String) {
        _formState.update { it.copy(note = note) }
    }

    fun onPhotoAttached(photoUri: String?) {
        _formState.update { it.copy(photoUri = photoUri) }
    }

    fun removePhoto() {
        _formState.update { it.copy(photoUri = null) }
    }

    fun saveVisit() {
        val current = _formState.value
        if (current.shopName.isBlank()) {
            _formState.update { it.copy(shopNameError = "Shop name is required") }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true) }
            val result = logVisitUseCase(
                shopName = current.shopName,
                outcome = current.outcome,
                note = current.note,
                photoUri = current.photoUri
            )

            if (result.isSuccess) {
                _formState.update { it.copy(isSaving = false, isSavedSuccess = true) }
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to save visit"
                _formState.update { it.copy(isSaving = false, shopNameError = errorMsg) }
            }
        }
    }
}
