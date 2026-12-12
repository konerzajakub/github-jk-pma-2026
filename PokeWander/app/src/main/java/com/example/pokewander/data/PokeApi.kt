package com.example.pokewander.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApi {

    @GET("pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): PokemonResponse

    @GET("pokemon-species/{id}")
    suspend fun getPokemonSpecies(@Path("id") id: Int): SpeciesResponse
}

// One Retrofit client for the whole app
object PokeApiClient {
    val api: PokeApi = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PokeApi::class.java)
}

data class PokemonResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    @SerializedName("base_experience") val baseExperience: Int?,
    val types: List<TypeSlot>,
    val stats: List<StatSlot>,
    val abilities: List<AbilitySlot>,
    val sprites: Sprites,
    val cries: Cries?
)

data class StatSlot(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NamedResource
)

data class AbilitySlot(
    val ability: NamedResource,
    @SerializedName("is_hidden") val isHidden: Boolean
)

data class Cries(val latest: String?)

data class SpeciesResponse(
    val genera: List<Genus>,
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorText>,
    val habitat: NamedResource?,
    val generation: NamedResource,
    @SerializedName("capture_rate") val captureRate: Int,
    @SerializedName("is_legendary") val isLegendary: Boolean,
    @SerializedName("is_mythical") val isMythical: Boolean
)

data class Genus(val genus: String, val language: NamedResource)

data class FlavorText(
    @SerializedName("flavor_text") val flavorText: String,
    val language: NamedResource
)

data class TypeSlot(val type: NamedResource)

data class NamedResource(val name: String)

data class Sprites(
    @SerializedName("front_default") val frontDefault: String?,
    val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: Artwork?
)

data class Artwork(
    @SerializedName("front_default") val frontDefault: String?
)
