package com.aiden3630.dduniversecompanion

import com.aiden3630.dduniversecompanion.data.rules.GameRules
import org.junit.Assert.assertEquals
import org.junit.Test

class GameRulesTest {

    @Test
    fun `ability modifier rounds negative halves down`() {
        assertEquals(-5, GameRules.abilityModifier(1))
        assertEquals(-1, GameRules.abilityModifier(9))
        assertEquals(0, GameRules.abilityModifier(10))
        assertEquals(0, GameRules.abilityModifier(11))
        assertEquals(5, GameRules.abilityModifier(20))
    }

    @Test
    fun `proficiency bonus follows level tiers`() {
        val expected = mapOf(1 to 2, 4 to 2, 5 to 3, 8 to 3, 9 to 4, 13 to 5, 17 to 6, 20 to 6)

        expected.forEach { (level, bonus) ->
            assertEquals("level $level", bonus, GameRules.getProficiencyBonus(level))
        }
    }

    @Test
    fun `proficiency bonus clamps values outside supported levels`() {
        assertEquals(2, GameRules.getProficiencyBonus(-10))
        assertEquals(6, GameRules.getProficiencyBonus(99))
    }

    @Test
    fun `bonus formatting always includes positive sign`() {
        assertEquals("+3", GameRules.formatBonus(3))
        assertEquals("+0", GameRules.formatBonus(0))
        assertEquals("-2", GameRules.formatBonus(-2))
    }
}
