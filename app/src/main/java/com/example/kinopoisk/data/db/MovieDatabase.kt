package com.example.kinopoisk.data.db

import androidx.room.Database
import androidx.room.RoomDatabase


// Данные для избранных фильмов
@Database(
    entities = [MovieEntity::class],
    version = 1
)
abstract class MovieDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
}