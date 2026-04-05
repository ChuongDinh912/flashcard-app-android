package com.example.flashcardapp.network

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface TranslateApiService {
    @GET("get")
    fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String = "en|vi"
    ): Call<Map<String, Any>>
}