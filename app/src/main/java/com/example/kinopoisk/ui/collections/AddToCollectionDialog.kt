package com.example.kinopoisk.ui.collections

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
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

        fun newInstance(movie: Movie): AddToCollectionDialog {
            val dialog = AddToCollectionDialog()
            val args = Bundle()
            args.putParcelable("movie", movie)
            dialog.arguments = args
            return dialog
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        val binding = DialogAddToCollectionBinding.inflate(requireActivity().layoutInflater)
        _binding = binding

        movie = requireArguments().getParcelable("movie")!!

        setupRecycler()
        observe()

        viewModel.load(movie)

        binding.createCollection.setOnClickListener {
            showCreateDialog()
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

    private fun observe() {
        viewModel.collections.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }
    }

    private fun showCreateDialog() {

        val editText = EditText(requireContext())

        AlertDialog.Builder(requireContext())
            .setTitle("Новая подборка")
            .setView(editText)
            .setPositiveButton("Создать") { _, _ ->

                val name = editText.text.toString()

                if (name.isNotBlank()) {
                    viewModel.createCollection(name)
                }
            }
            .setNegativeButton("Отмена", null)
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