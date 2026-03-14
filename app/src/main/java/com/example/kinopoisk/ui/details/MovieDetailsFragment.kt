package com.example.kinopoisk.ui.details

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import coil.load
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentMovieDetailsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    private val args: MovieDetailsFragmentArgs by navArgs()
    private val viewModel: MovieDetailsViewModel by viewModels()

    private var _binding: FragmentMovieDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMovieDetailsBinding.bind(view)

        val movieId = args.movieId

        viewModel.loadMovie(movieId)

        observeMovie()
    }

    private fun observeMovie() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel.movie.collect { movie ->

                movie?.let {

                    binding.titleTextView.text = it.name
                    binding.descriptionTextView.text = it.description

                    binding.posterImageView.load(it.poster?.url)

                }

            }

        }
    }
}