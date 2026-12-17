package com.example.shopvisit.domain.usecase

import com.example.shopvisit.data.model.SyncResult
import com.example.shopvisit.domain.repository.VisitRepository

class SyncVisitsUseCase(private val repository: VisitRepository) {

    suspend operator fun invoke(): SyncResult {
        return repository.syncPendingVisits()
    }
}
