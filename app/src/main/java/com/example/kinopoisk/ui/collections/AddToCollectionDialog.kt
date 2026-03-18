package com.example.kinopoisk.ui.collections

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment

class AddToCollectionDialog : DialogFragment() {

    companion object {
        private const val KEY_MOVIE_ID = "movie_id"

        fun newInstance(movieId: Int): AddToCollectionDialog {
            val dialog = AddToCollectionDialog()
            val args = Bundle()
            args.putInt(KEY_MOVIE_ID, movieId)
            dialog.arguments = args
            return dialog
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return Dialog(requireContext())
    }
}