package com.aiden3630.dduniversecompanion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aiden3630.dduniversecompanion.data.model.Creature
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatureDao {
    @Query("SELECT * FROM creatures_cache ORDER BY name ASC")
    fun getAllCreatures(): Flow<List<Creature>>

    @Query("SELECT * FROM creatures_cache WHERE name = :name")
    suspend fun getCreatureByName(name: String): Creature?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreature(creature: Creature)
}