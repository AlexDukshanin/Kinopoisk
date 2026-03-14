package com.example.kinopoisk.data.repository

import com.example.kinopoisk.data.db.FavoriteMovieDao
import com.example.kinopoisk.data.db.MovieEntity
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(private val dao: FavoriteMovieDao) {

    fun getFavorites(): Flow<List<MovieEntity>> {
        return dao.getAll()
    }

    suspend fun add(movie: MovieEntity) {
        dao.insert(movie)
    }

    suspend fun remove(movie: MovieEntity) {
        dao.delete(movie)
    }
}