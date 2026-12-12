package com.example.pokewander

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pokewander.data.CaughtWithSpecies

class CaughtAdapter(
    private val onClick: (CaughtWithSpecies) -> Unit
) : ListAdapter<CaughtWithSpecies, CaughtAdapter.ViewHolder>(Diff) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageSprite: PixelImageView = view.findViewById(R.id.imageSprite)
        val textName: TextView = view.findViewById(R.id.textName)
        val textSpecies: TextView = view.findViewById(R.id.textSpecies)
        val containerTypes: LinearLayout = view.findViewById(R.id.containerTypes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_caught, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val date = Formats.date(item.caught.caughtAt)
        holder.imageSprite.loadSprite(item.species.spriteUrl)
        holder.textName.text = item.displayName
        holder.textSpecies.text = holder.itemView.context.getString(
            R.string.caught_species, item.species.id, item.species.name, date
        )
        TypeChips.fill(holder.containerTypes, item.species.types)
        holder.itemView.setOnClickListener { onClick(item) }
    }

    object Diff : DiffUtil.ItemCallback<CaughtWithSpecies>() {
        override fun areItemsTheSame(old: CaughtWithSpecies, new: CaughtWithSpecies) =
            old.caught.id == new.caught.id

        override fun areContentsTheSame(old: CaughtWithSpecies, new: CaughtWithSpecies) =
            old == new
    }
}
