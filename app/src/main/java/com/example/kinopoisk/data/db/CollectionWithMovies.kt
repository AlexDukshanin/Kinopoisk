package com.example.kinopoisk.data.db

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class CollectionWithMovies(

    @Embedded
    val collection: CollectionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = CollectionMovieCrossRef::class,
            parentColumn = "collectionId",
            entityColumn = "movieId"
        )
    )
    val movies: List<MovieEntity>
)