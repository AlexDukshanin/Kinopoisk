package com.example.kinopoisk.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.data.model.Movie
import com.example.kinopoisk.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log

@HiltViewModel
class MovieViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies

    init {
        loadMovies()
    }

    private fun loadMovies() {

        viewModelScope.launch {

            try {

                val movies = repository.getMovies()

                Log.d("API_TEST", "movies size = ${movies.size}")

                _movies.value = movies

            } catch (e: Exception) {

                Log.e("API_TEST", "error = ${e.message}")

                e.printStackTrace()
            }
        }
    }


    //Функция поиска фильмов
    fun searchMovies(query: String) {

        viewModelScope.launch {

            try {

                val movies = repository.searchMovies(query)

                _movies.value = movies

            } catch (e: Exception) {

                e.printStackTrace()

            }
        }
    }

    fun loadMovie(movieId: Int) {

        viewModelScope.launch {

            try {

                val movie = repository.getMovieById(movieId)

                println("MOVIE LOADED: $movie")

                _movies.value = listOf(movie)

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
}