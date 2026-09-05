package com.aiden3630.dduniversecompanion.ui.bestiary

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.util.DndLocalizer

class BestiaryAdapter(
    private val onItemClick: (Creature) -> Unit
) : RecyclerView.Adapter<BestiaryAdapter.CreatureViewHolder>() {

    private var creatures = emptyList<Creature>()

    class CreatureViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.creatureNameTextView)
        val typeTextView: TextView = view.findViewById(R.id.creatureTypeTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CreatureViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_creature, parent, false)
        return CreatureViewHolder(view)
    }

    override fun onBindViewHolder(holder: CreatureViewHolder, position: Int) {
        val creature = creatures[position]
        holder.nameTextView.text = creature.name
        holder.typeTextView.text = holder.itemView.context.getString(
            R.string.creature_size_and_type,
            DndLocalizer.translateSize(creature.size),
            DndLocalizer.translateCreatureType(creature.type)
        )
        holder.itemView.setOnClickListener {
            onItemClick(creature)
        }
    }

    override fun getItemCount() = creatures.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newCreatures: List<Creature>) {
        creatures = newCreatures
        notifyDataSetChanged() // Говорим RecyclerView, что данные изменились и нужно перерисоваться
    }
}
