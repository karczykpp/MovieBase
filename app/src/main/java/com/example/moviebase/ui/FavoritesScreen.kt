package com.example.moviebase.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moviebase.data.model.TmdbMovie
import com.example.moviebase.data.local.MovieEntity

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder

@Composable
fun FavoritesScreen(
    viewModel: MovieViewModel,
    onMovieClick: (TmdbMovie) -> Unit
) {
    val favorites by viewModel.favorites.collectAsState(initial = emptyList())

    if (favorites.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Nie masz jeszcze ulubionych filmów",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Twoje ulubione",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites) { movieEntity ->
                    val tmdbMovie = TmdbMovie(
                        id = movieEntity.id,
                        title = movieEntity.title,
                        posterPath = movieEntity.posterPath,
                        overview = movieEntity.overview,
                        voteAverage = movieEntity.voteAverage,
                        releaseDate = movieEntity.releaseDate
                    )
                    MovieRow(
                        movie = tmdbMovie,
                        userRating = movieEntity.userRating,
                        onClick = { onMovieClick(tmdbMovie) }
                    )
                }
            }
        }
    }
}
