package com.example.kinopoisk.data.mapper

import android.R.attr.rating
import com.example.kinopoisk.data.dto.MovieDto
import com.example.kinopoisk.domain.model.Movie

/*
Mapper отвечает за преобразование
DTO моделей из API в модели приложения.
*/

fun MovieDto.toMovie(): Movie {

    return Movie(

        id = id,

        name = name,

        year = year,

        rating = rating.toDouble(),

        description = description,

        poster = poster?.toPoster()

    )
}