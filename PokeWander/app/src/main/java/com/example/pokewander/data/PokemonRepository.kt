package com.example.pokewander.data

import androidx.room.withTransaction
import com.example.pokewander.GameRules

class PokemonRepository(
    private val db: AppDatabase,
    private val api: PokeApi
) {
    private val dao = db.pokemonDao()

    val caught = dao.observeCaught()
    val discovered = dao.observeDiscovered()
    val pokeballs = dao.observePokeballs()

    suspend fun ensurePlayer() {
        dao.insertPlayer(Player(pokeballs = GameRules.START_POKEBALLS))
    }

    /** Species from the local cache, or downloaded from PokéAPI and cached. */
    suspend fun getSpecies(id: Int): Species {
        dao.getSpecies(id)?.let { return it }
        val response = api.getPokemon(id)
        val stats = response.stats.associate { it.stat.name to it.baseStat }
        val species = Species(
            id = response.id,
            name = response.name.replaceFirstChar { it.uppercase() },
            types = response.types.joinToString(", ") { it.type.name },
            spriteUrl = response.sprites.frontDefault,
            artworkUrl = response.sprites.other?.officialArtwork?.frontDefault,
            cryUrl = response.cries?.latest,
            height = response.height,
            weight = response.weight,
            baseExperience = response.baseExperience,
            hp = stats["hp"] ?: 0,
            attack = stats["attack"] ?: 0,
            defense = stats["defense"] ?: 0,
            specialAttack = stats["special-attack"] ?: 0,
            specialDefense = stats["special-defense"] ?: 0,
            speed = stats["speed"] ?: 0,
            abilities = response.abilities.joinToString(", ") {
                prettify(it.ability.name) + if (it.isHidden) " (hidden)" else ""
            }
        )
        dao.insertSpecies(species)
        return species
    }

    /** Species details from the local cache, or downloaded from PokéAPI and cached. */
    suspend fun getSpeciesInfo(id: Int): SpeciesInfo {
        dao.getSpeciesInfo(id)?.let { return it }
        val response = api.getPokemonSpecies(id)
        val info = SpeciesInfo(
            speciesId = id,
            genus = response.genera.firstOrNull { it.language.name == "en" }?.genus,
            description = response.flavorTextEntries.lastOrNull { it.language.name == "en" }
                ?.flavorText?.replace(Regex("\\s+"), " "),
            habitat = response.habitat?.name,
            generation = response.generation.name.substringAfter("-").uppercase(),
            captureRate = response.captureRate,
            isLegendary = response.isLegendary,
            isMythical = response.isMythical
        )
        dao.insertSpeciesInfo(info)
        return info
    }

    fun observeCaught(id: Long) = dao.observeCaught(id)

    suspend fun isInventoryFull(): Boolean =
        dao.countCaught() >= GameRules.INVENTORY_CAPACITY

    suspend fun pickUpPokeballs() = dao.addPokeballs(GameRules.POKEBALLS_PER_DROP)

    /** Returns false when the player has no Pokéball left. */
    suspend fun usePokeball(): Boolean = dao.usePokeball() > 0

    suspend fun catch(species: Species) {
        db.withTransaction {
            dao.insertCaught(CaughtPokemon(speciesId = species.id, caughtAt = System.currentTimeMillis()))
            dao.markDiscovered(species.id)
        }
    }

    suspend fun rename(caught: CaughtPokemon, nickname: String?) =
        dao.rename(caught.id, nickname?.trim()?.ifEmpty { null })

    suspend fun release(caught: CaughtPokemon) = dao.deleteCaught(caught)

    private fun prettify(name: String) =
        name.split("-").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
}
