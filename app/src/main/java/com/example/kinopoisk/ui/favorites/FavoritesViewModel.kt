package com.example.kinopoisk.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.kinopoisk.data.db.MovieDao
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val movieDao: MovieDao
) : ViewModel() {

    val favorites = movieDao.getFavoriteMovies().asLiveData()

}