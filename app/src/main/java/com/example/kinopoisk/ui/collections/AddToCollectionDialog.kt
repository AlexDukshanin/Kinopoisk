package com.example.kinopoisk.ui.collections

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import androidx.core.os.BundleCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kinopoisk.R
import com.example.kinopoisk.databinding.DialogAddToCollectionBinding
import com.example.kinopoisk.domain.model.Movie
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddToCollectionDialog : DialogFragment() {

    private var _binding: DialogAddToCollectionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddToCollectionViewModel by viewModels()

    private lateinit var adapter: AddToCollectionAdapter
    private lateinit var movie: Movie

    companion object {
        private const val KEY_MOVIE = "movie"

        fun newInstance(movie: Movie): AddToCollectionDialog {
            return AddToCollectionDialog().apply {
                arguments = Bundle().apply {
                    putParcelable(KEY_MOVIE, movie)
                }
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddToCollectionBinding.inflate(requireActivity().layoutInflater)

        movie = requireNotNull(
            BundleCompat.getParcelable(requireArguments(), KEY_MOVIE, Movie::class.java)
        )

        setupRecycler()
        observeCollections()

        viewModel.load(movie)

        binding.createCollection.setOnClickListener {
            showCreateDialog()
        }

        binding.btnDone.setOnClickListener {
            dismiss()
        }

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setCancelable(true)
            .create()
    }

    private fun setupRecycler() {
        adapter = AddToCollectionAdapter { collection ->
            viewModel.toggle(collection)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun observeCollections() {
        viewModel.collections.observe(this) { collections ->
            if (_binding != null) {
                adapter.submitList(collections)
            }
        }
    }

    private fun showCreateDialog() {
        val editText = EditText(requireContext()).apply {
            hint = getString(R.string.collection_name_hint)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.new_collection_title)
            .setView(editText)
            .setPositiveButton(R.string.create) { _, _ ->
                val name = editText.text.toString().trim()

                if (name.isNotBlank()) {
                    viewModel.createCollection(name)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
    }

    override fun onStart() {
        super.onStart()

        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
