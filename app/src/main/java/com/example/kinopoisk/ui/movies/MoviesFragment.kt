package com.example.kinopoisk.ui.movies

import android.os.Bundle
import android.view.View

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels

import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager

import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentMoviesBinding

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController
import android.widget.SearchView

/*
Fragment отображает список фильмов
*/

@AndroidEntryPoint
class MoviesFragment : Fragment(R.layout.fragment_movies) {

    private var _binding: FragmentMoviesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieViewModel by viewModels()

    val adapter = MovieAdapter { movie ->

        val action =
            MoviesFragmentDirections
                .actionMoviesFragmentToMovieDetailsFragment(movie.id)

        findNavController().navigate(action)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMoviesBinding.bind(view)

        setupRecyclerView()

        setupSearch()

        observeMovies()


    }

    private fun setupRecyclerView() {

        binding.moviesRecyclerView.layoutManager =
            GridLayoutManager(requireContext(), 2)

        binding.moviesRecyclerView.adapter = adapter
    }

    private fun observeMovies() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel.movies.collect { movies ->

                adapter.submitList(movies)
            }
        }
    }

    /*
Функция открывает экран деталей фильма.
Navigation передает movieId во второй Fragment.
*/
    private fun openMovieDetails(movieId: Int) {

        val bundle = Bundle().apply {

            putInt("movieId", movieId)

        }

        findNavController().navigate(
            R.id.action_moviesFragment_to_movieDetailsFragment,
            bundle
        )
    }


//Настройка поиска

    private fun setupSearch() {

        binding.searchView.setOnQueryTextListener(

            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {

                    query?.let {

                        viewModel.searchMovies(it)

                    }

                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {

                    newText?.let {

                        if (it.length > 2) {

                            viewModel.searchMovies(it)

                        }

                    }

                    return true
                }
            }
        )
    }


}