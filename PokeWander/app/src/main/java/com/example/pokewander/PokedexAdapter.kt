package com.example.pokewander

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pokewander.data.Species

/** All Pokémon by number; undiscovered ones are shown as black silhouettes. */
class PokedexAdapter : RecyclerView.Adapter<PokedexAdapter.ViewHolder>() {

    private var discovered: Map<Int, Species> = emptyMap()

    fun submit(species: List<Species>) {
        discovered = species.associateBy { it.id }
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageSprite: PixelImageView = view.findViewById(R.id.imageSprite)
        val textNumber: TextView = view.findViewById(R.id.textNumber)
        val textName: TextView = view.findViewById(R.id.textName)
    }

    override fun getItemCount() = GameRules.TOTAL_POKEMON

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_pokedex, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val id = position + 1
        val species = discovered[id]
        val context = holder.itemView.context

        holder.imageSprite.loadSprite(species?.spriteUrl ?: spriteUrl(id))
        if (species != null) {
            holder.imageSprite.clearColorFilter()
            holder.imageSprite.alpha = 1f
            holder.textName.text = species.name
        } else {
            holder.imageSprite.setColorFilter(Color.BLACK)
            holder.imageSprite.alpha = 0.25f
            holder.textName.text = context.getString(R.string.pokedex_unknown)
        }
        holder.textNumber.text = context.getString(R.string.pokedex_number, id)
    }

    private fun spriteUrl(id: Int) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
}
