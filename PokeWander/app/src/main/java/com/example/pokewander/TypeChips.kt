package com.example.pokewander

import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

/** Fills a horizontal LinearLayout with coloured chips for Pokémon types ("grass, poison"). */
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

    fun habitatName(habitat: String?): String? = habitat?.let { habitats[it] ?: it }

    /** Colour of the first type, used as the detail screen background. */
    fun primaryColor(types: String): Int =
        Color.parseColor(colors[types.substringBefore(",").trim()] ?: "#888888")

    /** [onColor]: white chips with coloured text, for a background that already has the type colour. */
    fun fill(container: LinearLayout, types: String, onColor: Boolean = false) {
        container.removeAllViews()
        val density = container.resources.displayMetrics.density
        types.split(", ").filter { it.isNotBlank() }.forEach { type ->
            val chip = TextView(container.context).apply {
                text = (czechNames[type] ?: type).uppercase()
                val typeColor = Color.parseColor(colors[type] ?: "#888888")
                setTextColor(if (onColor) typeColor else Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                letterSpacing = 0.05f
                setTypeface(typeface, Typeface.BOLD)
                setBackgroundResource(R.drawable.bg_type_chip)
                background.mutate().setTint(if (onColor) Color.WHITE else typeColor)
                setPadding((10 * density).toInt(), (3 * density).toInt(), (10 * density).toInt(), (3 * density).toInt())
            }
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = (6 * density).toInt() }
            container.addView(chip, params)
        }
    }
}
