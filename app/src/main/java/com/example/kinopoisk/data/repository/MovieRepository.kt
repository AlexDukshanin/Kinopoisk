package com.example.kinopoisk.data.repository

import com.example.kinopoisk.data.db.MovieEntity
import com.example.kinopoisk.data.api.MovieApiService
import com.example.kinopoisk.data.db.MovieDao
import com.example.kinopoisk.data.mapper.toMovie
import com.example.kinopoisk.data.mapper.toPoster
import com.example.kinopoisk.domain.model.Movie
import javax.inject.Inject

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

        val response = api.getMovies(
            page = page,
            limit = 20,
            sortField = "rating.kp",
            sortType = "-1"
        )

        android.util.Log.d("REPO_DEBUG", "API movies = ${response.docs.size}")

        return response.docs.map { movieDto ->
            Movie(
                id = movieDto.id,
                name = movieDto.name,
                year = movieDto.year,
                description = movieDto.description,
                rating = movieDto.rating?.kp,
                poster = movieDto.poster?.toPoster()
            )
        }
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
}