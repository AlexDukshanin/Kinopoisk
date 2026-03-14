package com.example.kinopoisk.data.db

import MovieEntity
import androidx.room.*
import kotlinx.coroutines.flow.Flow


// Данные для избранных фильмов
@Dao
interface MovieDao {

    // Получить список избранных фильмов

    @Query("SELECT * FROM favorite_movies")
    fun getFavoriteMovies(): Flow<List<MovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: MovieEntity)

    @Delete
    suspend fun delete(movie: MovieEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE id = :movieId)")
    fun isFavorite(movieId: Int): Flow<Boolean>
}