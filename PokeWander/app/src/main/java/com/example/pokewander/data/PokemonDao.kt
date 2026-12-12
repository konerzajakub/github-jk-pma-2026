package com.example.pokewander.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {

    // species

    @Query("SELECT * FROM species WHERE id = :id")
    suspend fun getSpecies(id: Int): Species?

    @Insert
    suspend fun insertSpecies(species: Species)

    @Query("UPDATE species SET discovered = 1 WHERE id = :id")
    suspend fun markDiscovered(id: Int)

    @Query("SELECT * FROM species WHERE discovered = 1")
    fun getDiscovered(): Flow<List<Species>>

    @Query("SELECT * FROM species_info WHERE speciesId = :id")
    suspend fun getSpeciesInfo(id: Int): SpeciesInfo?

    @Insert
    suspend fun insertSpeciesInfo(info: SpeciesInfo)

    // caught pokemon

    @Insert
    suspend fun insertCaught(caught: CaughtPokemon)

    @Query("UPDATE caught_pokemon SET nickname = :nickname WHERE id = :id")
    suspend fun rename(id: Long, nickname: String?)

    @Delete
    suspend fun deleteCaught(caught: CaughtPokemon)

    // @Transaction: Room reads caught_pokemon and species in one go
    @Transaction
    @Query("SELECT * FROM caught_pokemon ORDER BY caughtAt DESC")
    fun getAllCaught(): Flow<List<CaughtWithSpecies>>

    @Transaction
    @Query("SELECT * FROM caught_pokemon WHERE id = :id")
    fun getCaught(id: Long): Flow<CaughtWithSpecies?>

    @Query("SELECT COUNT(*) FROM caught_pokemon")
    suspend fun countCaught(): Int

    // player

    @Insert
    suspend fun insertPlayer(player: Player)

    // null when the player row does not exist yet
    @Query("SELECT pokeballs FROM player WHERE id = 1")
    suspend fun getPokeballs(): Int?

    @Query("SELECT pokeballs FROM player WHERE id = 1")
    fun getPokeballsFlow(): Flow<Int?>

    @Query("UPDATE player SET pokeballs = pokeballs + :count WHERE id = 1")
    suspend fun addPokeballs(count: Int)

    @Query("UPDATE player SET pokeballs = pokeballs - 1 WHERE id = 1")
    suspend fun removePokeball()
}
