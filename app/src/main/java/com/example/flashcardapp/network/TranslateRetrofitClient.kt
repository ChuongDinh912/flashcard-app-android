package com.example.flashcardapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TranslateRetrofitClient {

    private const val BASE_URL = "https://api.mymemory.translated.net/"

    val instance: TranslateApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TranslateApiService::class.java)
    }
}