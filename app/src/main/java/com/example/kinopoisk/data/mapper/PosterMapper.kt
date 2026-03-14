package com.example.kinopoisk.data.mapper

import com.example.kinopoisk.data.dto.PosterDto
import com.example.kinopoisk.data.model.Poster

/*
Mapper преобразует PosterDto → Poster
*/

fun PosterDto.toPoster(): Poster {

    return Poster(
        url = url
    )
}