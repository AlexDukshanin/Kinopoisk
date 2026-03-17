package com.example.kinopoisk.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_movies")
data class MovieEntity(

    @PrimaryKey
    val id: Int?,

    val name: String?,

    val posterUrl: String?,

    val year: Int?,

    val rating: Double?
)