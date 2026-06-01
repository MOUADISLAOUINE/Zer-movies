package com.streamvault.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Movies : Screen("movies")
    data object TvShows : Screen("tv_shows")
    data object Search : Screen("search")
    data object Detail : Screen("detail/{id}/{type}") {
        fun createRoute(id: String, type: String) = "detail/$id/$type"
    }
    data object Player : Screen("player/{id}/{type}?season={season}&episode={episode}") {
        fun createRoute(id: String, type: String, season: Int = 0, episode: Int = 0): String {
            return "player/$id/$type?season=$season&episode=$episode"
        }
    }
    data object Watchlist : Screen("watchlist")
    data object History : Screen("history")
    data object Settings : Screen("settings")
}
