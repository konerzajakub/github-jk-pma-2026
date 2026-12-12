package com.example.pokewander.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Species::class, SpeciesInfo::class, CaughtPokemon::class, Player::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pokemonDao(): PokemonDao

    companion object {
        fun create(context: Context): AppDatabase =
            // No destructive fallback: a schema change without a migration crashes on start
            // instead of silently deleting the player's Pokémon. A new version needs a
            // Migration (or @AutoMigration) from the previous one.
            Room.databaseBuilder(context, AppDatabase::class.java, "pokewander.db")
                .build()
    }
}
