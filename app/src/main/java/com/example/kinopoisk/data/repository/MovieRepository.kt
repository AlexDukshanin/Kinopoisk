package com.example.kinopoisk.data.repository

import com.example.kinopoisk.data.api.MovieApiService
import com.example.kinopoisk.data.db.CollectionDao
import com.example.kinopoisk.data.db.CollectionEntity
import com.example.kinopoisk.data.db.CollectionMovieCrossRef
import com.example.kinopoisk.data.db.FavoriteMovieEntity
import com.example.kinopoisk.data.db.MovieDao
import com.example.kinopoisk.data.db.MovieEntity
import com.example.kinopoisk.data.mapper.toMovie
import com.example.kinopoisk.data.mapper.toPoster
import com.example.kinopoisk.data.model.Poster
import com.example.kinopoisk.domain.model.Movie
import com.example.kinopoisk.domain.model.MovieCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovieRepository @Inject constructor(
    private val api: MovieApiService,
    private val movieDao: MovieDao,
    private val collectionDao: CollectionDao


) {


    suspend fun getMovies(category: MovieCategory, page: Int): List<Movie> {

        val (sortField, sortType) = when (category) {
            MovieCategory.TOP -> "rating.kp" to "-1"
            MovieCategory.POPULAR -> "votes.kp" to "-1"
            MovieCategory.NEW -> "year" to "-1"
        }

        val response = api.getMovies(
            page = page,
            limit = 20,
            sortField = sortField,
            sortType = sortType
        )

        return response.docs.map { movieDto ->
            Movie(
                id = movieDto.id,
                name = movieDto.name,
                year = movieDto.year,
                description = movieDto.description,
                rating = movieDto.rating?.kp,
                poster = movieDto.poster?.toPoster()
            )
        }
    }

    suspend fun searchMovies(query: String): List<Movie> {

        val response = api.searchMovies(query)

        return response.docs.map { movieDto ->
            Movie(
                id = movieDto.id,
                name = movieDto.name,
                year = movieDto.year,
                description = movieDto.description,
                rating = movieDto.rating?.kp,
                poster = movieDto.poster?.toPoster()
            )
        }
    }

    suspend fun getMovieById(id: Int): Movie {
        val movieDto = api.getMovieById(id)
        return movieDto.toMovie()
    }

    suspend fun addToFavorites(movie: Movie) {

        // сохраняем фильм в кэш
        movieDao.insert(
            MovieEntity(
                id = movie.id,
                name = movie.name,
                posterUrl = movie.poster?.url,
                year = movie.year,
                rating = movie.rating
            )
        )

        // добавляем в избранное
        movieDao.addToFavorites(
            FavoriteMovieEntity(movieId = movie.id)
        )
    }

    suspend fun removeFromFavorites(movieId: Int) {
        movieDao.removeFromFavorites(movieId)
    }

    suspend fun isFavorite(movieId: Int): Boolean {
        return movieDao.isFavorite(movieId)
    }

    suspend fun createCollection(name: String): Int {

        val collections = collectionDao.getCollections().first()

        val existing =
            collections.find { it.collection.name.trim().equals(name.trim(), ignoreCase = true) }

        return if (existing != null) {
            existing.collection.id
        } else {
            val newCollection = CollectionEntity(name = name)
            collectionDao.insertCollection(newCollection).toInt()
        }
    }

    suspend fun addMovieToCollection(collectionId: Int, movie: Movie) {

        // сохраняем фильм
        movieDao.insert(
            MovieEntity(
                id = movie.id,
                name = movie.name,
                posterUrl = movie.poster?.url,
                year = movie.year,
                rating = movie.rating
            )
        )

        // создаем связь
        collectionDao.insertCrossRef(
            CollectionMovieCrossRef(
                collectionId = collectionId,
                movieId = movie.id
            )
        )
    }

    fun getFavoriteMovies(): Flow<List<Movie>> {
        return movieDao.getFavoriteMovies().map { list ->
            list.map { entity ->
                Movie(
                    id = entity.id,
                    name = entity.name,
                    year = entity.year,
                    description = null,
                    rating = entity.rating,
                    poster = entity.posterUrl?.let { Poster(it) }
                )
            }
        }
    }


    fun getCollections() = collectionDao.getCollections()

    suspend fun getCollectionById(id: Int) =
        collectionDao
            .getCollectionById(id)


    suspend fun isMovieInCollection(collectionId: Int, movieId: Int): Boolean {
        return collectionDao.isMovieInCollection(collectionId, movieId)
    }

    suspend fun removeMovieFromCollection(collectionId: Int, movieId: Int) {
        collectionDao.deleteCrossRef(collectionId, movieId)
    }

    suspend fun renameCollection(id: Int, newName: String) {
        collectionDao.renameCollection(id, newName)
    }

    suspend fun deleteCollection(id: Int) {
        collectionDao.deleteCollection(id)
    }


}