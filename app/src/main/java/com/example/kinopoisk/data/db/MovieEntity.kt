package com.example.kinopoisk.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(

    @PrimaryKey
    val id: Int,

    val name: String?,

    val posterUrl: String?,

    val year: Int?,

    val rating: Double?
)

@ColumnInfo(name = "isFavorite")
val isFavorite: Boolean = false