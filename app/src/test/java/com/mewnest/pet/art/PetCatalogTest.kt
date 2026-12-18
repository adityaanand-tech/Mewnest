package com.mewnest.pet.art

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PetCatalogTest {

    @Test
    fun catalogHasTenCatsAndTenDogsWithUniqueIds() {
        assertEquals(10, PetCatalog.cats.size)
        assertEquals(10, PetCatalog.dogs.size)
        assertEquals(20, PetCatalog.allPresets.size)

        val ids = PetCatalog.allPresets.map { it.id }
        assertEquals(20, ids.distinct().size)
        assertTrue(PetCatalog.cats.all { it.species == PetSpecies.CAT })
        assertTrue(PetCatalog.dogs.all { it.species == PetSpecies.DOG })
    }

    @Test
    fun lookupFallsBackCleanly() {
        assertEquals("dog_corgi", PetCatalog.byId("dog_corgi").id)
        assertEquals(PetCatalog.cats.first().id, PetCatalog.byId("unknown_id").id)
    }
}
