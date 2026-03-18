package com.example.kinopoisk.ui.collections

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.FragmentCollectionDetailsBinding
import com.example.kinopoisk.ui.movies.MovieAdapter
import dagger.hilt.android.AndroidEntryPoint
import android.app.AlertDialog

@AndroidEntryPoint
class CollectionDetailsFragment : Fragment(R.layout.fragment_collection_details) {

    private var _binding: FragmentCollectionDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CollectionDetailsViewModel by viewModels()
    private val args: CollectionDetailsFragmentArgs by navArgs()

    private lateinit var adapter: MovieAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentCollectionDetailsBinding.bind(view)

        adapter = MovieAdapter(
            onClick = { },
            onLongClick = { movie ->

                AlertDialog.Builder(requireContext())
                    .setTitle("Удалить фильм?")
                    .setMessage("Удалить \"${movie.name}\"?")
                    .setPositiveButton("Да") { _, _ ->
                        viewModel.removeMovie(args.collectionId, movie.id)
                    }
                    .setNegativeButton("Нет", null)
                    .show()
            }
        )

        binding.recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerView.adapter = adapter

        viewModel.loadCollection(args.collectionId)

        viewModel.collection.observe(viewLifecycleOwner) { collection ->

            binding.titleTextView.text = collection.collection.name

            // 🔥 МАППИНГ Entity → Movie
            val movies = collection.movies.map {
                com.example.kinopoisk.domain.model.Movie(
                    id = it.id,
                    name = it.name,
                    year = it.year,
                    rating = it.rating,
                    description = null,
                    poster = it.posterUrl?.let { url ->
                        com.example.kinopoisk.data.model.Poster(url)
                    }
                )
            }

            adapter.submitList(movies)

            setupShare(collection)
        }
    }

    private fun setupShare(collection: com.example.kinopoisk.data.db.CollectionWithMovies) {

        binding.buttonShare.setOnClickListener {

            val text = buildString {

                append(getString(R.string.collection_share_title, collection.collection.name))
                append("\n\n")

                collection.movies.forEachIndexed { index, movie ->
                    append("${index + 1}. ${movie.name ?: "-"}\n")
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