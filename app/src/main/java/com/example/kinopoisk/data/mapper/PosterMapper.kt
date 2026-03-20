package com.example.kinopoisk.data.mapper

import com.example.kinopoisk.data.dto.PosterDto
import com.example.kinopoisk.data.model.Poster
// Функция расширения для преобразования PosterDto в Poster
fun PosterDto.toPoster(): Poster {
    return Poster(
        url = url
    )
}