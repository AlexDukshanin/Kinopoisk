package com.example.kinopoisk.ui.favorites

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.ItemMovieBinding
import com.example.kinopoisk.domain.model.Movie

class FavoritesAdapter(
    private val onClick: (Movie) -> Unit,
    private val onLongClick: (Movie) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>() {

    private val movies = mutableListOf<Movie>()

    fun submitList(list: List<Movie>?) {
        movies.clear()
        list?.let(movies::addAll)
        notifyDataSetChanged()
    }

    inner class FavoriteViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {
            binding.titleTextView.text =
                movie.name ?: binding.root.context.getString(R.string.no_title)

            binding.posterImageView.load(movie.poster?.url)

            binding.root.setOnClickListener {
                onClick(movie)
            }

            binding.root.setOnLongClickListener(
                View.OnLongClickListener {
                    onLongClick(movie)
                    true
                }
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return FavoriteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(movies[position])
    }

    override fun getItemCount(): Int = movies.size
}
