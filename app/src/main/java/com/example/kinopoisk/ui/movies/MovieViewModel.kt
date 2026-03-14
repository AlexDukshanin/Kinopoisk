package com.example.kinopoisk.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.domain.model.Movie
import com.example.kinopoisk.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class MovieViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private var currentPage = 1
    private var isLoading = false

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies

    init {
        loadMovies()
    }

    fun loadMovies() {

        if (isLoading) return

        viewModelScope.launch {

            try {

                isLoading = true

                val movies = repository.getMovies(currentPage)

                android.util.Log.d("MOVIES_DEBUG", "Loaded movies = ${movies.size}")

                _movies.value = _movies.value + movies

                currentPage++

                isLoading = false

            } catch (e: Exception) {

                e.printStackTrace()
                isLoading = false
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



}