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

    // Список подборок читается из локальной базы данных.
    val collections = repository.getCollections().asLiveData()

    // Переименовывает выбранную подборку.
    fun renameCollection(id: Int, newName: String) {
        val normalizedName = newName.trim()
        if (normalizedName.isBlank()) return

        viewModelScope.launch {
            repository.renameCollection(id, normalizedName)
        }
    }

    // Удаляет подборку из базы данных.
    fun deleteCollection(id: Int) {
        viewModelScope.launch {
            repository.deleteCollection(id)
        }
    }
}
