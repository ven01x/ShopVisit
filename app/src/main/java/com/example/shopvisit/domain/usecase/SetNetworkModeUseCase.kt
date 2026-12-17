package com.example.shopvisit.domain.usecase

import com.example.shopvisit.data.remote.NetworkMode
import com.example.shopvisit.domain.repository.VisitRepository

class SetNetworkModeUseCase(private val repository: VisitRepository) {

    operator fun invoke(mode: NetworkMode) {
        repository.setNetworkMode(mode)
    }
}
