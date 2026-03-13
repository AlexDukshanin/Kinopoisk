package com.example.kinopoisk.data.dto

// DTO модель фильма.
// Поля соответствуют JSON который возвращает Kinopoisk API.

data class MovieDto(

    val id: Int,

    val name: String?,

    val year: Int?,

    val description: String?,

    val poster: PosterDto?
)