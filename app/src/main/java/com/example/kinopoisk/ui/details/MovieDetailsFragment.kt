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
import android.content.Intent
import android.widget.Toast

@AndroidEntryPoint
class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    private var _binding: FragmentMovieDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieDetailsViewModel by viewModels()
    private val args: MovieDetailsFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.clearFocus()

        _binding = FragmentMovieDetailsBinding.bind(view)

        observeMovie()
        observeFavorite()

        viewModel.loadMovie(args.movieId)

        binding.buttonFavorite.setOnClickListener {
            viewModel.toggleFavorite()

            // анимация ❤️
            binding.buttonFavorite.animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(150)
                .withEndAction {
                    binding.buttonFavorite.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                }
        }

        binding.buttonShare.setOnClickListener {

            val movie = viewModel.movie.value ?: return@setOnClickListener

            val shareText = getString(
                R.string.share_text,
                movie.name ?: "-",
                movie.year?.toString() ?: "-",
                movie.rating?.toString() ?: "-"
            )

            val intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }

            startActivity(Intent.createChooser(intent, getString(R.string.share_via)))
        }

        binding.buttonAddToCollection.setOnClickListener {

            val movie = viewModel.movie.value ?: return@setOnClickListener

            viewModel.addToCollection(movie)

            Toast.makeText(
                requireContext(),
                getString(R.string.added_to_collection),
                Toast.LENGTH_SHORT
            ).show()

            // 👇 ВОТ ЭТО ЧИНИТ ТВОЙ БАГ
            binding.buttonAddToCollection.text =
                getString(R.string.added_to_collection)
        }


    }

    private fun observeMovie() {

        viewModel.movie.observe(viewLifecycleOwner) { movie ->

            binding.titleTextView.text = movie.name ?: getString(R.string.no_title)
            binding.yearTextView.text = movie.year?.toString() ?: "-"

            val rating = movie.rating?.let { String.format("%.1f", it) } ?: "-"
            binding.ratingTextView.text = getString(R.string.rating_text, rating)

            binding.descriptionTextView.text =
                movie.description ?: getString(R.string.no_description)

            binding.posterImageView.load(movie.poster?.url)
        }
    }

    private fun observeFavorite() {

        viewModel.isFavorite.observe(viewLifecycleOwner) { isFav ->

            val icon = if (isFav)
                R.drawable.ic_favorite
            else
                R.drawable.ic_favorite_border

            binding.buttonFavorite.setImageResource(icon)

            val desc = if (isFav)
                getString(R.string.remove_from_favorites)
            else
                getString(R.string.add_to_favorites)

            binding.buttonFavorite.contentDescription = desc


        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}