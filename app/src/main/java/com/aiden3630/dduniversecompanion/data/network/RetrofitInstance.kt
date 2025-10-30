package com.aiden3630.dduniversecompanion.data.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import retrofit2.Retrofit

object RetrofitInstance {

    // Базовый URL для всех наших запросов к API
    private const val BASE_URL = "https://www.dnd5eapi.co/"

    // Настраиваем Json-конвертер, чтобы он игнорировал неизвестные поля
    private val json = Json { ignoreUnknownKeys = true }

    // Создаем "ленивый" экземпляр Retrofit. Он будет создан только один раз при первом обращении.
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaTypeOrNull()!!)) // <-- ЗАКОММЕНТИРУЙТЕ
            .build()
    }


     val api: DndApiService by lazy {
         retrofit.create(DndApiService::class.java)
     }
}