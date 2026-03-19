package com.example.kinopoisk.ui.collections

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.data.repository.MovieRepository
import com.example.kinopoisk.domain.model.Movie
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddToCollectionViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _collections = MutableLiveData<List<CollectionUi>>()
    val collections: LiveData<List<CollectionUi>> = _collections

    private var currentMovie: Movie? = null

    // Загружает все подборки и отмечает, в какие из них уже добавлен текущий фильм.
    fun load(movie: Movie) {
        currentMovie = movie

        viewModelScope.launch {
            val collections = repository.getCollections().first()

            val result = collections.map { col ->
                val isSelected = repository
                    .isMovieInCollection(col.collection.id, movie.id)

                CollectionUi(
                    id = col.collection.id,
                    name = col.collection.name,
                    isSelected = isSelected
                )
            }

            _collections.value = result
        }
    }

    // Добавляет фильм в подборку или удаляет из неё, если он уже там находится.
    fun toggle(collection: CollectionUi) {
        val movie = currentMovie ?: return

        viewModelScope.launch {
            if (collection.isSelected) {
                repository.removeMovieFromCollection(collection.id, movie.id)
            } else {
                repository.addMovieToCollection(collection.id, movie)
            }

            load(movie)
        }
    }

    // Создаёт новую подборку и сразу добавляет в неё текущий фильм.
    fun createCollection(name: String) {
        val movie = currentMovie ?: return

        viewModelScope.launch {
            val id = repository.createCollection(name)
            repository.addMovieToCollection(id, movie)
            load(movie)
        }
    }
}
