package com.example.kinopoisk.data.mapper

import com.example.kinopoisk.data.dto.MovieDto
import com.example.kinopoisk.domain.model.Movie

/*
Mapper отвечает за преобразование
DTO моделей из API в модели приложения.
*/

fun MovieDto.toMovie(): Movie {

    return Movie(
        id = id ?: kinopoiskId ?:0,
        name = name,
        year = year,
        rating = rating?.kp,
        poster = poster?.toPoster(),
        description = this.description
    )
}