package com.example.kinopoisk.data.di

import android.content.Context
import androidx.room.Room
import com.example.kinopoisk.data.db.FavoriteMovieDao
import com.example.kinopoisk.data.db.MovieDatabase
import com.example.kinopoisk.data.db.MovieDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): MovieDatabase {

        return Room.databaseBuilder(
            context,
            MovieDatabase::class.java,
            "movie_database"
        ).build()
    }

    @Provides
    fun provideMovieDao(
        database: MovieDatabase
    ): MovieDao {

        return database.movieDao()
    }

    @Provides
    fun provideFavoriteMovieDao(
        database: MovieDatabase
    ): FavoriteMovieDao {

        return database.favoriteMovieDao()
    }
}