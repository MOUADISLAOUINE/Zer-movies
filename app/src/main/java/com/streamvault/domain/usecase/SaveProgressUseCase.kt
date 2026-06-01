package com.streamvault.domain.usecase

import com.streamvault.data.model.WatchHistoryEntity
import com.streamvault.data.repository.HistoryRepository
import javax.inject.Inject

class SaveProgressUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(entity: WatchHistoryEntity) {
        historyRepository.saveProgress(entity)
    }
}
