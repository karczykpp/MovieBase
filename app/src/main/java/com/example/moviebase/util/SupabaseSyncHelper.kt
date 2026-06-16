package com.example.moviebase.util

import com.example.moviebase.data.local.MovieEntity
import com.example.moviebase.data.supabase
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class FavoriteMovieSupabase(
    val user_id: String,
    val movie_id: Int,
    val title: String,
    val poster_path: String?,
    val overview: String = "", // Dodajemy pole overview
    val rating: Int = 0
)

class SupabaseSyncHelper {
    suspend fun syncFavorite(movie: MovieEntity, isAdded: Boolean) {
        val user = supabase.auth.currentUserOrNull() ?: return
        val userId = user.id

        withContext(Dispatchers.IO) {
            try {
                if (isAdded) {
                    val favorite = FavoriteMovieSupabase(
                        user_id = userId,
                        movie_id = movie.id,
                        title = movie.title,
                        poster_path = movie.posterPath,
                        overview = movie.overview, // Synchronizujemy opis
                        rating = movie.userRating
                    )
                    supabase.postgrest["favorites"].upsert(favorite)
                } else {
                    supabase.postgrest["favorites"].delete {
                        filter {
                            eq("user_id", userId)
                            eq("movie_id", movie.id)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateRating(movieId: Int, rating: Int) {
        val user = supabase.auth.currentUserOrNull() ?: return
        val userId = user.id

        withContext(Dispatchers.IO) {
            try {
                // Aktualizujemy tylko kolumnę rating dla danego filmu i użytkownika
                supabase.postgrest["favorites"].update(
                    mapOf("rating" to rating)
                ) {
                    filter {
                        eq("user_id", userId)
                        eq("movie_id", movieId)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
