package com.streamvault.presentation.tvshows

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.model.MediaItem
import com.streamvault.domain.usecase.GetLatestTvShowsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TvShowsUiState(
    val tvShows: List<MediaItem> = emptyList(),
    val currentPage: Int = 1,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
    val selectedGenre: String? = null,
    val sortBy: TvSortOption = TvSortOption.Popularity,
    val genres: List<String> = emptyList()
)

enum class TvSortOption(val label: String) {
    Popularity("Popularity"),
    Rating("Rating"),
    Year("Year")
}

@HiltViewModel
class TvShowsViewModel @Inject constructor(
    private val getLatestTvShowsUseCase: GetLatestTvShowsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TvShowsUiState())
    val uiState: StateFlow<TvShowsUiState> = _uiState.asStateFlow()

    private val allShows = mutableListOf<MediaItem>()

    init {
        loadTvShows()
    }

    fun loadTvShows() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, currentPage = 1)
            try {
                val result = getLatestTvShowsUseCase(1)
                allShows.clear()
                allShows.addAll(result.getOrDefault(emptyList()))
                val genres = allShows.flatMap { it.genre.split(",").map { g -> g.trim() } }.distinct().filter { it.isNotBlank() }.sorted()
                applyFilters()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    hasMore = result.getOrDefault(emptyList()).size >= 24,
                    genres = genres
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load TV shows"
                )
            }
        }
    }

    fun loadMore() {
        if (_uiState.value.isLoadingMore || !_uiState.value.hasMore) return
        viewModelScope.launch {
            val nextPage = _uiState.value.currentPage + 1
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            try {
                val result = getLatestTvShowsUseCase(nextPage)
                allShows.addAll(result.getOrDefault(emptyList()))
                applyFilters()
                _uiState.value = _uiState.value.copy(
                    currentPage = nextPage,
                    isLoadingMore = false,
                    hasMore = result.getOrDefault(emptyList()).size >= 24
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoadingMore = false)
            }
        }
    }

    fun filterByGenre(genre: String?) {
        _uiState.value = _uiState.value.copy(selectedGenre = genre)
        applyFilters()
    }

    fun sortBy(option: TvSortOption) {
        _uiState.value = _uiState.value.copy(sortBy = option)
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = allShows.toList()
        _uiState.value.selectedGenre?.let { genre ->
            filtered = filtered.filter { it.genre.contains(genre, ignoreCase = true) }
        }
        filtered = when (_uiState.value.sortBy) {
            TvSortOption.Rating -> filtered.sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 }
            TvSortOption.Year -> filtered.sortedByDescending { it.year }
            TvSortOption.Popularity -> filtered.sortedByDescending { it.popularity.toDoubleOrNull() ?: 0.0 }
        }
        _uiState.value = _uiState.value.copy(tvShows = filtered)
    }
}
