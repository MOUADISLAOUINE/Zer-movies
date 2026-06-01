package com.streamvault.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.model.FavoriteEntity
import com.streamvault.data.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WatchlistUiState(
    val favorites: List<FavoriteEntity> = emptyList(),
    val filterType: String? = null, // null = all, "movie" or "tv"
    val isLoading: Boolean = true
)

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchlistUiState())
    val uiState: StateFlow<WatchlistUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            favoritesRepository.getAllFavorites().collect { favorites ->
                _uiState.value = _uiState.value.copy(
                    favorites = favorites,
                    isLoading = false
                )
                applyFilter()
            }
        }
    }

    fun filterByType(type: String?) {
        _uiState.value = _uiState.value.copy(filterType = type)
        applyFilter()
    }

    private fun applyFilter() {
        // filter is applied in collect above, but we refilter locally
        viewModelScope.launch {
            favoritesRepository.getAllFavorites().collect { all ->
                val filtered = if (_uiState.value.filterType != null) {
                    all.filter { it.type == _uiState.value.filterType }
                } else all
                _uiState.value = _uiState.value.copy(favorites = filtered)
            }
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            favoritesRepository.removeFromFavorites(id)
        }
    }
}
