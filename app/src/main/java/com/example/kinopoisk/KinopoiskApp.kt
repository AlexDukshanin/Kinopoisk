package com.example.kinopoisk

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Аннотация HiltAndroidApp запускает генерацию кода для Dependency Injection
// Это главный entry point Hilt в приложении

@HiltAndroidApp
class KinopoiskApp : Application()


//В приложении используется Dependency Injection через Hilt.
//Главной точкой инициализации является класс KinopoiskApp, который наследуется от Application и помечен аннотацией @HiltAndroidApp.
//Это позволяет Hilt автоматически генерировать контейнер зависимостей для всего приложения.