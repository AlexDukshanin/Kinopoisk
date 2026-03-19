package com.example.kinopoisk.domain.model

import android.os.Parcelable
import com.example.kinopoisk.data.model.Poster
import kotlinx.parcelize.Parcelize

@Parcelize
data class Movie(
    val id: Int,
    val name: String?,
    val year: Int?,
    val rating: Double?,
    val description: String?,
    val poster: Poster?
) : Parcelable
