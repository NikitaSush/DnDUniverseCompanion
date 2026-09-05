package com.aiden3630.dduniversecompanion.data.local

import androidx.room.*
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterFeatCrossRef
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterWithFeats
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.descriptors.PrimitiveKind

@Dao
interface CharacterDao {

    // Запрос на получение ВСЕХ персонажей.
    // Flow<> означает, что мы будем получать обновления автоматически, как только данные изменятся.
    @Query("SELECT * FROM player_characters ORDER BY name ASC")
    fun getAllCharacters(): Flow<List<PlayerCharacter>>

    // Вставка нового персонажа. OnConflictStrategy.REPLACE означает, что если персонаж с таким id уже есть, он будет заменен.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: PlayerCharacter): Long
    @Update
    suspend fun updateCharacter(character: PlayerCharacter)
    @Delete
    suspend fun delete(character: PlayerCharacter)
    @Query("SELECT * FROM player_characters WHERE id = :id")
    fun getCharacterById(id: Long): Flow<PlayerCharacter>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFeatToCharacter(join: PlayerCharacterFeatCrossRef)

    @Delete
    suspend fun removeFeatFromCharacter(join: PlayerCharacterFeatCrossRef)

    @Transaction
    @Query("SELECT * FROM player_characters WHERE id = :characterId")
    fun getCharacterWithFeats(characterId: Long): Flow<PlayerCharacterWithFeats?>
}
