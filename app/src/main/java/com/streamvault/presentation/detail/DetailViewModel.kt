package com.streamvault.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.model.Episode
import com.streamvault.data.model.FavoriteEntity
import com.streamvault.data.model.MediaItemEntity
import com.streamvault.data.repository.FavoritesRepository
import com.streamvault.data.repository.HistoryRepository
import com.streamvault.data.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val mediaItem: MediaItemEntity? = null,
    val episodes: List<Episode> = emptyList(),
    val selectedSeason: Int = 1,
    val seasons: List<Int> = emptyList(),
    val isFavorite: Boolean = false,
    val similarItems: List<MediaItemEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val favoritesRepository: FavoritesRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadMedia(id: String, type: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val media = mediaRepository.getMediaById(id)
                val isFav = if (id.isNotBlank()) favoritesRepository.isFavorite(id).first() else false

                // Get similar items (same genre)
                var similar = emptyList<MediaItemEntity>()
                media?.let { m ->
                    val genres = m.genre.split(",").map { it.trim() }.firstOrNull()
                    if (genres != null) {
                        mediaRepository.getMediaByGenre(genres, type).first().let { items ->
                            similar = items.filter { it.id != m.id }.take(10)
                        }
                    }
                }

                _uiState.value = _uiState.value.copy(
                    mediaItem = media,
                    isFavorite = isFav,
                    similarItems = similar,
                    isLoading = false
                )

                // If TV show, load episodes
                if (type == "tv" && media?.imdbId != null) {
                    loadEpisodes(media.imdbId!!)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load details"
                )
            }
        }
    }

    private suspend fun loadEpisodes(imdbId: String) {
        try {
            val allEpisodes = mediaRepository.getLatestEpisodes(1)
            val showEpisodes = allEpisodes.filter { it.showImdbId == imdbId }
            val seasons = showEpisodes.map { it.seasonNumber }.distinct().sorted()
            val selectedSeason = seasons.firstOrNull() ?: 1
            val seasonEpisodes = showEpisodes.filter { it.seasonNumber == selectedSeason }

            _uiState.value = _uiState.value.copy(
                episodes = seasonEpisodes,
                selectedSeason = selectedSeason,
                seasons = seasons
            )
        } catch (_: Exception) { }
    }

    fun selectSeason(season: Int) {
        val imdbId = _uiState.value.mediaItem?.imdbId ?: return
        viewModelScope.launch {
            try {
                val allEpisodes = mediaRepository.getLatestEpisodes(1)
                val filtered = allEpisodes.filter { it.showImdbId == imdbId && it.seasonNumber == season }
                _uiState.value = _uiState.value.copy(
                    selectedSeason = season,
                    episodes = filtered
                )
            } catch (_: Exception) { }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val item = _uiState.value.mediaItem ?: return@launch
            if (_uiState.value.isFavorite) {
                favoritesRepository.removeFromFavorites(item.id)
            } else {
                favoritesRepository.addToFavorites(
                    FavoriteEntity(
                        id = item.id,
                        title = item.title,
                        posterUrl = item.posterUrl,
                        type = item.type,
                        imdbId = item.imdbId,
                        tmdbId = item.tmdbId,
                        embedUrl = item.embedUrl,
                        rating = item.rating,
                        year = item.year,
                        genre = item.genre
                    )
                )
            }
            _uiState.value = _uiState.value.copy(isFavorite = !_uiState.value.isFavorite)
        }
    }

    fun saveProgress(progressSeconds: Double, durationSeconds: Double) {
        viewModelScope.launch {
            val item = _uiState.value.mediaItem ?: return@launch
            historyRepository.saveProgress(
                com.streamvault.data.model.WatchHistoryEntity(
                    id = item.id,
                    title = item.title,
                    posterUrl = item.posterUrl,
                    type = item.type,
                    progressSeconds = progressSeconds,
                    durationSeconds = durationSeconds,
                    imdbId = item.imdbId,
                    tmdbId = item.tmdbId,
                    embedUrl = item.embedUrl,
                    lastWatched = System.currentTimeMillis()
                )
            )
        }
    }
}
