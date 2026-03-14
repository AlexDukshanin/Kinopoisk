package com.example.kinopoisk.data.model

data class Movie(
    val id: Int,
    val name: String?,
    val year: Int?,
    val rating: Double?,
    val description: String?,
    val poster: Poster?,

)

