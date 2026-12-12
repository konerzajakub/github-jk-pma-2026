package com.example.myapp016arestapi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // zakladni adresa serveru, musi koncit lomitkem
    private const val BASE_URL = "https://v2.jokeapi.dev/"

    // Retrofit se vytvori az pri prvnim pouziti
    val api: JokeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JokeApiService::class.java)
    }
}
