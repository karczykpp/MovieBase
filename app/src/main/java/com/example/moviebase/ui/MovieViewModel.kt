package com.example.moviebase.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebase.data.MovieRepository
import com.example.moviebase.data.local.MovieDatabase
import com.example.moviebase.data.local.MovieEntity
import com.example.moviebase.data.model.TmdbMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.moviebase.util.LocalNotificationHelper
import com.example.moviebase.util.SupabaseSyncHelper

import com.example.moviebase.data.supabase
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

import kotlinx.coroutines.ExperimentalCoroutinesApi

import io.github.jan.supabase.postgrest.postgrest
import com.example.moviebase.util.FavoriteMovieSupabase

import com.example.moviebase.data.model.CastMember
import com.example.moviebase.data.model.WatchProvider
import kotlinx.coroutines.flow.map

class MovieViewModel(application: Application) : AndroidViewModel(application) {
    private val db = MovieDatabase.getDatabase(getApplication())
    private val dao = db.movieDao()
    private val notificationHelper = LocalNotificationHelper(application)
    private val syncHelper = SupabaseSyncHelper()

    init {
        fetchFavoritesFromSupabase()
    }

    private fun getCurrentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    fun getFavoriteMovie(movieId: Int): Flow<MovieEntity?> {
        val userId = getCurrentUserId() ?: return flowOf(null)
        return dao.getFavoriteMovie(movieId, userId)
    }

    fun isFavorite(movieId: Int): Flow<Boolean> {
        val userId = getCurrentUserId() ?: return flowOf(false)
        return dao.getFavoriteMovie(movieId, userId).map { it != null }
    }

    fun toggleFavorite(movie: TmdbMovie, isFavorite: Boolean) {
        val userId = getCurrentUserId() ?: return
        viewModelScope.launch {
            val entity = MovieEntity(
                id = movie.id,
                userId = userId,
                title = movie.title,
                posterPath = movie.posterPath,
                overview = movie.overview,
                voteAverage = movie.voteAverage,
                releaseDate = movie.releaseDate
            )
            if (isFavorite) {
                dao.insertFavorite(entity)
                notificationHelper.showFavoriteNotification(movie.title)
                syncHelper.syncFavorite(entity, true)
            } else {
                dao.deleteFavorite(entity)
                syncHelper.syncFavorite(entity, false)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val favorites: StateFlow<List<MovieEntity>> = flowOf(getCurrentUserId())
        .flatMapLatest { userId ->
            if (userId != null) dao.getAllFavorites(userId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun fetchFavoritesFromSupabase() {
        val userId = getCurrentUserId() ?: return
        viewModelScope.launch {
            try {
                val results = supabase.postgrest["favorites"]
                    .select {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<FavoriteMovieSupabase>()

                results.forEach { fav ->
                    dao.insertFavorite(
                        MovieEntity(
                            id = fav.movie_id,
                            userId = userId,
                            title = fav.title,
                            posterPath = fav.poster_path,
                            overview = fav.overview, // Pobieramy opis z Supabase
                            voteAverage = 0.0,
                            releaseDate = "",
                            userRating = fav.rating
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val repository = MovieRepository()

    private val _searchUiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchUiState: StateFlow<SearchUiState> = _searchUiState

    fun updateRating(movieId: Int, rating: Int) {
        val userId = getCurrentUserId() ?: return
        viewModelScope.launch {
            dao.updateRating(movieId, userId, rating)
            syncHelper.updateRating(movieId, rating) // Synchronizacja z Supabase
        }
    }

    private val _castState = MutableStateFlow<List<CastMember>>(emptyList())
    val castState: StateFlow<List<CastMember>> = _castState

    private val _providersState = MutableStateFlow<List<WatchProvider>>(emptyList())
    val providersState: StateFlow<List<WatchProvider>> = _providersState

    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            repository.getMovieCredits(movieId).onSuccess { _castState.value = it }
            repository.getWatchProviders(movieId).onSuccess { _providersState.value = it }
        }
    }

    fun searchMovies(query: String) {
        if (query.isBlank()) {
            _searchUiState.value = SearchUiState.Idle
            return
        }

        _searchUiState.value = SearchUiState.Loading
        viewModelScope.launch {
            val result = repository.searchMovies(query)
            result.onSuccess { movies ->
                _searchUiState.value = SearchUiState.Success(movies)
            }.onFailure { error ->
                _searchUiState.value = SearchUiState.Error(error.localizedMessage ?: "Nie udało się pobrać filmów")
            }
        }
    }
}

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val movies: List<TmdbMovie>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}