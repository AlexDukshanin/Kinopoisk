package com.example.kinopoisk.data.dto

import android.os.Parcelable
import kotlinx.serialization.Serializable

// DTO постера фильма.

data class PosterDto(

    val url: String?
) : java.io.Serializable