package com.example.kinopoisk.data.mapper

import com.example.kinopoisk.data.dto.MovieDto
import com.example.kinopoisk.domain.model.Movie

fun MovieDto.toMovie(): Movie {
    return Movie(
        id = kinopoiskId ?: id,
        name = name,
        year = year,
        rating = rating?.kp,
        poster = poster?.toPoster(),
        description = description
    )
}
