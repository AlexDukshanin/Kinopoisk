package com.example.kinopoisk.data.repository

import com.example.kinopoisk.data.api.MovieApiService
import com.example.kinopoisk.data.mapper.toMovie
import com.example.kinopoisk.data.model.Movie
import javax.inject.Inject

/*
Repository — слой между API и ViewModel.
Здесь происходит преобразование DTO → Domain model.
*/

class MovieRepository @Inject constructor(
    private val api: MovieApiService
) {
//Получить список фильмов
    suspend fun getMovies(): List<Movie> {

        val response = api.getMovies()

        // преобразуем DTO в модели приложения
        return response.docs.map { it.toMovie() }
    }


//Поиск фильмов по названию
    suspend fun searchMovies(query: String): List<Movie> {

        val response = api.searchMovies(query)

        return response.docs.map { it.toMovie() }
    }
//Получить фильм по ID
    suspend fun getMovieById(id: Int): Movie {

        val movieDto = api.getMovieById(id)

        return MovieMapper.map(movieDto)
    }
}