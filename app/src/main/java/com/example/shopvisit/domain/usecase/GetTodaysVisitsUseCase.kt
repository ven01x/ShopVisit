package com.example.shopvisit.domain.usecase

import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow

class GetTodaysVisitsUseCase(private val repository: VisitRepository) {

    operator fun invoke(): Flow<List<ShopVisit>> {
        return repository.visitsFlow
    }
}
