package com.aiden3630.dduniversecompanion.ui.character

import android.app.Application
import androidx.lifecycle.*
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import kotlinx.coroutines.launch
import kotlin.random.Random
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import androidx.lifecycle.map
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterWithFeats

class CharacterSheetViewModel(application: Application, characterId: Long) : AndroidViewModel(application) {

    private val repository: CharacterRepository
    private val characterWithFeats: LiveData<PlayerCharacterWithFeats?>
    val character: LiveData<PlayerCharacter?>
    val feats: LiveData<List<FeatEntity>>
    private val database = AppDatabase.getDatabase(application)

    init {
        repository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())

        characterWithFeats = repository.getCharacterWithFeats(characterId).asLiveData()
        character = characterWithFeats.map { it?.character }
        feats = characterWithFeats.map { it?.feats ?: emptyList() }
    }

    fun onHpChanged(change: Int) {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch
            val newHp = (currentCharacter.currentHp + change).coerceIn(0, currentCharacter.maxHp)
            if (newHp == currentCharacter.currentHp) return@launch
            val updatedCharacter = currentCharacter.copy(currentHp = newHp)
            repository.update(updatedCharacter)
        }
    }
    fun onShortRest(diceToSpend: Int) {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch

            if (currentCharacter.currentHp >= currentCharacter.maxHp) return@launch
            if (diceToSpend <= 0 || diceToSpend > currentCharacter.availableHitDice) return@launch

            val hitDieType = GameRules.classHitDice[currentCharacter.className] ?: 6
            val conModifier = GameRules.abilityModifier(currentCharacter.constitution)
            var totalHealed = 0

            repeat(diceToSpend) {
                val roll = Random.nextInt(1, hitDieType + 1)
                totalHealed += (roll + conModifier).coerceAtLeast(0)
            }

            val newHp = minOf(currentCharacter.maxHp, currentCharacter.currentHp + totalHealed)
            val newAvailableHitDice = currentCharacter.availableHitDice - diceToSpend

            val updatedCharacter = currentCharacter.copy(
                currentHp = newHp,
                availableHitDice = newAvailableHitDice
            )
            repository.update(updatedCharacter)
        }
    }
    fun onLongRest() {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch

            val diceToRegain = maxOf(1, currentCharacter.level / 2)
            val newAvailableHitDice = minOf(currentCharacter.level, currentCharacter.availableHitDice + diceToRegain)

            val restedCharacter = currentCharacter.copy(
                currentHp = currentCharacter.maxHp,
                availableHitDice = newAvailableHitDice
            )
            repository.update(restedCharacter)
        }
    }
    fun onDeleteCharacter() {
        viewModelScope.launch {
            character.value?.let {
                repository.delete(it)
            }
        }
    }
    fun onLevelUp() {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch

            if (currentCharacter.level >= GameRules.MAX_LEVEL) return@launch
            val newLevel = currentCharacter.level + 1
            val hitDieType = GameRules.classHitDice[currentCharacter.className] ?: 6
            val conModifier = GameRules.abilityModifier(currentCharacter.constitution)
            val hpIncrease = Random.nextInt(1, hitDieType + 1) + conModifier
            val finalHpIncrease = hpIncrease.coerceAtLeast(1)
            val newMaxHp = currentCharacter.maxHp + finalHpIncrease
            val newAvailableHitDice = minOf(newLevel, currentCharacter.availableHitDice + 1)
            val leveledUpCharacter = currentCharacter.copy(
                level = newLevel,
                maxHp = newMaxHp,
                currentHp = currentCharacter.currentHp + finalHpIncrease,
                availableHitDice = newAvailableHitDice
            )
            repository.update(leveledUpCharacter)
        }
    }
}

// Фабрика, которая позволяет нам передать ID персонажа в ViewModel при ее создании
class CharacterSheetViewModelFactory(
    private val application: Application,
    private val characterId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharacterSheetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharacterSheetViewModel(application, characterId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
