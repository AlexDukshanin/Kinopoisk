package com.example.kinopoisk.data.model

import com.example.kinopoisk.domain.model.Movie

data class MovieResponse(
    val docs: List<Movie>
)