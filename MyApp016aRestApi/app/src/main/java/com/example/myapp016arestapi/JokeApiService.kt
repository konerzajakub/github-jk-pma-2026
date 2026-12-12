package com.example.myapp016arestapi

import retrofit2.http.GET

interface JokeApiService {

    // cesta za zakladni adresou (BASE_URL)
    @GET("joke/Programming?safe-mode&type=twopart")
    suspend fun getProgrammingJoke(): JokeResponse
}
