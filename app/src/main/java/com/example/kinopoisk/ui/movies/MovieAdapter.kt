package com.example.kinopoisk.ui.movies

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kinopoisk.data.model.Movie
import com.example.kinopoisk.databinding.ItemMovieBinding

/*
Adapter — это класс, который связывает данные (фильмы)
и RecyclerView.

Он отвечает за:
1. создание View элементов
2. привязку данных к View
*/

class MovieAdapter(
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    // Список фильмов
    private val movies = mutableListOf<Movie>()



    /*
    Метод обновляет список фильмов.
    Вызывается когда приходят новые данные из API.
     */
    fun submitList(newMovies: List<Movie>) {

        movies.clear()
        movies.addAll(newMovies)

        notifyDataSetChanged()
    }

    /*
    ViewHolder хранит ссылки на View внутри item_movie.xml
     */
    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {


//Метод привязывает данные фильма к UI.
//Вызывается для каждого элемента списка.

        fun bind(movie: Movie) {

            binding.root.setOnClickListener {

                onMovieClick(movie)

            }

            // название фильма
            binding.titleTextView.text = movie.name ?: "Нет названия"

            // загрузка постера через Coil
            binding.posterImageView.load(movie.poster?.url)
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

        holder.bind(movies[position])
    }

    override fun getItemCount(): Int = movies.size


}