package com.example.kinopoisk.ui.collections

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import com.example.kinopoisk.R
import com.example.kinopoisk.data.db.CollectionWithMovies
import com.example.kinopoisk.data.model.Poster
import com.example.kinopoisk.databinding.FragmentCollectionDetailsBinding
import com.example.kinopoisk.domain.model.Movie
import com.example.kinopoisk.ui.movies.MovieAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CollectionDetailsFragment : Fragment(R.layout.fragment_collection_details) {

    private var _binding: FragmentCollectionDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CollectionDetailsViewModel by viewModels()
    private val args: CollectionDetailsFragmentArgs by navArgs()

    private lateinit var adapter: MovieAdapter

    // Настраивает экран выбранной подборки:
    // список фильмов, переход в детали, удаление фильма и шаринг всей подборки.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentCollectionDetailsBinding.bind(view)

        adapter = MovieAdapter(
            onClick = { movie ->
                val action =
                    CollectionDetailsFragmentDirections
                        .actionCollectionDetailsFragmentToMovieDetailsFragment(movie.id)

                findNavController().navigate(action)
            },
            onLongClick = { movie ->
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.delete_movie_title)
                    .setMessage(
                        getString(
                            R.string.delete_movie_message,
                            movie.name ?: getString(R.string.no_title)
                        )
                    )
                    .setPositiveButton(R.string.yes) { _, _ ->
                        viewModel.removeMovie(args.collectionId, movie.id)
                    }
                    .setNegativeButton(R.string.no, null)
                    .show()
            }
        )

        binding.recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerView.adapter = adapter

        viewModel.loadCollection(args.collectionId)

        viewModel.collection.observe(viewLifecycleOwner) { collection ->
            binding.titleTextView.text = collection.collection.name

            val movies = collection.movies.map {
                Movie(
                    id = it.id,
                    name = it.name,
                    year = it.year,
                    rating = it.rating,
                    description = null,
                    poster = it.posterUrl?.let(::Poster)
                )
            }

            adapter.submitList(movies)
            setupShare(collection)
        }
    }

    // Формирует текст для шаринга подборки и запускает системное меню "Поделиться".
    private fun setupShare(collection: CollectionWithMovies) {
        binding.buttonShare.setOnClickListener {
            val text = buildString {
                append(getString(R.string.collection_share_title, collection.collection.name))
                append("\n\n")

                collection.movies.forEachIndexed { index, movie ->
                    append("${index + 1}. ${movie.name ?: getString(R.string.no_title)}\n")
                }
            }

            val intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }

            startActivity(Intent.createChooser(intent, getString(R.string.share_via)))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
