package com.example.kinopoisk.ui.movies

import androidx.lifecycle.LiveData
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

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init {
        loadMovies()
    }

    fun loadMovies() {

        if (isLoading) return

        viewModelScope.launch {

            try {

                isLoading = true

                val movies = repository.getMovies(
                    _category.value ?: MovieCategory.TOP,
                    currentPage
                )

                _movies.value = _movies.value + movies

                currentPage++

                isLoading = false

            } catch (e: Exception) {
                e.printStackTrace()
                isLoading = false
            }
        }
    }

    fun setCategory(category: MovieCategory) {

        _category.value = category

        currentPage = 1
        _movies.value = emptyList()

        loadMovies()
    }


    //Функция поиска фильмов
    fun searchMovies(query: String) {

        viewModelScope.launch {

            try {

                isLoading = true

                val movies = repository.searchMovies(query)

                currentPage = 1

                _movies.value = movies

                isLoading = false

            } catch (e: Exception) {

                _error.value = "Ошибка поиска"
                isLoading = false
            }
        }
    }



}