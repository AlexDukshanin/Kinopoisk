package com.example.kinopoisk.ui.movies

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.ItemMovieBinding
import com.example.kinopoisk.domain.model.Movie

class MovieAdapter(
    private val onClick: (Movie) -> Unit,
    private val onLongClick: ((Movie) -> Unit)? = null
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    private val movies = mutableListOf<Movie>()

    fun submitList(newMovies: List<Movie>) {
        movies.clear()
        movies.addAll(newMovies)
        notifyDataSetChanged()
    }

    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {
            binding.titleTextView.text =
                movie.name ?: binding.root.context.getString(R.string.no_title)

            binding.posterImageView.load(movie.poster?.url)

            binding.root.setOnClickListener {
                onClick(movie)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.itemView.setOnLongClickListener(
            if (onLongClick != null) {
                View.OnLongClickListener {
                    onLongClick.invoke(movie)
                    true
                }
            } else {
                null
            }
        )

        holder.bind(movie)
    }

    override fun getItemCount(): Int = movies.size
}
