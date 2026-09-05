package com.aiden3630.dduniversecompanion

import com.aiden3630.dduniversecompanion.util.DndLocalizer
import org.junit.Assert.assertEquals
import org.junit.Test

class DndLocalizerTest {

    @Test
    fun `known Russian terms map to API indexes`() {
        assertEquals("goblin", DndLocalizer.translateSearchTerm("  Гоблин "))
        assertEquals("magic-missile", DndLocalizer.translateSearchTerm("Волшебная стрела"))
    }

    @Test
    fun `unknown English terms become API slugs`() {
        assertEquals("ancient-red-dragon", DndLocalizer.translateSearchTerm(" Ancient   Red Dragon "))
    }
}
