package com.aiden3630.dduniversecompanion.data

import com.aiden3630.dduniversecompanion.data.model.Spell

object SpellRepository {

    private val allSpells = listOf(
        Spell(
            name = "Волшебная стрела",
            description = listOf("Вы создаёте три светящиеся магические стрелы..."),
            atHigherLevels = listOf("Если вы накладываете это заклинание..."),
            range = "120 футов",
            components = listOf("V", "S"),
            duration = "Мгновенная",
            castingTime = "1 действие",
            level = 1,
            school = Spell.School(name = "Evocation")
        ),
        Spell(
            name = "Огненный шар",
            description = listOf("Яркий луч вылетает из вашего указательного пальца..."),
            atHigherLevels = listOf("Если вы накладываете это заклинание..."),
            range = "150 футов",
            components = listOf("V", "S", "M"),
            duration = "Мгновенная",
            castingTime = "1 действие",
            level = 3,
            school = Spell.School(name = "Evocation")
        )
    )

    fun getAllSpells(): List<Spell> {
        return allSpells
    }
}