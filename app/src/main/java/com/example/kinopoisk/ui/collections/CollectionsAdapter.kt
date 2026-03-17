package com.example.kinopoisk.ui.collections

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.ItemCollectionBinding
import com.example.kinopoisk.data.db.CollectionWithMovies

class CollectionsAdapter(
    private val onClick: (CollectionWithMovies) -> Unit
) : RecyclerView.Adapter<CollectionsAdapter.CollectionViewHolder>() {

    private val items = mutableListOf<CollectionWithMovies>()

    fun submitList(list: List<CollectionWithMovies>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class CollectionViewHolder(
        private val binding: ItemCollectionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CollectionWithMovies) {

            binding.titleTextView.text = item.collection.name
                binding.countTextView.text = binding.root.context.getString(
                R.string.movies_count,
                item.movies.size
            )

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionViewHolder {
        val binding = ItemCollectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CollectionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CollectionViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}