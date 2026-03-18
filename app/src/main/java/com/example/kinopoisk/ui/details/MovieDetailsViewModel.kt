package com.example.kinopoisk.ui.details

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
class MovieDetailsViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _movie = MutableLiveData<Movie>()
    val movie: LiveData<Movie> = _movie

    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> = _isFavorite

    fun loadMovie(id: Int) {
        viewModelScope.launch {

            val movie = repository.getMovieById(id)
            _movie.value = movie

            // сразу проверяем избранное
            _isFavorite.value = repository.isFavorite(id)
        }
    }

    fun toggleFavorite() {
        val movie = _movie.value ?: return

        viewModelScope.launch {

            val isFav = repository.isFavorite(movie.id)

            if (isFav) {
                repository.removeFromFavorites(movie.id)
            } else {
                repository.addToFavorites(movie)
            }

            _isFavorite.value = !isFav
        }
    }



    fun addToCollection(movie: Movie) {
        viewModelScope.launch {

            val collectionId = repository.createCollection("Моя подборка")

            repository.addMovieToCollection(collectionId, movie)
        }
    }
}