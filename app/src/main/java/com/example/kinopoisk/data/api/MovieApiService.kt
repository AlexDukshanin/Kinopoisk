package com.example.kinopoisk.data.api

import com.example.kinopoisk.data.dto.MoviesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query
import com.example.kinopoisk.data.dto.MovieDto
import retrofit2.http.Path


// Интерфейс описывает HTTP запросы к Kinopoisk API.
// Retrofit автоматически создаёт реализацию.

interface MovieApiService {

    // Получить список фильмов
    // https://api.kinopoisk.dev/v1.4/movie

    @GET("v1.4/movie")
    suspend fun getMovies(

        // номер страницы
        @Query("page") page: Int = 1,

        // количество фильмов
        @Query("limit") limit: Int = 20,

        // поле сортировки
        @Query("sortField") sortField: String = "rating.kp",

        // тип сортировки (-1 = DESC)
        @Query("sortType") sortType: String = "-1"

    ): MoviesResponseDto


//Поиск фильмов по названию
// поиск фильмов
@GET("v1.4/movie/search")
    suspend fun searchMovies(


        @Query("query") query: String,

        @Query("limit") limit: Int = 20,

        @Query("page") page: Int = 1

    ): MoviesResponseDto


    //Новый метод
    @GET("v1.4/movie/{id}")
    suspend fun getMovieById(
        @Path("id") id: Int
    ): MovieDto//
}