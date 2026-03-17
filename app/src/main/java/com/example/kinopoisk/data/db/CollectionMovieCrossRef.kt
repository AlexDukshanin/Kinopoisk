package com.example.kinopoisk.data.db

import androidx.room.Entity

@Entity(primaryKeys = ["collectionId", "movieId"])
data class CollectionMovieCrossRef(

    val collectionId: Int,
    val movieId: Int
)