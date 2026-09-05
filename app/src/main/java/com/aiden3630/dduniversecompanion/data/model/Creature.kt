package com.aiden3630.dduniversecompanion.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
@Entity(tableName = "creatures_cache")
data class Creature(
    @PrimaryKey
    val name: String,

    @SerialName("size")
    val size: String,

    @SerialName("type")
    val type: String,

    @SerialName("armor_class")
    val armorClass: List<ArmorClassItem>,

    @SerialName("hit_points")
    val hitPoints: Int,

    val speed: Speed,

    @SerialName("strength")
    val strength: Int,

    @SerialName("dexterity")
    val dexterity: Int,

    @SerialName("constitution")
    val constitution: Int,

    @SerialName("intelligence")
    val intelligence: Int,

    @SerialName("wisdom")
    val wisdom: Int,

    @SerialName("charisma")
    val charisma: Int,

    @SerialName("challenge_rating")
    val challengeRating: Double,

    val languages: String? = "N/A",
    val senses: Senses? = null

) : Parcelable {

    fun getStrengthModifier(): String = getModifier(strength)
    fun getDexterityModifier(): String = getModifier(dexterity)
    fun getConstitutionModifier(): String = getModifier(constitution)
    fun getIntelligenceModifier(): String = getModifier(intelligence)
    fun getWisdomModifier(): String = getModifier(wisdom)
    fun getCharismaModifier(): String = getModifier(charisma)
    private fun getModifier(stat: Int): String {
        return GameRules.formatBonus(GameRules.abilityModifier(stat))
    }

    @Parcelize
   @Serializable
    data class ArmorClassItem(
        val type: String,
        val value: Int
    ) : Parcelable

    @Parcelize
    @Serializable
    data class Speed(
        val walk: String? = null
    ) : Parcelable

    @Parcelize
    @Serializable
    data class Senses(
        @SerialName("darkvision")
        val darkvision: String? = null,
        @SerialName("passive_perception")
        val passivePerception: Int
    ) : Parcelable
}
