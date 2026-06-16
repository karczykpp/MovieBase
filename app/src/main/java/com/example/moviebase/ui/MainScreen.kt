package com.example.moviebase.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviebase.data.model.TmdbMovie

import androidx.compose.material.icons.filled.Settings

@Composable
fun MainScreen(
    onNavigateToDetail: (TmdbMovie) -> Unit,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val movieViewModel: MovieViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Szukaj") },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Szukaj") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Ulubione") },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Ulubione") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("Ustawienia") },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Ustawienia") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> SearchScreen(
                    viewModel = movieViewModel,
                    onMovieClick = onNavigateToDetail
                )

                1 -> FavoritesScreen(
                    viewModel = movieViewModel,
                    onMovieClick = onNavigateToDetail
                )
                
                2 -> SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle,
                    onLogout = onLogout
                )
            }
        }
    }
}