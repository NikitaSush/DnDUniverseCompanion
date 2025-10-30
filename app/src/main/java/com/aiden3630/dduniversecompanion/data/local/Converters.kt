package com.aiden3630.dduniversecompanion.data.local

import androidx.room.TypeConverter
import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.model.Spell
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    // --- Конвертеры для Creature ---
    @TypeConverter fun fromArmorList(list: List<Creature.ArmorClassItem>): String = Json.encodeToString(list)
    @TypeConverter fun toArmorList(string: String): List<Creature.ArmorClassItem> = Json.decodeFromString(string)
    @TypeConverter fun fromSpeed(speed: Creature.Speed): String = Json.encodeToString(speed)
    @TypeConverter fun toSpeed(string: String): Creature.Speed = Json.decodeFromString(string)
    @TypeConverter fun fromSenses(senses: Creature.Senses?): String? = senses?.let { Json.encodeToString(it) }
    @TypeConverter fun toSenses(string: String?): Creature.Senses? = string?.let { Json.decodeFromString(it) }

    // --- НОВЫЕ КОНВЕРТЕРЫ ДЛЯ SPELL ---
    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.joinToString(separator = "|||") // Используем редкий разделитель
    }

    @TypeConverter
    fun toStringList(string: String?): List<String>? {
        return string?.split("|||")
    }

    @TypeConverter
    fun fromSchool(school: Spell.School): String {
        return school.name
    }

    @TypeConverter
    fun toSchool(schoolName: String): Spell.School {
        return Spell.School(schoolName)
    }
}