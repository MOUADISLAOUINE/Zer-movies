package com.streamvault.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.model.WatchHistoryEntity
import com.streamvault.data.repository.HistoryRepository
import com.streamvault.data.repository.MediaRepository
import com.streamvault.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerUiState(
    val embedUrl: String = "",
    val title: String = "",
    val posterUrl: String = "",
    val progressSeconds: Double = 0.0,
    val durationSeconds: Double = 0.0,
    val isPlaying: Boolean = false,
    val isCompleted: Boolean = false,
    val showNextEpisode: Boolean = false,
    val mediaId: String = "",
    val mediaType: String = "movie",
    val imdbId: String? = null,
    val tmdbId: String? = null,
    val season: Int = 0,
    val episode: Int = 0
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var saveProgressJob: Job? = null
    private var lastSavedProgress = 0.0

    fun initialize(mediaId: String, mediaType: String, season: Int = 0, episode: Int = 0) {
        viewModelScope.launch {
            var cachedEmbedUrl = ""
            var title = mediaId
            var posterUrl = ""
            var imdbId: String? = null
            var tmdbId: String? = null
            var resumeAt = 0.0

            val cached = mediaRepository.getMediaById(mediaId)
            if (cached != null) {
                title = cached.title
                posterUrl = cached.posterUrl
                imdbId = cached.imdbId
                tmdbId = cached.tmdbId
                cachedEmbedUrl = cached.embedUrl
            }

            val history = historyRepository.getHistoryById(mediaId)
            if (history != null) {
                resumeAt = history.progressSeconds
            }

            val finalUrl = buildPlayerUrl(
                cachedEmbedUrl = cachedEmbedUrl,
                imdbId = imdbId,
                tmdbId = tmdbId,
                mediaId = mediaId,
                mediaType = mediaType,
                season = season,
                episode = episode,
                resumeAt = resumeAt
            )

            _uiState.value = PlayerUiState(
                embedUrl = finalUrl,
                title = title,
                posterUrl = posterUrl,
                mediaId = mediaId,
                mediaType = mediaType,
                imdbId = imdbId,
                tmdbId = tmdbId,
                season = season,
                episode = episode
            )
        }
    }

    fun onPlayerEvent(event: PlayerEventData) {
        when (event.playerStatus) {
            "playing" -> {
                _uiState.value = _uiState.value.copy(isPlaying = true)
                startAutoSave(event.playerProgress, event.playerDuration)
            }
            "paused" -> {
                _uiState.value = _uiState.value.copy(isPlaying = false)
                saveFinalProgress(event.playerProgress, event.playerDuration)
            }
            "completed" -> {
                _uiState.value = _uiState.value.copy(
                    isPlaying = false,
                    isCompleted = true,
                    showNextEpisode = _uiState.value.mediaType == "tv"
                )
                saveFinalProgress(event.playerDuration, event.playerDuration)
            }
            "seeked" -> {
                saveFinalProgress(event.playerProgress, event.playerDuration)
            }
        }
    }

    private fun startAutoSave(progress: Double, duration: Double) {
        saveProgressJob?.cancel()
        _uiState.value = _uiState.value.copy(
            progressSeconds = progress,
            durationSeconds = duration
        )
        saveProgressJob = viewModelScope.launch {
            while (true) {
                delay(10_000) // Save every 10 seconds
                if (_uiState.value.progressSeconds > lastSavedProgress) {
                    saveProgress(_uiState.value.progressSeconds)
                    lastSavedProgress = _uiState.value.progressSeconds
                }
            }
        }
    }

    private fun saveFinalProgress(progress: Double, duration: Double) {
        _uiState.value = _uiState.value.copy(
            progressSeconds = progress,
            durationSeconds = duration
        )
        saveProgress(progress)
        saveProgressJob?.cancel()
    }

    private fun saveProgress(progress: Double) {
        viewModelScope.launch {
            val state = _uiState.value
            historyRepository.saveProgress(
                WatchHistoryEntity(
                    id = state.mediaId,
                    title = state.title,
                    posterUrl = state.posterUrl,
                    type = state.mediaType,
                    progressSeconds = progress,
                    durationSeconds = state.durationSeconds,
                    season = state.season,
                    episode = state.episode,
                    imdbId = state.imdbId,
                    tmdbId = state.tmdbId,
                    lastWatched = System.currentTimeMillis()
                )
            )
        }
    }

    fun dismissNextEpisode() {
        _uiState.value = _uiState.value.copy(showNextEpisode = false)
    }

    override fun onCleared() {
        super.onCleared()
        saveProgressJob?.cancel()
        // Final save
        if (_uiState.value.progressSeconds > 0) {
            saveProgress(_uiState.value.progressSeconds)
        }
    }

    private fun buildPlayerUrl(
        cachedEmbedUrl: String = "",
        imdbId: String? = null,
        tmdbId: String? = null,
        mediaId: String = "",
        mediaType: String = "movie",
        season: Int = 0,
        episode: Int = 0,
        resumeAt: Double = 0.0
    ): String {
        // 1. Use embed_url from API if available
        val base = if (cachedEmbedUrl.isNotBlank()) {
            cachedEmbedUrl
        } else {
            // 2. Build from tmdb_id or imdb_id or fallback to mediaId
            val id = tmdbId ?: imdbId ?: mediaId
            if (id.isBlank()) return ""
            val path = when (mediaType) {
                "tv" -> {
                    if (season > 0 && episode > 0) "tv/$id/$season/$episode"
                    else "tv/$id"
                }
                else -> "movie/$id"
            }
            "${Constants.PLAYER_BASE_URL}$path"
        }

        val separator = if (base.contains("?")) "&" else "?"
        return "$base${separator}primaryColor=${Constants.PRIMARY_COLOR}&autoplay=1&resumeAt=${resumeAt.toInt()}&lang=${Constants.DEFAULT_SUBTITLE_LANG}&showTitle=false"
    }
}
