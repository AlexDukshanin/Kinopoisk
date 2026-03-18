package com.example.kinopoisk.ui.collections

import androidx.lifecycle.*
import com.example.kinopoisk.data.repository.MovieRepository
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

    fun load(movieId: Int) {
        viewModelScope.launch {

            val collections = repository.getCollections().first()

            val result = collections.map { col ->

                val isSelected = repository
                    .isMovieInCollection(col.collection.id, movieId)

                CollectionUi(
                    id = col.collection.id,
                    name = col.collection.name,
                    isSelected = isSelected
                )
            }

            _collections.value = result
        }
    }

    fun toggle(movieId: Int, collection: CollectionUi) {
        viewModelScope.launch {

            if (collection.isSelected) {
                repository.removeMovieFromCollection(collection.id, movieId)
            } else {
                repository.addMovieToCollection(collection.id, movieId)
            }

            load(movieId)
        }
    }

    fun createCollection(name: String, movieId: Int) {
        viewModelScope.launch {

            val id = repository.createCollection(name)
            repository.addMovieToCollection(id, movieId)

            load(movieId)
        }
    }
}