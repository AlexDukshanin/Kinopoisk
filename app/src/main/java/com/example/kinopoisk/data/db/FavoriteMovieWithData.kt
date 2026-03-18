package com.example.kinopoisk.data.db

import androidx.room.Embedded

data class FavoriteMovieWithData(
    @Embedded val movie: MovieEntity
)