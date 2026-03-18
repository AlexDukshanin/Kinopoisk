package com.example.kinopoisk.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.kinopoisk.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    val favoriteMovies = repository
        .getFavoriteMovies()
        .asLiveData()
}