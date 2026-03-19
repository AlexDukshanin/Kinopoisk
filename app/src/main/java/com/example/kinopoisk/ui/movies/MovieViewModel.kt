package com.example.kinopoisk.ui.movies

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.R
import com.example.kinopoisk.data.repository.MovieRepository
import com.example.kinopoisk.domain.model.Movie
import com.example.kinopoisk.domain.model.MovieCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    companion object {
        private const val PAGE_SIZE = 20
    }

    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false
    private var currentQuery = ""
    private var searchJob: Job? = null

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies

    private val _category = MutableLiveData(MovieCategory.TOP)
    val category: LiveData<MovieCategory> = _category

    private val _errorMessageRes = MutableLiveData<Int>()
    val errorMessageRes: LiveData<Int> = _errorMessageRes

    private var cachedMovies: List<Movie> = emptyList()

    init {
        loadMovies()
    }

    // Загружает очередную страницу фильмов для текущей категории.
    // Во время поиска эта функция не выполняется, чтобы не смешивать режимы списка и поиска.
    fun loadMovies() {
        if (currentQuery.isNotBlank() || isLoading || isLastPage) return
        if (_movies.value.isNotEmpty() && currentPage == 1) return

        val requestedCategory = _category.value ?: MovieCategory.TOP
        val pageToLoad = currentPage
        isLoading = true

        viewModelScope.launch {
            try {
                val movies = repository.getMovies(requestedCategory, pageToLoad)

                if (_category.value != requestedCategory) return@launch

                if (movies.size < PAGE_SIZE) {
                    isLastPage = true
                }

                val updatedList = if (pageToLoad == 1) {
                    movies
                } else {
                    cachedMovies + movies
                }

                cachedMovies = updatedList

                if (currentQuery.isBlank()) {
                    _movies.value = updatedList
                }

                currentPage = pageToLoad + 1
            } catch (e: Exception) {
                if (currentQuery.isBlank()) {
                    _errorMessageRes.value = R.string.movies_load_error
                }
            } finally {
                isLoading = false
            }
        }
    }

    // Переключает категорию фильмов и полностью перезагружает список.
    fun setCategory(category: MovieCategory) {
        if (_category.value == category && cachedMovies.isNotEmpty() && currentQuery.isBlank()) {
            return
        }

        searchJob?.cancel()
        currentQuery = ""
        _category.value = category
        currentPage = 1
        isLastPage = false
        cachedMovies = emptyList()
        _movies.value = emptyList()

        loadMovies()
    }

    // Запускает поиск фильмов по строке пользователя.
    // Результат поиска показывает отдельный набор данных, не затрагивая локальный кэш категорий.
    fun searchMovies(query: String) {
        val normalizedQuery = query.trim()

        if (normalizedQuery.isBlank()) {
            restoreMovies()
            return
        }

        currentQuery = normalizedQuery
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            try {
                val movies = repository.searchMovies(normalizedQuery)

                if (currentQuery == normalizedQuery) {
                    _movies.value = movies
                }
            } catch (e: Exception) {
                if (currentQuery == normalizedQuery) {
                    _errorMessageRes.value = R.string.search_error
                }
            }
        }
    }

    // Возвращает на экран исходный список фильмов после очистки строки поиска.
    fun restoreMovies() {
        currentQuery = ""
        searchJob?.cancel()
        _movies.value = cachedMovies
    }
}
