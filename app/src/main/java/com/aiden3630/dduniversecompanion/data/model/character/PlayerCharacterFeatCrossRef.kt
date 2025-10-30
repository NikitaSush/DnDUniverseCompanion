
package com.aiden3630.dduniversecompanion.data.model.character

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index // <-- НОВЫЙ ИМПОРТ
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity

@Entity(
    tableName = "character_feat_cross_ref",
    primaryKeys = ["characterId", "featIndex"],
    // 👇👇👇 ДОБАВЛЕН ЭТОТ БЛОК ДЛЯ ИСПРАВЛЕНИЯ ПРЕДУПРЕЖДЕНИЯ 👇👇👇
    indices = [
        Index(value = ["characterId"]),
        Index(value = ["featIndex"])
    ],
    // 👆👆👆 КОНЕЦ БЛОКА 👆👆👆
    foreignKeys = [
        ForeignKey(
            entity = PlayerCharacter::class,
            parentColumns = ["id"],
            childColumns = ["characterId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FeatEntity::class,
            parentColumns = ["index"],
            childColumns = ["featIndex"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlayerCharacterFeatCrossRef(
    val characterId: Long,
    val featIndex: String
)