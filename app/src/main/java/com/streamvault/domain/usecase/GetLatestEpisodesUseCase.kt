package com.streamvault.domain.usecase

import com.streamvault.data.model.Episode
import com.streamvault.data.repository.MediaRepository
import javax.inject.Inject

class GetLatestEpisodesUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(page: Int = 1): Result<List<Episode>> {
        return try {
            Result.success(repository.getLatestEpisodes(page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
