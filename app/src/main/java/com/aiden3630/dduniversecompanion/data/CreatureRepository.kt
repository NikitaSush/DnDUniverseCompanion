package com.aiden3630.dduniversecompanion.data

import com.aiden3630.dduniversecompanion.data.model.Creature

object CreatureRepository {

    private val allCreatures = listOf(
        Creature(
            name = "Гоблин",
            size = "Маленький",
            type = "гуманоид (гоблиноид), нейтрально-злой",
            // ИСПРАВЛЕНИЕ: Теперь мы создаем список, как и требует новая модель
            armorClass = listOf(Creature.ArmorClassItem(type = "armor", value = 15)),
            hitPoints = 7,
            speed = Creature.Speed(walk = "30 футов"),
            strength = 8,
            dexterity = 14,
            constitution = 10,
            intelligence = 10,
            wisdom = 8,
            charisma = 8,
            challengeRating = 0.25,
            languages = "Общий, Гоблинский",
            senses = Creature.Senses(darkvision = "60 футов", passivePerception = 9)
        ),
        Creature(
            name = "Послушник",
            size = "Средний",
            type = "гуманоид (любая раса), любое мировоззрение",
            // ИСПРАВЛЕНИЕ: Теперь мы создаем список
            armorClass = listOf(Creature.ArmorClassItem(type = "armor", value = 10)),
            hitPoints = 9,
            speed = Creature.Speed(walk = "30 футов"),
            strength = 10,
            dexterity = 10,
            constitution = 10,
            intelligence = 10,
            wisdom = 14,
            charisma = 11,
            challengeRating = 0.25,
            languages = "Один любой язык (обычно Общий)",
            senses = Creature.Senses(passivePerception = 12)
        ),
        Creature(
            name = "Совомедведь",
            size = "Большой",
            type = "монстр, без мировоззрения",
            // ИСПРАВЛЕНИЕ: Теперь мы создаем список
            armorClass = listOf(Creature.ArmorClassItem(type = "natural", value = 13)),
            hitPoints = 59,
            speed = Creature.Speed(walk = "40 футов"),
            strength = 20,
            dexterity = 12,
            constitution = 17,
            intelligence = 3,
            wisdom = 12,
            charisma = 7,
            challengeRating = 3.0,
            languages = "—",
            senses = Creature.Senses(darkvision = "60 футов", passivePerception = 13)
        )
    )

    fun getAllCreatures(): List<Creature> {
        return allCreatures
    }
}