package com.example.kinopoisk.ui.movies

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.domain.model.Movie
import com.example.kinopoisk.data.repository.MovieRepository
import com.example.kinopoisk.domain.model.MovieCategory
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

    private val _category = MutableLiveData(MovieCategory.TOP)

    init {
        loadMovies()
    }

    fun loadMovies(page: Int = 1) {

        viewModelScope.launch {

            val movies = repository.getMovies(_category.value!!, page)

            _movies.value = movies
        }
    }

    fun setCategory(category: MovieCategory) {
        _category.value = category
        loadMovies()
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