package com.example.kinopoisk.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.kinopoisk.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    val collections = repository.getCollections().asLiveData()

    fun renameCollection(id: Int, newName: String) {
        val normalizedName = newName.trim()
        if (normalizedName.isBlank()) return

        viewModelScope.launch {
            repository.renameCollection(id, normalizedName)
        }
    }

    fun deleteCollection(id: Int) {
        viewModelScope.launch {
            repository.deleteCollection(id)
        }
    }
}
