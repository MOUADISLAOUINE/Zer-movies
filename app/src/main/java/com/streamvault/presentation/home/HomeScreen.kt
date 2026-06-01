package com.streamvault.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.streamvault.data.model.MediaItem
import com.streamvault.presentation.components.HeroBanner
import com.streamvault.presentation.components.MediaRow

@Composable
fun HomeScreen(
    onMovieClick: (String, String) -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllTvShows: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
    ) {
        if (uiState.isLoading && uiState.heroItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFE50914))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero Banner
                HeroBanner(
                    items = uiState.heroItems,
                    onItemClick = { item ->
                        onMovieClick(item.id, item.type)
                    }
                )

                // Continue Watching
                if (uiState.continueWatching.isNotEmpty()) {
                    MediaRow(
                        title = "Continue Watching",
                        items = uiState.continueWatching.map { history ->
                            MediaItem(
                                id = history.id,
                                title = history.title,
                                posterUrl = history.posterUrl,
                                type = history.type,
                                rating = "",
                                genre = "",
                                year = "",
                                imdbId = history.imdbId,
                                tmdbId = history.tmdbId,
                                embedUrl = history.embedUrl
                            )
                        },
                        onItemClick = { item ->
                            onMovieClick(item.id, item.type)
                        },
                        showProgress = { item ->
                            val history = uiState.continueWatching.find { it.id == item.id }
                            if (history != null && history.durationSeconds > 0) {
                                (history.progressSeconds / history.durationSeconds).toFloat()
                            } else -1f
                        }
                    )
                }

                // Latest Movies
                MediaRow(
                    title = "Latest Movies",
                    items = uiState.latestMovies,
                    onItemClick = { item ->
                        onMovieClick(item.id, item.type)
                    },
                    onSeeAll = onSeeAllMovies
                )

                // Latest TV Shows
                MediaRow(
                    title = "Latest TV Shows",
                    items = uiState.latestTvShows,
                    onItemClick = { item ->
                        onMovieClick(item.id, item.type)
                    },
                    onSeeAll = onSeeAllTvShows
                )

                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Error banner
        if (uiState.error != null && !uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE50914).copy(alpha = 0.9f))
                    .padding(12.dp)
            ) {
                TextButton(
                    onClick = { viewModel.loadHomeData() },
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = uiState.error ?: "Error",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
