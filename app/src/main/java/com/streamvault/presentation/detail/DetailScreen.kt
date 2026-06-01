package com.streamvault.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.streamvault.data.model.MediaItemEntity
import com.streamvault.presentation.components.EpisodeItem
import com.streamvault.presentation.components.GenreChip
import com.streamvault.presentation.components.MediaRowHeader
import com.streamvault.presentation.components.PosterCard
import com.streamvault.util.toGenreList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    mediaId: String,
    mediaType: String,
    onBack: () -> Unit,
    onPlay: (String, String, Int, Int) -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(mediaId, mediaType) {
        viewModel.loadMedia(mediaId, mediaType)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            if (uiState.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (uiState.isFavorite) "Remove from watchlist" else "Add to watchlist",
                            tint = if (uiState.isFavorite) Color(0xFFE50914) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color(0xFF0A0A0A)
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFE50914))
            }
        } else {
            val item = uiState.mediaItem
            if (item == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Content not found", color = Color(0xFFA3A3A3))
                }
            } else {
                DetailContent(
                    item = item,
                    uiState = uiState,
                    onPlay = { season, episode ->
                        onPlay(item.id, item.type, season, episode)
                    },
                    onSeasonSelect = { viewModel.selectSeason(it) },
                    padding = padding
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    item: MediaItemEntity,
    uiState: DetailUiState,
    onPlay: (Int, Int) -> Unit,
    onSeasonSelect: (Int) -> Unit,
    padding: androidx.compose.foundation.layout.PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        // Backdrop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xFF0A0A0A))
                        )
                    )
            )
        }

        // Title and metadata
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.rating.isNotBlank()) {
                    Text(
                        text = "\u2B50 ${item.rating}",
                        color = Color(0xFFF5C518),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                if (item.year.isNotBlank()) {
                    Text(
                        text = item.year,
                        color = Color(0xFFA3A3A3),
                        fontSize = 14.sp
                    )
                }
            }

            // Genre chips
            if (item.genre.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(item.genre.toGenreList()) { genre ->
                        GenreChip(genre = genre, onClick = { })
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Play button
            Button(
                onClick = { onPlay(0, 0) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE50914)
                )
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Play",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Episodes section for TV shows
            if (uiState.seasons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Episodes",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Season tabs
                TabRow(
                    selectedTabIndex = uiState.seasons.indexOf(uiState.selectedSeason).coerceAtLeast(0),
                    containerColor = Color(0xFF141414),
                    contentColor = Color(0xFFE50914)
                ) {
                    uiState.seasons.forEach { season ->
                        Tab(
                            selected = uiState.selectedSeason == season,
                            onClick = { onSeasonSelect(season) },
                            text = {
                                Text(
                                    text = "Season $season",
                                    color = if (uiState.selectedSeason == season) Color(0xFFE50914) else Color(0xFFA3A3A3),
                                    fontSize = 13.sp
                                )
                            }
                        )
                    }
                }

                // Episode list
                uiState.episodes.forEach { episode ->
                    EpisodeItem(
                        episode = episode,
                        onClick = { onPlay(episode.seasonNumber, episode.episodeNumber) }
                    )
                }
            }

            // Similar items
            if (uiState.similarItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                MediaRowHeader(title = "More Like This")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(start = 16.dp)
                ) {
                    items(uiState.similarItems) { similar ->
                        PosterCard(
                            imageUrl = similar.posterUrl,
                            title = similar.title,
                            rating = similar.rating,
                            onClick = { }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
