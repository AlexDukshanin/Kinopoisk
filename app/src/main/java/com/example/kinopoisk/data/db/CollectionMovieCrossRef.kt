package com.example.kinopoisk.data.db

import androidx.room.Entity
import androidx.room.Index

@Entity(
    primaryKeys = ["collectionId", "movieId"],
    indices = [
        Index("movieId"),
        Index("collectionId")
    ]
)
data class CollectionMovieCrossRef(
    val collectionId: Int,
    val movieId: Int
)