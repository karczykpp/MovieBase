package com.example.moviebase.data

import com.example.moviebase.data.model.TmdbMovie
import com.example.moviebase.data.model.TmdbResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

import com.example.moviebase.data.model.CastMember
import com.example.moviebase.data.model.CreditsResponse
import com.example.moviebase.data.model.WatchProvider
import com.example.moviebase.data.model.WatchProvidersResponse

class MovieRepository {
    // ... client i token ...

    suspend fun getMovieCredits(movieId: Int): Result<List<CastMember>> {
        return try {
            val response: CreditsResponse = client.get("https://api.themoviedb.org/3/movie/$movieId/credits") {
                header(HttpHeaders.Authorization, "Bearer $tmdbToken")
                parameter("language", "pl-PL")
            }.body()
            Result.success(response.cast.take(10))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWatchProviders(movieId: Int): Result<List<WatchProvider>> {
        return try {
            val response: WatchProvidersResponse = client.get("https://api.themoviedb.org/3/movie/$movieId/watch/providers") {
                header(HttpHeaders.Authorization, "Bearer $tmdbToken")
            }.body()
            val providers = response.results["PL"]?.flatrate ?: emptyList()
            Result.success(providers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private val client = HttpClient(Android) {
// ... reszta klasy
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true // Ignorujemy pola z API, których nie potrzebujemy
                coerceInputValues = true
            })
        }
    }

    private val tmdbToken = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI2YWEyYzRmOTNiNWI5NTBmM2QwZjdlYTMyZTE0YzQ0ZSIsIm5iZiI6MTc4MTYyNDMyNy4zMzUsInN1YiI6IjZhMzE2ZTA3YTljNDVmNDFhNjBiNWJlMiIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.0Gdds0yFlybfBtZDg3K__ld-g96NunINgaNBKEjo6Fs"

    suspend fun searchMovies(query: String): Result<List<TmdbMovie>> {
        return try {
            val response: TmdbResponse = client.get("https://api.themoviedb.org/3/search/movie") {
                header(HttpHeaders.Authorization, "Bearer $tmdbToken")
                parameter("query", query)
                parameter("language", "pl-PL")
                parameter("include_adult", "false")
            }.body()

            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}