package com.example.kinopoisk.data.repository

import MovieEntity
import android.content.Context
import androidx.room.Room
import com.example.kinopoisk.data.api.MovieApiService
import com.example.kinopoisk.data.db.MovieDao
import com.example.kinopoisk.data.db.MovieDatabase
import com.example.kinopoisk.data.mapper.toMovie
import com.example.kinopoisk.domain.model.Movie
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/*
Repository — слой между API и ViewModel.
Здесь происходит преобразование DTO → Domain model.
*/

class MovieRepository @Inject constructor(
    private val api: MovieApiService,
    private val movieDao: MovieDao
) {

    // Получить список фильмов
    suspend fun getMovies(page: Int): List<Movie> {

        val response = api.getMovies(page = page)

        return response.docs.map { it.toMovie() }
    }

    // Поиск фильмов по названию
    suspend fun searchMovies(query: String): List<Movie> {

        val response = api.searchMovies(query)

        return response.docs.map { it.toMovie() }
    }

    // Получить фильм по ID
    suspend fun getMovieById(id: Int): Movie {

        val movieDto = api.getMovieById(id)

        return movieDto.toMovie()
    }

    suspend fun addToFavorites(movie: Movie) {

        val entity = MovieEntity(
            id = movie.id,
            name = movie.name,
            posterUrl = movie.poster?.url,
            year = movie.year,
            rating = movie.rating
        )

        movieDao.insert(entity)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): MovieDatabase {

        return Room.databaseBuilder(
            context,
            MovieDatabase::class.java,
            "movies_db"
        ).build()
    }

    class MovieRepository @Inject constructor(
        private val api: MovieApiService,
        private val movieDao: MovieDao
    )
}