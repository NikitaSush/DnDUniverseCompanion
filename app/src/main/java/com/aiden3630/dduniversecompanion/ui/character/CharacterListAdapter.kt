package com.aiden3630.dduniversecompanion.ui.character

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter

class CharacterListAdapter(
    // ДОБАВЛЯЕМ ЛЯМБДУ: это "контракт", по которому адаптер будет сообщать о клике
    private val onItemClick: (PlayerCharacter) -> Unit
) : RecyclerView.Adapter<CharacterListAdapter.CharacterViewHolder>() {

    private var characters = emptyList<PlayerCharacter>()

    class CharacterViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.characterNameTextView)
        val levelTextView: TextView = view.findViewById(R.id.characterLevelTextView)

        // Привязываем данные к элементу и устанавливаем слушатель клика
        fun bind(character: PlayerCharacter, onItemClick: (PlayerCharacter) -> Unit) {
            nameTextView.text = character.name
            levelTextView.text = itemView.context.getString(R.string.character_level, character.level)
            itemView.setOnClickListener {
                onItemClick(character)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_character, parent, false)
        return CharacterViewHolder(view)
    }

    override fun onBindViewHolder(holder: CharacterViewHolder, position: Int) {
        val character = characters[position]
        // Передаем в ViewHolder не только персонажа, но и функцию для клика
        holder.bind(character, onItemClick)
    }

    override fun getItemCount() = characters.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newCharacters: List<PlayerCharacter>) {
        characters = newCharacters
        notifyDataSetChanged()
    }
}
