package com.example.pokewander.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [Species::class, SpeciesInfo::class, CaughtPokemon::class, Player::class],
    version = 2,
    exportSchema = true
)
abstract class PokeWanderDatabase : RoomDatabase() {
    abstract fun pokemonDao(): PokemonDao
}
