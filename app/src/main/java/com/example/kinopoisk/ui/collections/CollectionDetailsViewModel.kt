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

    fun loadCollection(id: Int) {
        viewModelScope.launch {
            _collection.value = repository.getCollectionById(id)
        }
    }

    fun load(collectionId: Int) {
        loadCollection(collectionId)
    }

    fun removeMovie(collectionId: Int, movieId: Int) {
        viewModelScope.launch {
            repository.removeMovieFromCollection(collectionId, movieId)
            load(collectionId)
        }
    }
}