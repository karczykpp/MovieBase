package com.example.moviebase.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moviebase.data.model.TmdbMovie
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import com.example.moviebase.data.model.CastMember
import com.example.moviebase.data.model.WatchProvider
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    movie: TmdbMovie,
    onNavigateBack: () -> Unit,
    viewModel: MovieViewModel = viewModel()
) {
    val favoriteMovie by viewModel.getFavoriteMovie(movie.id).collectAsState(initial = null)
    val isFavorite = favoriteMovie != null
    val cast by viewModel.castState.collectAsState()
    val providers by viewModel.providersState.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(movie.id) {
        viewModel.loadMovieDetails(movie.id)
    }

    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Wróć")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite(movie, !isFavorite) }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Ulubione",
                            tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Plakat i tytuł ...
            Box(
                modifier = Modifier
                    .size(160.dp, 240.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val posterUrl = movie.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" }
                AsyncImage(
                    model = posterUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(movie.title, style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(16.dp))

            // SEKACJA: TWOJA OCENA
            if (isFavorite) {
                Text("Twoja ocena:", style = MaterialTheme.typography.titleSmall)
                Row {
                    val userRating = favoriteMovie?.userRating ?: 0
                    for (i in 1..5) {
                        IconButton(onClick = { viewModel.updateRating(movie.id, i) }) {
                            Icon(
                                imageVector = if (i <= userRating) Icons.Filled.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                tint = if (i <= userRating) Color(0xFFFFD700) else Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SEKCJA: GDZIE OBEJRZEĆ
            if (providers.isNotEmpty()) {
                Text("Dostępne na:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(providers) { provider ->
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/original${provider.logoPath}",
                            contentDescription = provider.providerName,
                            modifier = Modifier.size(50.dp).clip(MaterialTheme.shapes.small)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SEKCJA: OBSADA
            if (cast.isNotEmpty()) {
                Text("Obsada:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(cast) { actor ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(80.dp)) {
                            AsyncImage(
                                model = actor.profilePath?.let { "https://image.tmdb.org/t/p/w200$it" },
                                contentDescription = actor.name,
                                modifier = Modifier.size(70.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Text(actor.name, style = MaterialTheme.typography.bodySmall, maxLines = 2, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Opis", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
            Text(movie.overview, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val url = "https://www.themoviedb.org/search?query=${Uri.encode(movie.title)}"
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sprawdź dostępność VOD")
            }
        }
    }
}