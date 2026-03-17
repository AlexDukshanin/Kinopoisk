package com.example.kinopoisk.data.dto

// DTO модель фильма.
// Поля соответствуют JSON который возвращает Kinopoisk API.

data class MovieDto(
    val id: Int,
    val kinopoiskId: Int?,
    val name: String?,
    val year: Int?,
    val description: String?,
    val rating: RatingDto?,
    val poster: PosterDto?
)

data class RatingDto(
    val kp: Double?
)