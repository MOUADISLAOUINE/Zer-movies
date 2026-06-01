package com.streamvault.domain.usecase

import com.streamvault.data.model.MediaItem
import com.streamvault.data.repository.MediaRepository
import javax.inject.Inject

class GetLatestMoviesUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(page: Int = 1): Result<List<MediaItem>> {
        return try {
            Result.success(repository.getLatestMovies(page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
