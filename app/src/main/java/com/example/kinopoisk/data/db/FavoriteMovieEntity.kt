package com.example.kinopoisk.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_movies")
data class FavoriteMovieEntity(

    @PrimaryKey
    val movieId: Int
)