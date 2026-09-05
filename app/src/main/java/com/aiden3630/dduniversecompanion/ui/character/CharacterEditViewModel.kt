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

    val allFeats: LiveData<List<FeatEntity>> = featRepository.allFeats.asLiveData()
    private val _selectedFeats = MutableLiveData<List<FeatEntity>>(emptyList())
    val selectedFeats: LiveData<List<FeatEntity>> get() = _selectedFeats
    private val _characterData = MutableLiveData<PlayerCharacter?>()
    val characterData: LiveData<PlayerCharacter?> get() = _characterData
    private val _saveState = MutableLiveData<SaveState>(SaveState.Idle)
    val saveState: LiveData<SaveState> get() = _saveState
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
            _characterData.value = characterWithFeats?.character
            _selectedFeats.value = characterWithFeats?.feats.orEmpty()
            initialFeats = characterWithFeats?.feats.orEmpty()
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

    fun saveCharacter(character: PlayerCharacter) {
        if (_saveState.value == SaveState.Saving) return

        viewModelScope.launch {
            _saveState.value = SaveState.Saving
            try {
                val savedCharacterId = if (character.id == 0L) {
                    characterRepository.insert(character)
                } else {
                    characterRepository.update(character)
                    character.id
                }
                updateCharacterFeats(savedCharacterId)
                initialFeats = selectedFeats.value.orEmpty()
                _saveState.value = SaveState.Success(character.name)
            } catch (_: Exception) {
                _saveState.value = SaveState.Error
            }
        }
    }

    fun onSaveResultHandled() {
        _saveState.value = SaveState.Idle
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

sealed interface SaveState {
    data object Idle : SaveState
    data object Saving : SaveState
    data class Success(val characterName: String) : SaveState
    data object Error : SaveState
}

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
