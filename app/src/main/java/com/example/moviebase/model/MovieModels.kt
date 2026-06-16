package com.example.moviebase.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbResponse(
    val results: List<TmdbMovie>
)

@Serializable
data class TmdbMovie(
    val id: Int,
    val title: String,
    val overview: String,
    @SerialName("poster_path") val posterPath: String?,
    @SerialName("vote_average") val voteAverage: Double,
    @SerialName("release_date") val releaseDate: String? = ""
)

@Serializable
data class CastMember(
    val name: String,
    val character: String,
    @SerialName("profile_path") val profilePath: String?
)

@Serializable
data class CreditsResponse(
    val cast: List<CastMember>
)

@Serializable
data class WatchProvider(
    @SerialName("provider_name") val providerName: String,
    @SerialName("logo_path") val logoPath: String
)

@Serializable
data class WatchProvidersResponse(
    val results: Map<String, WatchProviderCountry>
)

@Serializable
data class WatchProviderCountry(
    val flatrate: List<WatchProvider>? = null
)
