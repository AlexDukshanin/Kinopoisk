package com.example.kinopoisk.data.repository

import com.example.kinopoisk.data.api.MovieApiService
import javax.inject.Inject

class MovieRepository @Inject constructor(
    private val api: MovieApiService
) {

    suspend fun getMovies() = api.getMovies()
}