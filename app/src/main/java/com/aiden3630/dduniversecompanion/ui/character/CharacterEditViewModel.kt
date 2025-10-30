package com.aiden3630.dduniversecompanion.ui.character

import androidx.lifecycle.*
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.data.repository.FeatRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CharacterEditViewModel(
    private val characterRepository: CharacterRepository,
    private val featRepository: FeatRepository,
    private val characterId: Long?
) : ViewModel() {

    // ... (свойства ViewModel без изменений) ...
    val allFeats: LiveData<List<FeatEntity>> = featRepository.allFeats.asLiveData()
    private val _selectedFeats = MutableLiveData<List<FeatEntity>>(emptyList())
    val selectedFeats: LiveData<List<FeatEntity>> get() = _selectedFeats
    private val _characterData = MutableLiveData<PlayerCharacter?>()
    val characterData: LiveData<PlayerCharacter?> get() = _characterData
    private var initialFeats: List<FeatEntity> = emptyList()


    init {
        viewModelScope.launch {
            featRepository.refreshFeatsIfNeeded()
        }
        characterId?.let {
            if (it > 0L) {
                loadCharacterForEdit(it)
            }
        }
    }

    private fun loadCharacterForEdit(id: Long) {
        viewModelScope.launch {
            val characterWithFeats = characterRepository.getCharacterWithFeats(id).first()
            _characterData.value = characterWithFeats.character
            _selectedFeats.value = characterWithFeats.feats
            initialFeats = characterWithFeats.feats
        }
    }

    fun addFeat(feat: FeatEntity) {
        val currentList = _selectedFeats.value?.toMutableList() ?: mutableListOf()
        if (!currentList.contains(feat)) {
            currentList.add(feat)
            _selectedFeats.value = currentList
        }
    }

    fun removeFeat(feat: FeatEntity) {
        val currentList = _selectedFeats.value?.toMutableList() ?: mutableListOf()
        currentList.remove(feat)
        _selectedFeats.value = currentList
    }

    // --- Метод сохранения ---
    fun saveCharacter(character: PlayerCharacter) {
        viewModelScope.launch {
            if (character.id == 0L) {
                // Теперь characterRepository.insert(character) вернет Long, и ошибка исчезнет
                val newId = characterRepository.insert(character)
                updateCharacterFeats(newId)
            } else {
                characterRepository.update(character)
                updateCharacterFeats(character.id)
            }
        }
    }

    private suspend fun updateCharacterFeats(charId: Long) {
        val finalList = selectedFeats.value ?: emptyList()
        val featsToAdd = finalList.filter { it !in initialFeats }
        for (feat in featsToAdd) {
            characterRepository.addFeatToCharacter(charId, feat.index)
        }
        val featsToRemove = initialFeats.filter { it !in finalList }
        for (feat in featsToRemove) {
            characterRepository.removeFeatFromCharacter(charId, feat.index)
        }
    }
}

// Фабрика без изменений
class CharacterEditViewModelFactory(
    private val characterRepository: CharacterRepository,
    private val featRepository: FeatRepository,
    private val characterId: Long?
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharacterEditViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharacterEditViewModel(characterRepository, featRepository, characterId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}