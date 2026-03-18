package com.example.kinopoisk.ui.movies

import android.R.attr.onClick
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kinopoisk.domain.model.Movie
import com.example.kinopoisk.databinding.ItemMovieBinding
import android.util.Log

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

            binding.titleTextView.text = movie.name ?: "Нет названия"

            binding.posterImageView.load(movie.poster?.url)

            binding.root.setOnClickListener {

                Log.d("MOVIE_CLICK", "clicked movie id = ${movie.id}")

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

        holder.itemView.setOnLongClickListener(null)

        holder.itemView.setOnLongClickListener {
            onLongClick?.invoke(movie)
            true
        }

        holder.bind(movie)
    }

    override fun getItemCount(): Int = movies.size


}