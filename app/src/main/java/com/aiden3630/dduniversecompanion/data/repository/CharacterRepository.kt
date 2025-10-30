package com.aiden3630.dduniversecompanion.data.repository

import com.aiden3630.dduniversecompanion.data.local.CharacterDao
import com.aiden3630.dduniversecompanion.data.local.CreatureDao
import com.aiden3630.dduniversecompanion.data.local.SpellDao
import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.model.Spell
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.network.RetrofitInstance
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterFeatCrossRef
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterWithFeats
import kotlinx.coroutines.flow.Flow

class CharacterRepository(
    private val characterDao: CharacterDao,
    private val creatureDao: CreatureDao,
    private val spellDao: SpellDao // Добавляем DAO для заклинаний
) {

    // --- Секция Персонажей ---
    val allCharacters: Flow<List<PlayerCharacter>> = characterDao.getAllCharacters()
    suspend fun insert(character: PlayerCharacter): Long {
        return characterDao.insertCharacter(character)
    }
    suspend fun update(character: PlayerCharacter) { characterDao.updateCharacter(character) }
    fun getCharacterById(id: Long): Flow<PlayerCharacter> = characterDao.getCharacterById(id)
    // --- Секция Существ ---
    val allCachedCreatures: Flow<List<Creature>> = creatureDao.getAllCreatures()
    suspend fun findCreature(creatureIndex: String): Creature? {
        var creature = creatureDao.getCreatureByName(creatureIndex)
        if (creature == null) {
            try {
                val creatureFromApi = RetrofitInstance.api.getCreature(creatureIndex)
                creatureDao.insertCreature(creatureFromApi)
                creature = creatureFromApi
            } catch (e: Exception) { return null }
        }
        return creature
    }
    val allCachedSpells: Flow<List<Spell>> = spellDao.getAllSpells()

    suspend fun findSpell(spellIndex: String): Spell? {
        var spell = spellDao.getSpellByName(spellIndex)
        if (spell == null) {
            try {
                val spellFromApi = RetrofitInstance.api.getSpell(spellIndex)
                spellDao.insertSpell(spellFromApi)
                spell = spellFromApi
            } catch (e: Exception) { return null }
        }
        return spell
    }
    fun getCharacterWithFeats(characterId: Long): Flow<PlayerCharacterWithFeats> {
        return characterDao.getCharacterWithFeats(characterId)
    }

    /**
     * Добавляет черту персонажу.
     */
    suspend fun addFeatToCharacter(characterId: Long, featIndex: String) {
        val join = PlayerCharacterFeatCrossRef(characterId = characterId, featIndex = featIndex)
        characterDao.addFeatToCharacter(join)
    }

    /**
     * Удаляет черту у персонажа.
     */
    suspend fun removeFeatFromCharacter(characterId: Long, featIndex: String) {
        val join = PlayerCharacterFeatCrossRef(characterId = characterId, featIndex = featIndex)
        characterDao.removeFeatFromCharacter(join)
    }
    suspend fun delete(character: PlayerCharacter) {
        characterDao.delete(character)
    }
}