package com.example.moviebase.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_movies", primaryKeys = ["id", "userId"])
data class MovieEntity(
    val id: Int,
    val userId: String,
    val title: String,
    val posterPath: String?,
    val overview: String,
    val voteAverage: Double,
    val releaseDate: String?,
    val userRating: Int = 0 // Nowa kolumna dla oceny użytkownika
)