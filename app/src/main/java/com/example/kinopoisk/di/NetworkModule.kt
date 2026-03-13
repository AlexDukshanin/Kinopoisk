package com.example.kinopoisk.di

import com.example.kinopoisk.BuildConfig
import com.example.kinopoisk.data.api.MovieApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

// Hilt модуль сетевого слоя приложения.
// Здесь создаются и предоставляются зависимости для работы с API.

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Базовый URL Kinopoisk API
    private const val BASE_URL = "https://api.kinopoisk.dev/"

    // Интерцептор для добавления API ключа к каждому запросу
    @Provides
    @Singleton
    fun provideApiKeyInterceptor(): Interceptor {

        return Interceptor { chain ->

            val request = chain.request()
                .newBuilder()

                // Добавляем заголовок с API ключом
                .addHeader("X-API-KEY", BuildConfig.KINOPOISK_API_KEY)

                .build()

            chain.proceed(request)
        }
    }

    // Интерцептор логирования сетевых запросов
    // Полезен для разработки и отладки
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {

        return HttpLoggingInterceptor().apply {

            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    // OkHttp клиент
    @Provides
    @Singleton
    fun provideOkHttpClient(
        apiKeyInterceptor: Interceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {

        return OkHttpClient.Builder()

            // Интерцептор с API ключом
            .addInterceptor(apiKeyInterceptor)

            // Интерцептор логирования
            .addInterceptor(loggingInterceptor)

            // Таймауты сети
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

            .build()
    }

    // Retrofit
    @Provides
    @Singleton
    fun provideRetrofit(
        client: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()

            // Базовый URL API
            .baseUrl(BASE_URL)

            // OkHttp клиент
            .client(client)

            // Конвертер JSON → Kotlin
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

//Как объяснить это на защите
//
//Можно сказать так:
//
//Для работы с API используется библиотека Retrofit, которая упрощает выполнение HTTP запросов.
//
//В приложении используется OkHttpClient, к которому подключены Interceptors.
//
//Первый Interceptor автоматически добавляет API ключ Kinopoisk ко всем запросам.
//
//Второй Interceptor используется для логирования сетевых запросов, что упрощает отладку приложения.
//
//Для внедрения зависимостей используется Hilt, который предоставляет Retrofit и API сервис через DI контейнер.