package com.aiden3630.dduniversecompanion.ui.character

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import kotlinx.coroutines.launch

class CharacterListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CharacterRepository
    val allCharacters: LiveData<List<PlayerCharacter>>

    init {
        val database = AppDatabase.getDatabase(application)
        // Передаем все три DAO
        repository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())
        allCharacters = repository.allCharacters.asLiveData()
    }

    fun insert(character: PlayerCharacter) = viewModelScope.launch {
        repository.insert(character)
    }

    fun update(character: PlayerCharacter) = viewModelScope.launch {
        repository.update(character)
    }
}