package com.example.kinopoisk.ui.movies

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentMoviesBinding
import com.example.kinopoisk.domain.model.MovieCategory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MoviesFragment : Fragment(R.layout.fragment_movies) {

    private var _binding: FragmentMoviesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieViewModel by viewModels()

    private var recyclerState: Parcelable? = null
    private var currentCategory: MovieCategory? = null
    private var searchJob: Job? = null

    private val adapter = MovieAdapter(
        onClick = { movie ->
            val action =
                MoviesFragmentDirections
                    .actionMoviesFragmentToMovieDetailsFragment(movie.id)

            findNavController().navigate(action)
        }
    )

    // Инициализирует экран списка фильмов:
    // настраивает фильтр по категориям, список, поиск и подписки на данные.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMoviesBinding.bind(view)

        view.clearFocus()

        setupSpinner()
        setupRecyclerView()
        setupSearch()
        observeMovies()
        observeError()
    }

    // Показывает пользователю текст ошибки, если загрузка данных не удалась.
    private fun observeError() {
        viewModel.errorMessageRes.observe(viewLifecycleOwner) { messageRes ->
            Toast.makeText(
                requireContext(),
                getString(messageRes),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Настраивает spinner для переключения между категориями фильмов.
    private fun setupSpinner() {
        val categories = resources.getStringArray(R.array.movie_categories)

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )

        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.categorySpinner.adapter = spinnerAdapter
        currentCategory = viewModel.category.value ?: MovieCategory.TOP
        binding.categorySpinner.setSelection(currentCategory?.ordinal ?: 0, false)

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

                    if (currentCategory == category) return

                    currentCategory = category
                    viewModel.setCategory(category)
                }

                override fun onNothingSelected(parent: AdapterView<*>) = Unit
            }
    }

    // Настраивает сетку с фильмами и бесконечную прокрутку для подгрузки страниц.
    private fun setupRecyclerView() {
        binding.moviesRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.moviesRecyclerView.adapter = adapter

        binding.moviesRecyclerView.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    val layoutManager = recyclerView.layoutManager as GridLayoutManager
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

    // Подписывается на поток фильмов из ViewModel и обновляет RecyclerView.
    private fun observeMovies() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                androidx.lifecycle.Lifecycle.State.STARTED
            ) {
                viewModel.movies.collect { movies ->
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

    // Настраивает поиск фильмов с небольшой задержкой, чтобы не отправлять запрос на каждый символ.
    private fun setupSearch() {
        binding.searchView.setIconifiedByDefault(false)
        binding.searchView.post {
            binding.searchView.clearFocus()
            hideKeyboard()
        }

        binding.searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                hideKeyboard()
            }
        }

        binding.searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    searchJob?.cancel()
                    viewModel.searchMovies(query.orEmpty())
                    binding.searchView.clearFocus()
                    hideKeyboard()
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    val query = newText.orEmpty()

                    searchJob?.cancel()

                    when {
                        query.isBlank() -> viewModel.restoreMovies()
                        query.trim().length > 2 -> {
                            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                                delay(400)
                                viewModel.searchMovies(query)
                            }
                        }
                    }

                    return true
                }
            }
        )
    }

    // Принудительно скрывает клавиатуру, когда поиск не находится в фокусе.
    private fun hideKeyboard() {
        val imm = requireContext()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        imm.hideSoftInputFromWindow(binding.searchView.windowToken, 0)
    }

    // При возврате на вкладку фильмов снимает фокус с поиска,
    // чтобы клавиатура не появлялась автоматически.
    override fun onResume() {
        super.onResume()

        binding.root.post {
            binding.searchView.clearFocus()
            hideKeyboard()
        }
    }

    override fun onPause() {
        super.onPause()
        recyclerState = binding.moviesRecyclerView.layoutManager?.onSaveInstanceState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }
}
