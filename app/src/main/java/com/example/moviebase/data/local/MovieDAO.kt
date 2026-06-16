package com.example.moviebase.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM favorite_movies WHERE userId = :userId")
    fun getAllFavorites(userId: String): Flow<List<MovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(movie: MovieEntity)

    @Delete
    suspend fun deleteFavorite(movie: MovieEntity)

    @Query("SELECT * FROM favorite_movies WHERE id = :movieId AND userId = :userId")
    fun getFavoriteMovie(movieId: Int, userId: String): Flow<MovieEntity?>

    @Query("UPDATE favorite_movies SET userRating = :rating WHERE id = :movieId AND userId = :userId")
    suspend fun updateRating(movieId: Int, userId: String, rating: Int)
}