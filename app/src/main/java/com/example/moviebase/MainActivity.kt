package com.example.moviebase

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moviebase.data.model.TmdbMovie
import com.example.moviebase.ui.AuthScreen
import com.example.moviebase.ui.AuthViewModel
import com.example.moviebase.ui.MainScreen
import com.example.moviebase.ui.MovieDetailScreen
import com.example.moviebase.ui.Screen
import com.example.moviebase.ui.theme.MovieBaseTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.moviebase.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Obsługa przyznania lub odrzucenia uprawnienia
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val systemTheme = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemTheme) }

            MovieBaseTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()

                    // Definiujemy główny graf nawigacji
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Auth.route
                    ) {
                        // 1. Ekran Logowania i Rejestracji
                        composable(Screen.Auth.route) {
                            AuthScreen(
                                viewModel = authViewModel,
                                onNavigateToMain = {
                                    navController.navigate(Screen.Main.route) {
                                        // Czyścimy historię, by przycisk "Wstecz" nie cofał do logowania
                                        popUpTo(Screen.Auth.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Ekran Główny (Wyszukiwarka + Ulubione + Ustawienia)
                        composable(Screen.Main.route) {
                            MainScreen(
                                onNavigateToDetail = { movie: TmdbMovie ->
                                    val movieJson = Uri.encode(Json.encodeToString<TmdbMovie>(movie))
                                    navController.navigate(Screen.MovieDetail.createRoute(movieJson))
                                },
                                isDarkTheme = isDarkTheme,
                                onThemeToggle = { isDarkTheme = !isDarkTheme },
                                onLogout = {
                                    authViewModel.signOut()
                                    navController.navigate(Screen.Auth.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 3. Ekran Szczegółów Filmu
                        composable(Screen.MovieDetail.route) { backStackEntry ->
                            // Odbieramy parametr z nawigacji
                            val movieJson = backStackEntry.arguments?.getString("movieJson")

                            // Dekodujemy tekst z powrotem na obiekt TmdbMovie
                            val movie = movieJson?.let {
                                Json.decodeFromString<TmdbMovie>(Uri.decode(it))
                            }

                            if (movie != null) {
                                MovieDetailScreen(
                                    movie = movie,
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                        // 4. Ekran Ustawień usunięty stąd, bo jest wewnątrz MainScreen (Tab)
                    }
                }
            }
        }
    }
}