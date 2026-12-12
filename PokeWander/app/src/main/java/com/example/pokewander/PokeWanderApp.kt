package com.example.pokewander

import android.app.Activity
import android.app.Application
import androidx.fragment.app.Fragment
import com.example.pokewander.data.AppDatabase
import com.example.pokewander.data.PokeApi
import com.example.pokewander.data.PokemonRepository

class PokeWanderApp : Application() {

    val repository by lazy {
        PokemonRepository(AppDatabase.create(this), PokeApi.create())
    }
}

val Fragment.repository: PokemonRepository
    get() = (requireActivity().application as PokeWanderApp).repository

val Activity.repository: PokemonRepository
    get() = (application as PokeWanderApp).repository
