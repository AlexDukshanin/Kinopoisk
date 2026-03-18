package com.example.kinopoisk.ui.collections

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kinopoisk.databinding.ItemCollectionSelectBinding

class AddToCollectionAdapter(
    private val onClick: (CollectionUi) -> Unit
) : RecyclerView.Adapter<AddToCollectionAdapter.VH>() {

    private var items: List<CollectionUi> = emptyList()

    fun submitList(list: List<CollectionUi>) {
        items = list
        notifyDataSetChanged()
    }

    inner class VH(private val binding: ItemCollectionSelectBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CollectionUi) {

            binding.checkBox.text = item.name
            binding.checkBox.isChecked = item.isSelected

            binding.checkBox.setOnCheckedChangeListener(null)
            binding.checkBox.isChecked = item.isSelected

            binding.checkBox.setOnCheckedChangeListener { _, _ ->
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCollectionSelectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size
}