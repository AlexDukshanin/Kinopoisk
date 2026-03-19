package com.example.kinopoisk.ui.details

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.R
import com.example.kinopoisk.data.repository.MovieRepository
import com.example.kinopoisk.domain.model.Movie
import dagger.hilt.android.lifecycle.HiltViewModel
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

    private val _errorMessageRes = MutableLiveData<Int>()
    val errorMessageRes: LiveData<Int> = _errorMessageRes

    // Загружает данные фильма и сразу проверяет, находится ли он в избранном.
    fun loadMovie(id: Int) {
        viewModelScope.launch {
            try {
                val movie = repository.getMovieById(id)
                _movie.value = movie
                _isFavorite.value = repository.isFavorite(id)
            } catch (e: Exception) {
                _errorMessageRes.value = R.string.movie_load_error
            }
        }
    }

    // Переключает состояние фильма в избранном.
    // Если фильм уже сохранён, он удаляется, иначе добавляется.
    fun toggleFavorite() {
        val movie = _movie.value ?: return

        viewModelScope.launch {
            try {
                val isFav = repository.isFavorite(movie.id)

                if (isFav) {
                    repository.removeFromFavorites(movie.id)
                } else {
                    repository.addToFavorites(movie)
                }

                _isFavorite.value = !isFav
            } catch (e: Exception) {
                _errorMessageRes.value = R.string.favorite_update_error
            }
        }
    }
}
