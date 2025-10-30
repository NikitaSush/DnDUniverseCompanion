package com.aiden3630.dduniversecompanion.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
@Entity(tableName = "spells_cache") // Имя таблицы для кэша заклинаний
data class Spell(
    @PrimaryKey
    val name: String, // Имя будет уникальным ключом

    @SerialName("desc")
    val description: List<String>,

    @SerialName("higher_level")
    val atHigherLevels: List<String>? = null,

    val range: String,
    val components: List<String>,
    val duration: String,
    @SerialName("casting_time")
    val castingTime: String,
    val level: Int,
    val school: School

) : Parcelable {
    @Parcelize
    @Serializable
    data class School(val name: String) : Parcelable
}