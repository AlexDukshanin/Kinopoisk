import java.util.Properties

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")

if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.navigation.safe.args)
    id("kotlin-parcelize")

}

android {

    namespace = "com.example.kinopoisk"

    compileSdk = 36

    defaultConfig {

        applicationId = "com.example.kinopoisk"

        minSdk = 31
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        // Получаем API ключ
        val apiKey = localProperties.getProperty("KINOPOISK_API_KEY") ?: ""

        buildConfigField("String", "KINOPOISK_API_KEY", "\"$apiKey\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {

        // Включаем ViewBinding
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {

    // Основные Android библиотеки

    implementation(libs.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)

    // Coroutines

    implementation(libs.coroutines)

    // MVVM

    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.runtime)

    // Navigation

    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // Retrofit

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)

    // OkHttp

    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // Room

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.google.material)
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
    ksp(libs.room.compiler)

    // Hilt

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Coil

    implementation(libs.coil)
// Material Design
    implementation(libs.material.v1110)
    testImplementation(kotlin("test"))
}