package com.streamvault.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.streamvault.presentation.detail.DetailScreen
import com.streamvault.presentation.history.HistoryScreen
import com.streamvault.presentation.home.HomeScreen
import com.streamvault.presentation.movies.MoviesScreen
import com.streamvault.presentation.onboarding.OnboardingScreen
import com.streamvault.presentation.player.PlayerScreen
import com.streamvault.presentation.search.SearchScreen
import com.streamvault.presentation.settings.SettingsScreen
import com.streamvault.presentation.tvshows.TvShowsScreen
import com.streamvault.presentation.watchlist.WatchlistScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    onOnboardingComplete: suspend () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) }
    ) {
        composable(Screen.Onboarding.route) {
            val scope = rememberCoroutineScope()
            OnboardingScreen(
                onNavigateToHome = {
                    scope.launch {
                        onOnboardingComplete()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onMovieClick = { id, type ->
                    navController.navigate(Screen.Detail.createRoute(id, type))
                },
                onSeeAllMovies = { navController.navigate(Screen.Movies.route) },
                onSeeAllTvShows = { navController.navigate(Screen.TvShows.route) }
            )
        }

        composable(Screen.Movies.route) {
            MoviesScreen(
                onMovieClick = { id ->
                    navController.navigate(Screen.Detail.createRoute(id, "movie"))
                }
            )
        }

        composable(Screen.TvShows.route) {
            TvShowsScreen(
                onTvShowClick = { id ->
                    navController.navigate(Screen.Detail.createRoute(id, "tv"))
                }
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onMovieClick = { id, type ->
                    navController.navigate(Screen.Detail.createRoute(id, type))
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("id") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            val type = backStackEntry.arguments?.getString("type") ?: "movie"
            DetailScreen(
                mediaId = id,
                mediaType = type,
                onBack = { navController.popBackStack() },
                onPlay = { mediaId, mediaType, season, episode ->
                    navController.navigate(
                        Screen.Player.createRoute(mediaId, mediaType, season, episode)
                    )
                }
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument("id") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType },
                navArgument("season") { type = NavType.IntType; defaultValue = 0 },
                navArgument("episode") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            val type = backStackEntry.arguments?.getString("type") ?: "movie"
            val season = backStackEntry.arguments?.getInt("season") ?: 0
            val episode = backStackEntry.arguments?.getInt("episode") ?: 0
            PlayerScreen(
                mediaId = id,
                mediaType = type,
                season = season,
                episode = episode,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Watchlist.route) {
            WatchlistScreen(
                onMovieClick = { id, type ->
                    navController.navigate(Screen.Detail.createRoute(id, type))
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onMovieClick = { id, type ->
                    navController.navigate(Screen.Detail.createRoute(id, type))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
