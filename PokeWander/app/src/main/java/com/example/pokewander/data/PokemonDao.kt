package com.example.pokewander.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {

    // species

    @Query("SELECT * FROM species WHERE id = :id")
    suspend fun getSpecies(id: Int): Species?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSpecies(species: Species)

    @Query("UPDATE species SET discovered = 1 WHERE id = :id")
    suspend fun markDiscovered(id: Int)

    @Query("SELECT * FROM species WHERE discovered = 1")
    fun observeDiscovered(): Flow<List<Species>>

    @Query("SELECT * FROM species_info WHERE speciesId = :id")
    suspend fun getSpeciesInfo(id: Int): SpeciesInfo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpeciesInfo(info: SpeciesInfo)

    // caught pokemon

    @Insert
    suspend fun insertCaught(caught: CaughtPokemon): Long

    @Query("UPDATE caught_pokemon SET nickname = :nickname WHERE id = :id")
    suspend fun rename(id: Long, nickname: String?)

    @Delete
    suspend fun deleteCaught(caught: CaughtPokemon)

    @Transaction
    @Query("SELECT * FROM caught_pokemon ORDER BY caughtAt DESC")
    fun observeCaught(): Flow<List<CaughtWithSpecies>>

    @Transaction
    @Query("SELECT * FROM caught_pokemon WHERE id = :id")
    fun observeCaught(id: Long): Flow<CaughtWithSpecies?>

    @Query("SELECT COUNT(*) FROM caught_pokemon")
    suspend fun countCaught(): Int

    // player

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlayer(player: Player)

    @Query("SELECT pokeballs FROM player WHERE id = 1")
    fun observePokeballs(): Flow<Int?>

    @Query("UPDATE player SET pokeballs = pokeballs + :count WHERE id = 1")
    suspend fun addPokeballs(count: Int)

    @Query("UPDATE player SET pokeballs = pokeballs - 1 WHERE id = 1 AND pokeballs > 0")
    suspend fun usePokeball(): Int
}
