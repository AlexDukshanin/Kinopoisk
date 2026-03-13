package com.example.kinopoisk.data.dto

// DTO (Data Transfer Object)
// используется для получения данных из API.

data class MoviesResponseDto(

    // список фильмов
    val docs: List<MovieDto>
)