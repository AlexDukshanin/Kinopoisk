package com.example.kinopoisk.data.mapper

import com.example.kinopoisk.data.dto.MovieDto
import com.example.kinopoisk.data.model.Movie
import com.example.kinopoisk.data.model.Poster

/*
Mapper отвечает за преобразование
DTO моделей из API в модели приложения.
*/

fun MovieDto.toMovie(): Movie {

    return Movie(

        id = id,

        name = name,

        year = year,

        poster = Poster(
            url = poster?.url
        )
    )
}