package com.example.kinopoisk.ui.collections

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kinopoisk.R
import com.example.kinopoisk.data.db.CollectionWithMovies
import com.example.kinopoisk.databinding.FragmentCollectionsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CollectionsFragment : Fragment(R.layout.fragment_collections) {

    private var _binding: FragmentCollectionsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CollectionsViewModel by viewModels()

    private lateinit var adapter: CollectionsAdapter

    // Настраивает экран подборок:
    // короткое нажатие открывает подборку, долгое нажатие показывает действия над ней.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentCollectionsBinding.bind(view)

        adapter = CollectionsAdapter(
            onClick = { collection ->
                val action =
                    CollectionsFragmentDirections
                        .actionCollectionsFragmentToCollectionDetailsFragment(
                            collection.collection.id
                        )

                findNavController().navigate(action)
            },
            onLongClick = { collection ->
                showCollectionActions(collection)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.collections.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }
    }

    // Показывает меню действий для выбранной подборки.
    private fun showCollectionActions(collection: CollectionWithMovies) {
        val options = arrayOf(
            getString(R.string.rename_collection),
            getString(R.string.delete_collection)
        )

        AlertDialog.Builder(requireContext())
            .setTitle(collection.collection.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showRenameDialog(collection)
                    1 -> showDeleteDialog(collection)
                }
            }
            .show()
    }

    // Открывает диалог переименования подборки.
    private fun showRenameDialog(collection: CollectionWithMovies) {
        val editText = EditText(requireContext()).apply {
            setText(collection.collection.name)
            hint = getString(R.string.collection_name_hint)
            setSelection(text.length)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.rename_collection)
            .setView(editText)
            .setPositiveButton(R.string.save) { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotBlank() && newName != collection.collection.name) {
                    viewModel.renameCollection(collection.collection.id, newName)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    // Открывает диалог подтверждения удаления подборки.
    private fun showDeleteDialog(collection: CollectionWithMovies) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_collection)
            .setMessage(
                getString(
                    R.string.delete_collection_message,
                    collection.collection.name
                )
            )
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteCollection(collection.collection.id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
