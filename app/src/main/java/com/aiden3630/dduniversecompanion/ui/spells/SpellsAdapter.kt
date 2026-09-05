package com.aiden3630.dduniversecompanion.ui.spells

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.model.Spell
import com.aiden3630.dduniversecompanion.util.DndLocalizer

class SpellsAdapter(
    private val onItemClick: (Spell) -> Unit
) : RecyclerView.Adapter<SpellsAdapter.SpellViewHolder>() {

    private var spells = emptyList<Spell>()

    class SpellViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.spellNameTextView)
        val levelAndSchoolTextView: TextView = view.findViewById(R.id.spellLevelAndSchoolTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpellViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_spell, parent, false)
        return SpellViewHolder(view)
    }

    override fun onBindViewHolder(holder: SpellViewHolder, position: Int) {
        val spell = spells[position]
        holder.nameTextView.text = spell.name

        val translatedSchool = DndLocalizer.translateSchool(spell.school.name)
        holder.levelAndSchoolTextView.text = holder.itemView.context.getString(
            R.string.spell_level_and_school,
            spell.level,
            translatedSchool
        )

        holder.itemView.setOnClickListener {
            onItemClick(spell)
        }
    }

    override fun getItemCount() = spells.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newSpells: List<Spell>) {
        spells = newSpells
        notifyDataSetChanged()
    }
}
