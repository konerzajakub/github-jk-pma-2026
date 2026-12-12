package com.example.pokewander

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pokewander.data.CaughtWithSpecies
import com.example.pokewander.databinding.ItemCaughtBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CaughtAdapter(
    private val onClick: (CaughtWithSpecies) -> Unit
) : RecyclerView.Adapter<CaughtAdapter.CaughtViewHolder>() {

    private var items: List<CaughtWithSpecies> = emptyList()

    class CaughtViewHolder(val binding: ItemCaughtBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CaughtViewHolder {
        val binding = ItemCaughtBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CaughtViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CaughtViewHolder, position: Int) {
        val item = items[position]
        val species = item.species

        val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            .format(Date(item.caught.caughtAt))

        holder.binding.imageSprite.loadSprite(species.spriteUrl)
        holder.binding.textName.text = item.displayName()
        holder.binding.textSpecies.text = holder.itemView.context.getString(
            R.string.caught_species, species.id, species.name, date
        )
        TypeChips.show(holder.binding.textType1, holder.binding.textType2, species.types, false)

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<CaughtWithSpecies>) {
        items = newItems
        notifyDataSetChanged()
    }
}
