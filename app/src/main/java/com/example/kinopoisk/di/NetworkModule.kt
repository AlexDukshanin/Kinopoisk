package com.example.kinopoisk.di

import com.example.kinopoisk.data.api.MovieApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// Hilt модуль.
// Здесь создаются сетевые зависимости приложения.

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Базовый URL Kinopoisk API
    private const val BASE_URL = "https://api.kinopoisk.dev/"

    // Интерцептор для добавления API ключа
    @Provides
    @Singleton
    fun provideApiKeyInterceptor(): Interceptor {

        return Interceptor { chain ->

            val request = chain.request().newBuilder()

                // Добавляем заголовок с API ключом
                .addHeader("X-API-KEY", "YOUR_API_KEY")

                .build()

            chain.proceed(request)
        }
    }

    // OkHttp клиент
    @Provides
    @Singleton
    fun provideOkHttpClient(
        interceptor: Interceptor
    ): OkHttpClient {

        return OkHttpClient.Builder()

            .addInterceptor(interceptor)

            .build()
    }

    // Retrofit
    @Provides
    @Singleton
    fun provideRetrofit(
        client: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()

            .baseUrl(BASE_URL)

            .client(client)

            .addConverterFactory(GsonConverterFactory.create())

            .build()
    }

    // API сервис
    @Provides
    @Singleton
    fun provideMovieApiService(
        retrofit: Retrofit
    ): MovieApiService {

        return retrofit.create(MovieApiService::class.java)
    }
}