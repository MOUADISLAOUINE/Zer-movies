package com.streamvault.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.model.MediaItem
import com.streamvault.domain.usecase.GetLatestMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MoviesUiState(
    val movies: List<MediaItem> = emptyList(),
    val currentPage: Int = 1,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
    val selectedGenre: String? = null,
    val sortBy: SortOption = SortOption.Popularity,
    val genres: List<String> = emptyList()
)

enum class SortOption(val label: String) {
    Popularity("Popularity"),
    Rating("Rating"),
    Year("Year")
}

@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val getLatestMoviesUseCase: GetLatestMoviesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    private val allMovies = mutableListOf<MediaItem>()

    init {
        loadMovies()
    }

    fun loadMovies() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, currentPage = 1)
            try {
                val result = getLatestMoviesUseCase(1)
                allMovies.clear()
                allMovies.addAll(result.getOrDefault(emptyList()))
                val genres = allMovies.flatMap { it.genre.split(",").map { g -> g.trim() } }.distinct().filter { it.isNotBlank() }.sorted()
                applyFilters()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    hasMore = result.getOrDefault(emptyList()).size >= 24,
                    genres = genres
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load movies"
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
                val result = getLatestMoviesUseCase(nextPage)
                allMovies.addAll(result.getOrDefault(emptyList()))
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

    fun sortBy(option: SortOption) {
        _uiState.value = _uiState.value.copy(sortBy = option)
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = allMovies.toList()
        _uiState.value.selectedGenre?.let { genre ->
            filtered = filtered.filter { it.genre.contains(genre, ignoreCase = true) }
        }
        filtered = when (_uiState.value.sortBy) {
            SortOption.Rating -> filtered.sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 }
            SortOption.Year -> filtered.sortedByDescending { it.year }
            SortOption.Popularity -> filtered.sortedByDescending { it.popularity.toDoubleOrNull() ?: 0.0 }
        }
        _uiState.value = _uiState.value.copy(movies = filtered)
    }
}
