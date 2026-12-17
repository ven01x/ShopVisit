package com.example.shopvisit.domain.usecase

import com.example.shopvisit.data.model.ShopVisit
import com.example.shopvisit.data.model.VisitOutcome
import com.example.shopvisit.domain.repository.VisitRepository

class LogVisitUseCase(private val repository: VisitRepository) {

    suspend operator fun invoke(
        shopName: String,
        outcome: VisitOutcome,
        note: String,
        photoUri: String? = null
    ): Result<ShopVisit> {
        val trimmedName = shopName.trim()
        if (trimmedName.isBlank()) {
            return Result.failure(IllegalArgumentException("Shop name cannot be blank"))
        }

        return try {
            val visit = repository.logVisit(
                shopName = trimmedName,
                outcome = outcome,
                note = note.trim(),
                photoUri = photoUri
            )
            Result.success(visit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
