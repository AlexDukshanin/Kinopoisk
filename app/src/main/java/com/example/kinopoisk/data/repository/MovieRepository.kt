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

    // Загружает список фильмов по выбранной категории и странице.
    // Здесь определяется логика сортировки для топа, популярных и новых фильмов.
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

    // Выполняет поиск фильмов по текстовому запросу через API.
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

    // Загружает полную информацию о фильме по его id для экрана деталей.
    suspend fun getMovieById(id: Int): Movie {
        val movieDto = api.getMovieById(id)
        return movieDto.toMovie()
    }

    // Сохраняет фильм в локальную таблицу movies и помечает его как избранный.
    suspend fun addToFavorites(movie: Movie) {
        movieDao.insert(
            MovieEntity(
                id = movie.id,
                name = movie.name,
                posterUrl = movie.poster?.url,
                year = movie.year,
                rating = movie.rating
            )
        )

        movieDao.addToFavorites(FavoriteMovieEntity(movieId = movie.id))
    }

    // Удаляет фильм из таблицы избранного.
    suspend fun removeFromFavorites(movieId: Int) {
        movieDao.removeFromFavorites(movieId)
    }

    // Проверяет, находится ли фильм в избранном.
    suspend fun isFavorite(movieId: Int): Boolean {
        return movieDao.isFavorite(movieId)
    }

    // Создаёт новую подборку, а если подборка с таким именем уже есть, возвращает её id.
    suspend fun createCollection(name: String): Int {
        val normalizedName = name.trim()
        val collections = collectionDao.getCollections().first()

        val existing = collections.find {
            it.collection.name.trim().equals(normalizedName, ignoreCase = true)
        }

        return if (existing != null) {
            existing.collection.id
        } else {
            val newCollection = CollectionEntity(name = normalizedName)
            collectionDao.insertCollection(newCollection).toInt()
        }
    }

    // Добавляет фильм в конкретную подборку и при необходимости сохраняет его локально.
    suspend fun addMovieToCollection(collectionId: Int, movie: Movie) {
        movieDao.insert(
            MovieEntity(
                id = movie.id,
                name = movie.name,
                posterUrl = movie.poster?.url,
                year = movie.year,
                rating = movie.rating
            )
        )

        collectionDao.insertCrossRef(
            CollectionMovieCrossRef(
                collectionId = collectionId,
                movieId = movie.id
            )
        )
    }

    // Возвращает поток избранных фильмов из локальной базы данных.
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

    // Возвращает все подборки вместе со списками фильмов внутри них.
    fun getCollections() = collectionDao.getCollections()

    // Загружает одну подборку по id для экрана деталей подборки.
    suspend fun getCollectionById(id: Int) = collectionDao.getCollectionById(id)

    // Проверяет, добавлен ли фильм в выбранную подборку.
    suspend fun isMovieInCollection(collectionId: Int, movieId: Int): Boolean {
        return collectionDao.isMovieInCollection(collectionId, movieId)
    }

    // Удаляет фильм из конкретной подборки.
    suspend fun removeMovieFromCollection(collectionId: Int, movieId: Int) {
        collectionDao.deleteCrossRef(collectionId, movieId)
    }

    // Переименовывает подборку.
    suspend fun renameCollection(id: Int, newName: String) {
        collectionDao.renameCollection(id, newName.trim())
    }

    // Удаляет подборку и её связи с фильмами из промежуточной таблицы.
    suspend fun deleteCollection(id: Int) {
        collectionDao.deleteCrossRefsByCollectionId(id)
        collectionDao.deleteCollection(id)
    }
}
