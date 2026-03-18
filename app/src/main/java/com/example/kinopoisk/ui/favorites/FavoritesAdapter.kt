package com.example.kinopoisk.ui.favorites

import android.R.attr.onClick
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kinopoisk.databinding.ItemMovieBinding
import com.example.kinopoisk.domain.model.Movie

class FavoritesAdapter(
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>() {

    private val movies = mutableListOf<Movie>()

    fun submitList(list: List<Movie>?) {

        movies.clear()

        list?.let {
            movies.addAll(it)
        }

        notifyDataSetChanged()
    }

    inner class FavoriteViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {

            binding.titleTextView.text = movie.name ?: "Нет названия"

            binding.posterImageView.load(movie.poster?.url)

            binding.root.setOnClickListener {
                onClick(movie)
            }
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