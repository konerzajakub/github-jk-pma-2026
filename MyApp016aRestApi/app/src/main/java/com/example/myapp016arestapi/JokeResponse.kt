package com.example.myapp016arestapi

// nazvy promennych musi byt stejne jako klice v JSONu
data class JokeResponse(
    val error: Boolean,
    val category: String,
    val setup: String,
    val delivery: String
)
