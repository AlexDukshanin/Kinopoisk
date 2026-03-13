package com.example.kinopoisk.ui.details

import android.os.Bundle
import android.view.View

import androidx.fragment.app.Fragment

import com.example.kinopoisk.R

/*
Экран деталей фильма
*/

class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        val movieId = arguments?.getInt("movieId")

        // здесь позже загрузим детали фильма
    }
}