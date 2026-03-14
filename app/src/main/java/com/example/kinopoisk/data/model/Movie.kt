package com.example.kinopoisk.data.model

data class Movie(
    val id: Int,
    val name: String?,
    val year: Int?,
    val description: String?,
    val poster: Poster?
)

