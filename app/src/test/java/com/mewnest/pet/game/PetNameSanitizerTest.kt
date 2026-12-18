package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Test

class PetNameSanitizerTest {

    @Test
    fun stripsControlAndBidiCharactersAndBoundsLength() {
        val dirty = "\u202E  Mew\n\r\t  Nest \u200B  BuddyLongNameExtra  "
        val cleaned = PetNameSanitizer.sanitize(dirty, fallback = "Mew")
        assertEquals("Mew Nest BuddyLongNa", cleaned)
    }

    @Test
    fun fallsBackWhenOnlyBlockedOrBlankCharsProvided() {
        assertEquals("Meow", PetNameSanitizer.sanitize("\n\t\u202E\u2066   ", fallback = "Meow"))
    }
}
