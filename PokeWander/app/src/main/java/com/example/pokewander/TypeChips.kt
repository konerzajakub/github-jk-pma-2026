package com.example.pokewander

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.TextView

// Colours and Czech names of Pokémon types, shown as two coloured labels ("chips")
object TypeChips {

    private val colors = mapOf(
        "normal" to "#A8A77A", "fire" to "#EE8130", "water" to "#6390F0",
        "electric" to "#F7D02C", "grass" to "#7AC74C", "ice" to "#96D9D6",
        "fighting" to "#C22E28", "poison" to "#A33EA1", "ground" to "#E2BF65",
        "flying" to "#A98FF3", "psychic" to "#F95587", "bug" to "#A6B91A",
        "rock" to "#B6A136", "ghost" to "#735797", "dragon" to "#6F35FC",
        "dark" to "#705746", "steel" to "#B7B7CE", "fairy" to "#D685AD"
    )

    private val czechNames = mapOf(
        "normal" to "Normální", "fire" to "Ohnivý", "water" to "Vodní",
        "electric" to "Elektrický", "grass" to "Travní", "ice" to "Ledový",
        "fighting" to "Bojový", "poison" to "Jedovatý", "ground" to "Zemní",
        "flying" to "Létající", "psychic" to "Psychický", "bug" to "Hmyzí",
        "rock" to "Kamenný", "ghost" to "Duchový", "dragon" to "Dračí",
        "dark" to "Temný", "steel" to "Ocelový", "fairy" to "Vílí"
    )

    private val habitats = mapOf(
        "cave" to "Jeskyně", "forest" to "Les", "grassland" to "Louky",
        "mountain" to "Hory", "rare" to "Vzácné", "rough-terrain" to "Drsný terén",
        "sea" to "Moře", "urban" to "Město", "waters-edge" to "Pobřeží"
    )

    fun habitatName(habitat: String): String {
        return habitats[habitat] ?: habitat
    }

    fun typeColor(type: String): Int {
        return Color.parseColor(colors[type] ?: "#888888")
    }

    // Colour of the first type, used as the background of the detail screen
    fun primaryColor(types: String): Int {
        val first = types.split(", ")[0]
        return typeColor(first)
    }

    // A Pokémon has one or two types ("grass, poison"), so every layout has two chips.
    // onColor = white chip with coloured text, for the detail screen that is already coloured.
    fun show(chip1: TextView, chip2: TextView, types: String, onColor: Boolean) {
        val names = types.split(", ")
        showChip(chip1, names[0], onColor)
        if (names.size > 1) {
            showChip(chip2, names[1], onColor)
        } else {
            chip2.visibility = View.GONE
        }
    }

    fun hide(chip1: TextView, chip2: TextView) {
        chip1.visibility = View.GONE
        chip2.visibility = View.GONE
    }

    private fun showChip(chip: TextView, type: String, onColor: Boolean) {
        chip.text = (czechNames[type] ?: type).uppercase()
        if (onColor) {
            chip.setTextColor(typeColor(type))
            chip.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
        } else {
            chip.setTextColor(Color.WHITE)
            chip.backgroundTintList = ColorStateList.valueOf(typeColor(type))
        }
        chip.visibility = View.VISIBLE
    }
}
