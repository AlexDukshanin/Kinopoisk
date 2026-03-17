package com.example.kinopoisk.ui.details

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import coil.load
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentMovieDetailsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    private var _binding: FragmentMovieDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieDetailsViewModel by viewModels()
    private val args: MovieDetailsFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMovieDetailsBinding.bind(view)

        observeMovie()
        observeFavorite()

        viewModel.loadMovie(args.movieId)

        binding.buttonFavorite.setOnClickListener {
            viewModel.toggleFavorite()
        }
    }

    private fun observeMovie() {

        viewModel.movie.observe(viewLifecycleOwner) { movie ->

            binding.titleTextView.text = movie.name ?: "Нет названия"
            binding.yearTextView.text = movie.year?.toString() ?: "-"

            val rating = movie.rating?.let { String.format("%.1f", it) } ?: "-"
            binding.ratingTextView.text = getString(R.string.rating_text, rating)

            binding.descriptionTextView.text = movie.description ?: "Описание отсутствует"

            binding.posterImageView.load(movie.poster?.url)
        }
    }

    private fun observeFavorite() {

        viewModel.isFavorite.observe(viewLifecycleOwner) { isFav ->

            // меняем текст кнопки
            binding.buttonFavorite.text =
                if (isFav) "Удалить из избранного"
                else "Добавить в избранное"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}