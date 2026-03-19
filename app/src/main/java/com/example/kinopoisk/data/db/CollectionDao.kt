package com.example.kinopoisk.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {

    @Insert
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRef(crossRef: CollectionMovieCrossRef)

    @Transaction
    @Query("SELECT * FROM collections")
    fun getCollections(): Flow<List<CollectionWithMovies>>

    @Transaction
    @Query("SELECT * FROM collections WHERE id = :id")
    suspend fun getCollectionById(id: Int): CollectionWithMovies

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM CollectionMovieCrossRef
            WHERE collectionId = :collectionId AND movieId = :movieId
        )
        """
    )
    suspend fun isMovieInCollection(collectionId: Int, movieId: Int): Boolean

    @Query(
        """
        DELETE FROM CollectionMovieCrossRef
        WHERE collectionId = :collectionId AND movieId = :movieId
        """
    )
    suspend fun deleteCrossRef(collectionId: Int, movieId: Int)

    @Query("DELETE FROM CollectionMovieCrossRef WHERE collectionId = :collectionId")
    suspend fun deleteCrossRefsByCollectionId(collectionId: Int)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteCollection(id: Int)

    @Query("UPDATE collections SET name = :name WHERE id = :id")
    suspend fun renameCollection(id: Int, name: String)
}
