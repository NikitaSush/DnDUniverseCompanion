package com.aiden3630.dduniversecompanion.data.model.character

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.aiden3630.dduniversecompanion.data.local.StringListConverter
import kotlinx.parcelize.Parcelize


@Parcelize
@Entity(tableName = "player_characters") // Указываем имя таблицы в базе данных
@TypeConverters(StringListConverter::class)
data class PlayerCharacter(
    @PrimaryKey(autoGenerate = true) // Говорим Room, что это уникальный ключ и его нужно генерировать автоматически
    val id: Long = 0, // Устанавливаем значение по умолчанию, чтобы Room мог создавать объекты

    val name: String,
    val level: Int,

    val raceName: String,
    val className: String,

    val subclassName: String = "",

    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int,
    val maxHp: Int,
    val currentHp: Int,
    val armorClass: Int,
    val speed: Int,
    val availableHitDice: Int,
    val inventory: List<String> = emptyList(),

    val skillProficiencies: List<String> = emptyList()
) : Parcelable