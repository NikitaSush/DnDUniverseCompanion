package com.aiden3630.dduniversecompanion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
// Убедитесь, что импортируете FeatEntity из правильного места, когда создадите его
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeatDao {
    /**
     * Вставляет список черт в базу данных. Если черта уже существует, она будет заменена.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(feats: List<FeatEntity>)

    /**
     * Возвращает Flow со списком всех черт из базы данных, отсортированных по имени.
     */
    @Query("SELECT * FROM feats ORDER BY name ASC")
    fun getAllFeats(): Flow<List<FeatEntity>>

    /**
     * Возвращает количество черт в базе данных. Используется для проверки, нужно ли их загружать.
     */
    @Query("SELECT COUNT(*) FROM feats")
    suspend fun getFeatsCount(): Int
}