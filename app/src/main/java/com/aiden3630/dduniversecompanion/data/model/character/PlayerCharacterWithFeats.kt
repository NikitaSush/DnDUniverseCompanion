// Файл: PlayerCharacterWithFeats.kt
// Статус: ИСПРАВЛЕНИЕ

package com.aiden3630.dduniversecompanion.data.model.character

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity

data class PlayerCharacterWithFeats(
    @Embedded
    val character: PlayerCharacter,

    // 👇👇👇 ВСЕ ИЗМЕНЕНИЯ ЗДЕСЬ 👇👇👇
    @Relation(
        parentColumn = "id", // Поле из PlayerCharacter (родитель)
        entityColumn = "index", // Поле из FeatEntity (связанная сущность)
        associateBy = Junction(
            value = PlayerCharacterFeatCrossRef::class,
            parentColumn = "characterId", // Поле из PlayerCharacterFeatCrossRef, указывающее на родителя
            entityColumn = "featIndex" // Поле из PlayerCharacterFeatCrossRef, указывающее на связанную сущность
        )
    )
    // 1. Заменили 'val' на 'var'
    // 2. Добавили '= emptyList()'
    var feats: List<FeatEntity> = emptyList()
    // 👆👆👆 КОНЕЦ ИЗМЕНЕНИЙ 👆👆👆
)