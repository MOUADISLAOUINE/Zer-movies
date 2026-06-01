package com.streamvault.data.repository

import com.streamvault.data.api.VidApiService
import com.streamvault.data.db.MediaItemDao
import com.streamvault.data.model.Episode
import com.streamvault.data.model.EpisodeDto
import com.streamvault.data.model.MediaItem
import com.streamvault.data.model.MediaItemEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepository @Inject constructor(
    private val apiService: VidApiService,
    private val mediaItemDao: MediaItemDao
) {
    private val cacheDuration = 30 * 60 * 1000L // 30 minutes

    suspend fun getLatestMovies(page: Int = 1): List<MediaItem> {
        val response = apiService.getLatestMovies(page)
        val items = response.items.map { MediaItemEntity.fromDto(it) }
        if (page == 1) {
            mediaItemDao.insertAll(items)
        }
        return items.map { it.toMediaItem() }
    }

    suspend fun getLatestTvShows(page: Int = 1): List<MediaItem> {
        val response = apiService.getLatestTvShows(page)
        val items = response.items.map { MediaItemEntity.fromDto(it) }
        if (page == 1) {
            mediaItemDao.insertAll(items)
        }
        return items.map { it.toMediaItem() }
    }

    suspend fun getLatestEpisodes(page: Int = 1): List<Episode> {
        val response = apiService.getLatestEpisodes(page)
        return response.items.map { it.toEpisode() }
    }

    fun getCachedMediaByType(type: String): Flow<List<MediaItemEntity>> {
        return mediaItemDao.getMediaByType(type)
    }

    fun getMediaByGenre(genre: String, type: String): Flow<List<MediaItemEntity>> {
        return mediaItemDao.getMediaByGenre(genre, type)
    }

    fun searchMedia(query: String): Flow<List<MediaItemEntity>> {
        return mediaItemDao.searchMedia(query)
    }

    suspend fun getMediaById(id: String): MediaItemEntity? {
        return mediaItemDao.getMediaById(id)
    }

    suspend fun cacheMediaItems(items: List<MediaItemEntity>) {
        mediaItemDao.insertAll(items)
    }

    suspend fun clearCache() {
        mediaItemDao.clearAll()
    }
}

private fun EpisodeDto.toEpisode() = Episode(
    showTitle = showTitle,
    showTmdbId = showTmdbId,
    showImdbId = showImdbId,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeTitle = episodeTitle,
    airDate = airDate,
    embedUrl = embedUrl,
    posterUrl = posterUrl
)
