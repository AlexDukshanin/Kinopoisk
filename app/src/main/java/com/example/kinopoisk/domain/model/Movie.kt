package com.example.kinopoisk.domain.model

import com.example.kinopoisk.data.model.Poster

data class Movie(
    val id: Int,
    val name: String?,
    val year: Int?,
    val rating: Double?,
    val description: String?,
    val poster: Poster?,

    )