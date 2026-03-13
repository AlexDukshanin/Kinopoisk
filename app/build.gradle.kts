plugins {

    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)

    // Dependency Injection
    alias(libs.plugins.hilt)

    // Современная замена kapt
    alias(libs.plugins.ksp)
}

android {

    namespace = "com.example.kinopoiskdiploma"

    compileSdk = 36

    defaultConfig {

        applicationId = "com.example.kinopoiskdiploma"

        minSdk = 31
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {

        // Включаем ViewBinding для удобной работы с layout
        viewBinding = true
    }

    compileOptions {

        // Используем современную JVM
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlin {
        // Настройки компилятора Kotlin (новый API вместо kotlinOptions)
        compilerOptions {

            // Используем современную JVM
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }

    dependencies {

        // Основные Android библиотеки

        implementation(libs.core.ktx)
        implementation(libs.appcompat)
        implementation(libs.material)

        // Coroutines для асинхронной работы (API, база данных)

        implementation(libs.coroutines)

        // MVVM архитектура

        implementation(libs.lifecycle.viewmodel)
        implementation(libs.lifecycle.livedata)
        implementation(libs.lifecycle.runtime)

        // Navigation Component для навигации между экранами

        implementation(libs.navigation.fragment)
        implementation(libs.navigation.ui)

        // Retrofit — работа с API Kinopoisk

        implementation(libs.retrofit)
        implementation(libs.retrofit.gson)

        // OkHttp — сетевые запросы

        implementation(libs.okhttp)
        implementation(libs.okhttp.logging)

        // Room — локальная база данных (избранные фильмы)

        implementation(libs.room.runtime)
        implementation(libs.room.ktx)

        // KSP компилятор Room

        ksp(libs.room.compiler)

        // Hilt — Dependency Injection

        implementation(libs.hilt.android)
        ksp(libs.hilt.compiler)

        // Coil — загрузка постеров фильмов

        implementation(libs.coil)
    }
}