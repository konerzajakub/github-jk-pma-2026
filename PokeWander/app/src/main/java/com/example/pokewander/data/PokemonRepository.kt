package com.example.pokewander.data

import android.content.Context
import com.example.pokewander.GameRules

// The screens ask this class for data; it decides between the database and PokéAPI.
class PokemonRepository(context: Context) {

    private val dao = PokeWanderDatabaseInstance.getDatabase(context).pokemonDao()
    private val api = PokeApiClient.api

    val caught = dao.getAllCaught()
    val discovered = dao.getDiscovered()
    val pokeballs = dao.getPokeballsFlow()

    // On the first start the player gets a few Pokéballs
    suspend fun createPlayerIfMissing() {
        if (dao.getPokeballs() == null) {
            dao.insertPlayer(Player(pokeballs = GameRules.START_POKEBALLS))
        }
    }

    suspend fun getPokeballs(): Int {
        val count = dao.getPokeballs()
        if (count == null) {
            return 0
        }
        return count
    }

    // Species from the database, or downloaded from PokéAPI and saved
    suspend fun getSpecies(id: Int): Species {
        val saved = dao.getSpecies(id)
        if (saved != null) {
            return saved
        }

        val response = api.getPokemon(id)

        var hp = 0
        var attack = 0
        var defense = 0
        var specialAttack = 0
        var specialDefense = 0
        var speed = 0
        for (slot in response.stats) {
            when (slot.stat.name) {
                "hp" -> hp = slot.baseStat
                "attack" -> attack = slot.baseStat
                "defense" -> defense = slot.baseStat
                "special-attack" -> specialAttack = slot.baseStat
                "special-defense" -> specialDefense = slot.baseStat
                "speed" -> speed = slot.baseStat
            }
        }

        // "grass, poison"
        var types = ""
        for (slot in response.types) {
            if (types != "") {
                types += ", "
            }
            types += slot.type.name
        }

        // "Overgrow, Chlorophyll (hidden)"
        var abilities = ""
        for (slot in response.abilities) {
            if (abilities != "") {
                abilities += ", "
            }
            abilities += prettify(slot.ability.name)
            if (slot.isHidden) {
                abilities += " (hidden)"
            }
        }

        var artworkUrl: String? = null
        if (response.sprites.other != null && response.sprites.other.officialArtwork != null) {
            artworkUrl = response.sprites.other.officialArtwork.frontDefault
        }

        var cryUrl: String? = null
        if (response.cries != null) {
            cryUrl = response.cries.latest
        }

        val species = Species(
            id = response.id,
            name = capitalize(response.name),
            types = types,
            spriteUrl = response.sprites.frontDefault,
            artworkUrl = artworkUrl,
            cryUrl = cryUrl,
            height = response.height,
            weight = response.weight,
            baseExperience = response.baseExperience,
            hp = hp,
            attack = attack,
            defense = defense,
            specialAttack = specialAttack,
            specialDefense = specialDefense,
            speed = speed,
            abilities = abilities
        )
        dao.insertSpecies(species)
        return species
    }

    // Extra details for the detail screen, from the database or from PokéAPI
    suspend fun getSpeciesInfo(id: Int): SpeciesInfo {
        val saved = dao.getSpeciesInfo(id)
        if (saved != null) {
            return saved
        }

        val response = api.getPokemonSpecies(id)

        var genus: String? = null
        for (item in response.genera) {
            if (item.language.name == "en" && genus == null) {
                genus = item.genus
            }
        }

        // The newest English description is the last one in the list
        var description: String? = null
        for (item in response.flavorTextEntries) {
            if (item.language.name == "en") {
                description = item.flavorText.replace("\n", " ").replace("\u000c", " ")
            }
        }

        var habitat: String? = null
        if (response.habitat != null) {
            habitat = response.habitat.name
        }

        val info = SpeciesInfo(
            speciesId = id,
            genus = genus,
            description = description,
            habitat = habitat,
            // "generation-i" -> "I"
            generation = response.generation.name.replace("generation-", "").uppercase(),
            captureRate = response.captureRate,
            isLegendary = response.isLegendary,
            isMythical = response.isMythical
        )
        dao.insertSpeciesInfo(info)
        return info
    }

    fun getCaught(id: Long) = dao.getCaught(id)

    suspend fun isInventoryFull(): Boolean {
        return dao.countCaught() >= GameRules.INVENTORY_CAPACITY
    }

    suspend fun pickUpPokeballs() {
        dao.addPokeballs(GameRules.POKEBALLS_PER_DROP)
    }

    // Returns false when the player has no Pokéball left
    suspend fun usePokeball(): Boolean {
        if (getPokeballs() == 0) {
            return false
        }
        dao.removePokeball()
        return true
    }

    suspend fun catch(species: Species) {
        dao.insertCaught(CaughtPokemon(speciesId = species.id, caughtAt = System.currentTimeMillis()))
        dao.markDiscovered(species.id)
    }

    // An empty nickname means the original name again
    suspend fun rename(caught: CaughtPokemon, nickname: String) {
        val trimmed = nickname.trim()
        if (trimmed == "") {
            dao.rename(caught.id, null)
        } else {
            dao.rename(caught.id, trimmed)
        }
    }

    suspend fun release(caught: CaughtPokemon) {
        dao.deleteCaught(caught)
    }

    // "pikachu" -> "Pikachu"
    private fun capitalize(word: String): String {
        if (word == "") {
            return word
        }
        return word.substring(0, 1).uppercase() + word.substring(1)
    }

    // "solar-power" -> "Solar Power"
    private fun prettify(name: String): String {
        var result = ""
        for (part in name.split("-")) {
            if (result != "") {
                result += " "
            }
            result += capitalize(part)
        }
        return result
    }
}
