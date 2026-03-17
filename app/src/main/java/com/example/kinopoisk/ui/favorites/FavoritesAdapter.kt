package com.example.kinopoisk.ui.favorites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kinopoisk.data.db.MovieEntity
import com.example.kinopoisk.data.model.Poster
import com.example.kinopoisk.databinding.ItemMovieBinding
import com.example.kinopoisk.domain.model.Movie

class FavoritesAdapter(
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>() {

    private val movies = mutableListOf<MovieEntity>()

    fun submitList(list: List<MovieEntity>?) {

        movies.clear()

        list?.let {
            movies.addAll(it)
        }

        notifyDataSetChanged()
    }

    inner class FavoriteViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movieEntity: MovieEntity) {

            binding.titleTextView.text = movieEntity.name ?: "Нет названия"

            binding.posterImageView.load(movieEntity.posterUrl)

            binding.root.setOnClickListener {

                val movie = Movie(
                    id = movieEntity.id?:0,
                    name = movieEntity.name,
                    year = movieEntity.year,
                    description = null,
                    rating = movieEntity.rating,
                    poster = movieEntity.posterUrl?.let { Poster(it) }
                )

                onMovieClick(movie)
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