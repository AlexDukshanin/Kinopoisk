package com.example.kinopoisk

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kinopoisk.databinding.ActivityMainBinding

// Главная Activity приложения.
// Используется ViewBinding для безопасной работы с layout.

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализация ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)

        // Устанавливаем layout
        setContentView(binding.root)
    }
}