package com.example.pokewander.data

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

@Entity(tableName = "species")
data class Species(
    @PrimaryKey val id: Int,
    val name: String,
    val types: String,
    val spriteUrl: String?,
    val artworkUrl: String?,
    val cryUrl: String?,
    val height: Int,
    val weight: Int,
    val baseExperience: Int?,
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val specialAttack: Int,
    val specialDefense: Int,
    val speed: Int,
    val abilities: String,
    val discovered: Boolean = false
)

/** Extra data from /pokemon-species, downloaded only when the detail screen is opened. */
@Entity(tableName = "species_info")
data class SpeciesInfo(
    @PrimaryKey val speciesId: Int,
    val genus: String?,
    val description: String?,
    val habitat: String?,
    val generation: String,
    val captureRate: Int,
    val isLegendary: Boolean,
    val isMythical: Boolean
)

@Entity(
    tableName = "caught_pokemon",
    foreignKeys = [ForeignKey(
        entity = Species::class,
        parentColumns = ["id"],
        childColumns = ["speciesId"]
    )],
    indices = [Index("speciesId")]
)
data class CaughtPokemon(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val speciesId: Int,
    val nickname: String? = null,
    val caughtAt: Long
)

@Entity(tableName = "player")
data class Player(
    @PrimaryKey val id: Int = 1,
    val pokeballs: Int
)

data class CaughtWithSpecies(
    @Embedded val caught: CaughtPokemon,
    @Relation(parentColumns = ["speciesId"], entityColumns = ["id"])
    val species: Species
) {
    // Nickname if the player gave one, otherwise the species name
    fun displayName(): String {
        if (caught.nickname != null) {
            return caught.nickname
        }
        return species.name
    }
}
