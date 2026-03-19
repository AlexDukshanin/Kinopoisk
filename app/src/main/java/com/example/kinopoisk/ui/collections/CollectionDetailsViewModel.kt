package com.example.kinopoisk.ui.collections

import androidx.lifecycle.*
import com.example.kinopoisk.data.db.CollectionWithMovies
import com.example.kinopoisk.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionDetailsViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _collection = MutableLiveData<CollectionWithMovies>()
    val collection: LiveData<CollectionWithMovies> = _collection

    // Загружает подборку вместе со всеми фильмами, которые в неё входят.
    fun loadCollection(id: Int) {
        viewModelScope.launch {
            _collection.value = repository.getCollectionById(id)
        }
    }

    // Вспомогательный метод для повторной загрузки подборки после изменений.
    fun load(collectionId: Int) {
        loadCollection(collectionId)
    }

    // Удаляет фильм из подборки и обновляет экран.
    fun removeMovie(collectionId: Int, movieId: Int) {
        viewModelScope.launch {
            repository.removeMovieFromCollection(collectionId, movieId)
            load(collectionId)
        }
    }
}
