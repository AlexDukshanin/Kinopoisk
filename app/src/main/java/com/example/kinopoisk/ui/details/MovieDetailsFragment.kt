package com.example.kinopoisk.ui.details

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import coil.load
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentMovieDetailsBinding
import com.example.kinopoisk.domain.model.Movie
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    private var _binding: FragmentMovieDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieDetailsViewModel by viewModels()

    private val args: MovieDetailsFragmentArgs by navArgs()

    private var currentMovie: Movie? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMovieDetailsBinding.bind(view)

        observeMovie()

        viewModel.loadMovie(args.movieId)

        binding.buttonFavorite.setOnClickListener {
            currentMovie?.let { movie ->
                viewModel.addToFavorites(movie)
            }
        }
    }

    private fun observeMovie() {

        viewModel.movie.observe(viewLifecycleOwner) { movie ->

            currentMovie = movie

            binding.titleTextView.text = movie.name ?: "Нет названия"
            binding.yearTextView.text = movie.year?.toString() ?: "-"

            val rating = movie.rating?.let { String.format("%.1f", it) } ?: "-"
            binding.ratingTextView.text = getString(R.string.rating_text, rating)

            binding.descriptionTextView.text = movie.description ?: "Описание отсутствует"

            binding.posterImageView.load(movie.poster?.url)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}