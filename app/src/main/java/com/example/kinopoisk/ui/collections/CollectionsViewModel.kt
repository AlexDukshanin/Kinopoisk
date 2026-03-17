package com.example.kinopoisk.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.kinopoisk.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    repository: MovieRepository
) : ViewModel() {

    val collections = repository.getCollections().asLiveData()
}