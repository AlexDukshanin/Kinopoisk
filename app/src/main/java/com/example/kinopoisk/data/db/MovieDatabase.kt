package com.example.kinopoisk.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        MovieEntity::class,
        FavoriteMovieEntity::class,
        CollectionEntity::class,
        CollectionMovieCrossRef::class
    ],
    version = 3,

    exportSchema = false
)

abstract class MovieDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao

    abstract fun collectionDao(): CollectionDao
}