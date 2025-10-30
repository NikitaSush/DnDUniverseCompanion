package com.aiden3630.dduniversecompanion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aiden3630.dduniversecompanion.data.model.Spell
import kotlinx.coroutines.flow.Flow

@Dao
interface SpellDao {
    @Query("SELECT * FROM spells_cache ORDER BY name ASC")
    fun getAllSpells(): Flow<List<Spell>>

    @Query("SELECT * FROM spells_cache WHERE name = :name")
    suspend fun getSpellByName(name: String): Spell?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpell(spell: Spell)
}