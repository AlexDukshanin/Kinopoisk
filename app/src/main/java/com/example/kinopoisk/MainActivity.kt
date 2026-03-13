package com.example.kinopoisk

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.kinopoisk.databinding.ActivityMainBinding
import com.example.kinopoisk.ui.movies.MovieAdapter
import com.example.kinopoisk.ui.movies.MovieViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/*
Главная Activity приложения.
Отображает список фильмов через RecyclerView.
*/

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ViewModel получаем через Hilt
    private val viewModel: MovieViewModel by viewModels()

    /*
    Adapter принимает обработчик клика по фильму.
    Пока просто оставим пустой обработчик.
    */
    private val adapter = MovieAdapter { movie ->

        // позже здесь можно открыть экран деталей фильма
    }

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
            GridLayoutManager(this, 2) // Activity использует this

        binding.moviesRecyclerView.adapter = adapter

        // оптимизация производительности
        binding.moviesRecyclerView.setHasFixedSize(true)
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