package com.example.kinopoisk.ui.movies

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter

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
import android.widget.Toast
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.kinopoisk.domain.model.MovieCategory

/*
Fragment отображает список фильмов
*/

@AndroidEntryPoint
class MoviesFragment : Fragment(R.layout.fragment_movies) {

    private var _binding: FragmentMoviesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieViewModel by viewModels()

    private var recyclerState: Parcelable? = null

    private var currentCategory: MovieCategory? = null

    private val adapter = MovieAdapter(
        onClick = { movie ->

            Log.d("NAVIGATION_DEBUG", "open movie ${movie.id}")

            movie.id.let { id ->

                val action =
                    MoviesFragmentDirections
                        .actionMoviesFragmentToMovieDetailsFragment(id)

                findNavController().navigate(action)
            }
        }
    )


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMoviesBinding.bind(view)

        view.clearFocus()

        setupSpinner()

        setupRecyclerView()

        setupSearch()

        observeMovies()

        observeError()



        /*viewModel.loadMovies()*/
    }



    private fun observeError() {

        viewModel.error.observe(viewLifecycleOwner) { message ->

            Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // 🔥 Spinner с категориями
    private fun setupSpinner() {

        val categories = resources.getStringArray(R.array.movie_categories)

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )

        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.categorySpinner.adapter = spinnerAdapter

        binding.categorySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    val category = when (position) {
                        0 -> MovieCategory.TOP
                        1 -> MovieCategory.POPULAR
                        else -> MovieCategory.NEW
                    }

                    // 👉 если категория та же — ничего не делаем
                    if (currentCategory == category) return

                    currentCategory = category
                    viewModel.setCategory(category)
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
    }


    private fun setupRecyclerView() {

        binding.moviesRecyclerView.layoutManager =
            GridLayoutManager(
                requireContext(), 2
            )

        binding.moviesRecyclerView.adapter = adapter

        binding.moviesRecyclerView.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {

                override fun onScrolled(
                    recyclerView: RecyclerView,
                    dx: Int,
                    dy: Int
                ) {

                    super.onScrolled(recyclerView, dx, dy)

                    val layoutManager =
                        recyclerView.layoutManager as GridLayoutManager

                    val totalItems = layoutManager.itemCount
                    val lastVisible = layoutManager.findLastVisibleItemPosition()

                    if (lastVisible >= totalItems - 6) {

                        recyclerView.post {
                            viewModel.loadMovies()
                        }

                    }
                }
            }
        )
    }

    private fun observeMovies() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                androidx.lifecycle.Lifecycle.State.STARTED
            ) {

                viewModel.movies.collect { movies ->

                    Log.d("MOVIES_DEBUG", "movies size = ${movies.size}")

                    adapter.submitList(movies)

                    recyclerState?.let { state ->
                        binding.moviesRecyclerView.post {
                            binding.moviesRecyclerView.layoutManager
                                ?.onRestoreInstanceState(state)
                        }
                        recyclerState = null
                    }
                }
            }
        }
    }


//Настройка поиска

    private fun setupSearch() {

        binding.searchView.isIconified = false

        binding.searchView.clearFocus()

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
                        } else if (it.isEmpty()) {
                            viewModel.restoreMovies()
                        }
                    }

                    return true
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()

        binding.searchView.clearFocus()

        val imm = requireContext()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        imm.hideSoftInputFromWindow(binding.searchView.windowToken, 0)
    }

    override fun onPause() {
        super.onPause()

        recyclerState = binding.moviesRecyclerView.layoutManager?.onSaveInstanceState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }




}

