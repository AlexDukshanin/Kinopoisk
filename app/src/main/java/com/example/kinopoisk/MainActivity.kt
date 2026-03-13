package com.example.kinopoisk

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kinopoisk.databinding.ActivityMainBinding
import com.example.kinopoisk.ui.movies.MovieAdapter
import com.example.kinopoisk.ui.movies.MovieViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import kotlinx.coroutines.launch

/*
Главная Activity приложения.
Она отвечает за отображение списка фильмов.
*/

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ViewModel получаем через Hilt
    private val viewModel: MovieViewModel by viewModels()

    private val adapter = MovieAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupRecyclerView()

        observeMovies()
    }

    /*
    Настройка RecyclerView
     */
    private fun setupRecyclerView() {

        binding.moviesRecyclerView.layoutManager =
            GridLayoutManager(this, 2)

        binding.moviesRecyclerView.adapter = adapter
    }

    /*
    Подписка на данные из ViewModel
     */
    private fun observeMovies() {

        lifecycleScope.launch {

            viewModel.movies.collect { movies ->

                adapter.submitList(movies)

            }
        }
    }
}