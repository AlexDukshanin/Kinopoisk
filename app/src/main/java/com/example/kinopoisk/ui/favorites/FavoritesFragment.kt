package com.example.kinopoisk.ui.favorites

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentFavoritesBinding
import com.example.kinopoisk.domain.model.Movie
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoritesViewModel by viewModels()

    private lateinit var adapter: FavoritesAdapter

    // Настраивает экран избранного:
    // короткое нажатие открывает детали фильма, долгое нажатие удаляет его из избранного.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentFavoritesBinding.bind(view)

        adapter = FavoritesAdapter(
            onClick = { movie ->
                val action =
                    FavoritesFragmentDirections
                        .actionFavoritesFragmentToMovieDetailsFragment(movie.id)

                findNavController().navigate(action)
            },
            onLongClick = { movie ->
                showDeleteFavoriteDialog(movie)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.favoriteMovies.observe(viewLifecycleOwner) { movies ->
            adapter.submitList(movies)
        }
    }

    // Показывает подтверждение удаления фильма из избранного.
    private fun showDeleteFavoriteDialog(movie: Movie) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.remove_from_favorites)
            .setMessage(
                getString(
                    R.string.remove_from_favorites_message,
                    movie.name ?: getString(R.string.no_title)
                )
            )
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.removeFromFavorites(movie.id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
