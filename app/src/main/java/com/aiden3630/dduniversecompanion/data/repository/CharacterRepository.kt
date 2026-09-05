package com.aiden3630.dduniversecompanion.data.repository

import com.aiden3630.dduniversecompanion.data.local.CharacterDao
import com.aiden3630.dduniversecompanion.data.local.CreatureDao
import com.aiden3630.dduniversecompanion.data.local.SpellDao
import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.model.Spell
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterFeatCrossRef
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterWithFeats
import com.aiden3630.dduniversecompanion.data.network.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class CharacterRepository(
    private val characterDao: CharacterDao,
    private val creatureDao: CreatureDao,
    private val spellDao: SpellDao
) {

    val allCharacters: Flow<List<PlayerCharacter>> = characterDao.getAllCharacters()
    val allCachedCreatures: Flow<List<Creature>> = creatureDao.getAllCreatures()
    val allCachedSpells: Flow<List<Spell>> = spellDao.getAllSpells()

    suspend fun insert(character: PlayerCharacter): Long = characterDao.insertCharacter(character)

    suspend fun update(character: PlayerCharacter) = characterDao.updateCharacter(character)

    suspend fun delete(character: PlayerCharacter) = characterDao.delete(character)

    fun getCharacterById(id: Long): Flow<PlayerCharacter> = characterDao.getCharacterById(id)

    fun getCharacterWithFeats(characterId: Long): Flow<PlayerCharacterWithFeats?> =
        characterDao.getCharacterWithFeats(characterId)

    suspend fun findCreature(creatureIndex: String): Result<Creature> {
        return try {
            val cached = creatureDao.getCreatureByIndex(creatureIndex)
            if (cached != null) {
                Result.success(cached)
            } else {
                val downloaded = RetrofitInstance.api.getCreature(creatureIndex)
                creatureDao.insertCreature(downloaded)
                Result.success(downloaded)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun findSpell(spellIndex: String): Result<Spell> {
        return try {
            val cached = spellDao.getSpellByIndex(spellIndex)
            if (cached != null) {
                Result.success(cached)
            } else {
                val downloaded = RetrofitInstance.api.getSpell(spellIndex)
                spellDao.insertSpell(downloaded)
                Result.success(downloaded)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun addFeatToCharacter(characterId: Long, featIndex: String) {
        characterDao.addFeatToCharacter(PlayerCharacterFeatCrossRef(characterId, featIndex))
    }

    suspend fun removeFeatFromCharacter(characterId: Long, featIndex: String) {
        characterDao.removeFeatFromCharacter(PlayerCharacterFeatCrossRef(characterId, featIndex))
    }
}
