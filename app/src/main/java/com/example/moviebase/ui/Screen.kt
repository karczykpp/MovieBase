package com.example.moviebase.ui

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Main : Screen("main")
    object Settings : Screen("settings")
    object MovieDetail : Screen("movieDetail/{movieJson}") {
        fun createRoute(movieJson: String) = "movieDetail/$movieJson"
    }
}