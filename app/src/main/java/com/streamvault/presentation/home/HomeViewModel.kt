package com.streamvault.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.model.Episode
import com.streamvault.data.model.MediaItem
import com.streamvault.data.model.WatchHistoryEntity
import com.streamvault.data.repository.HistoryRepository
import com.streamvault.data.repository.MediaRepository
import com.streamvault.domain.usecase.GetLatestEpisodesUseCase
import com.streamvault.domain.usecase.GetLatestMoviesUseCase
import com.streamvault.domain.usecase.GetLatestTvShowsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val heroItems: List<MediaItem> = emptyList(),
    val latestMovies: List<MediaItem> = emptyList(),
    val latestTvShows: List<MediaItem> = emptyList(),
    val newEpisodes: List<Episode> = emptyList(),
    val continueWatching: List<WatchHistoryEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getLatestMoviesUseCase: GetLatestMoviesUseCase,
    private val getLatestTvShowsUseCase: GetLatestTvShowsUseCase,
    private val getLatestEpisodesUseCase: GetLatestEpisodesUseCase,
    private val mediaRepository: MediaRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
        observeContinueWatching()
    }

    private fun observeContinueWatching() {
        viewModelScope.launch {
            historyRepository.getRecentHistory(20).collect { history ->
                _uiState.value = _uiState.value.copy(continueWatching = history)
            }
        }
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val moviesResult = getLatestMoviesUseCase(1)
                val tvShowsResult = getLatestTvShowsUseCase(1)
                val episodesResult = getLatestEpisodesUseCase(1)

                val movies = moviesResult.getOrDefault(emptyList())
                val tvShows = tvShowsResult.getOrDefault(emptyList())
                val episodes = episodesResult.getOrDefault(emptyList())

                // Hero: mix of top movies and shows sorted by popularity
                val heroItems = (movies + tvShows)
                    .sortedByDescending { it.popularity.toDoubleOrNull() ?: 0.0 }
                    .take(5)

                _uiState.value = _uiState.value.copy(
                    heroItems = heroItems,
                    latestMovies = movies.take(20),
                    latestTvShows = tvShows.take(20),
                    newEpisodes = episodes.take(20),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load content"
                )
            }
        }
    }
}
