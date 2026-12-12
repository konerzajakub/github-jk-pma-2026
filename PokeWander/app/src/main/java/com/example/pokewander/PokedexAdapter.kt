package com.example.pokewander

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pokewander.data.Species
import com.example.pokewander.databinding.ItemPokedexBinding

// All 151 Pokémon by number; the ones not caught yet are black silhouettes
class PokedexAdapter : RecyclerView.Adapter<PokedexAdapter.PokedexViewHolder>() {

    // Discovered species by their number
    private val discovered = mutableMapOf<Int, Species>()

    class PokedexViewHolder(val binding: ItemPokedexBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokedexViewHolder {
        val binding = ItemPokedexBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PokedexViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PokedexViewHolder, position: Int) {
        val id = position + 1
        val species = discovered[id]
        val context = holder.itemView.context

        holder.binding.textNumber.text = context.getString(R.string.pokedex_number, id)

        if (species != null) {
            holder.binding.imageSprite.loadSprite(species.spriteUrl)
            holder.binding.imageSprite.clearColorFilter()
            holder.binding.imageSprite.alpha = 1f
            holder.binding.textName.text = species.name
        } else {
            holder.binding.imageSprite.loadSprite(spriteUrl(id))
            holder.binding.imageSprite.setColorFilter(Color.BLACK)
            holder.binding.imageSprite.alpha = 0.25f
            holder.binding.textName.text = context.getString(R.string.pokedex_unknown)
        }
    }

    override fun getItemCount(): Int = GameRules.TOTAL_POKEMON

    fun submitList(list: List<Species>) {
        discovered.clear()
        for (species in list) {
            discovered[species.id] = species
        }
        notifyDataSetChanged()
    }

    private fun spriteUrl(id: Int): String {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
    }
}
