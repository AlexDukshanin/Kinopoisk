package com.example.kinopoisk.data.api

import com.example.kinopoisk.data.dto.MoviesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

// Интерфейс описывает все HTTP запросы к Kinopoisk API.
// Retrofit автоматически создаёт реализацию этого интерфейса.

interface MovieApiService {

    // Получить список популярных фильмов
    // https://api.kinopoisk.dev/v1.4/movie

    @GET("v1.4/movie")
    suspend fun getPopularMovies(

        // Количество фильмов на странице
        @Query("limit") limit: Int = 20,

        // Номер страницы
        @Query("page") page: Int = 1,

        // Сортировка по рейтингу
        @Query("sortField") sortField: String = "rating.kp",

        @Query("sortType") sortType: String = "-1"

    ): MoviesResponseDto
}