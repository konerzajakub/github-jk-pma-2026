package com.example.pokewander.data

import android.content.Context
import androidx.room3.Room

// Only one database instance in the whole app (singleton)
object PokeWanderDatabaseInstance {

    @Volatile
    private var INSTANCE: PokeWanderDatabase? = null

    // Returns the database, creates it the first time.
    // There is no destructive fallback: a new database version needs a Migration,
    // otherwise the app crashes instead of deleting the player's Pokémon.
    fun getDatabase(context: Context): PokeWanderDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                PokeWanderDatabase::class.java,
                "pokewander.db"
            )
                .build()
            INSTANCE = instance
            instance
        }
    }
}
