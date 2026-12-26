package com.mewnest.pet.game

import org.junit.Assert.assertEquals
import org.junit.Test

class PetBondTest {

    @Test
    fun computesFriendshipLevelAndProgressWithoutPenalties() {
        assertEquals(1, PetBond.levelForPoints(0))
        assertEquals(0f, PetBond.progressInLevel(0), 0.001f)
        assertEquals(1, PetBond.levelForPoints(24))
        assertEquals(2, PetBond.levelForPoints(25))
        assertEquals(0.2f, PetBond.progressInLevel(30), 0.001f)
        assertEquals(1, PetBond.levelForPoints(-5))
    }

    @Test
    fun awardPointsNeverDecreasesTotal() {
        val afterFeed = PetBond.awardPoints(10, PetBond.FEED_POINTS)
        assertEquals(14, afterFeed)
        assertEquals(14, PetBond.awardPoints(afterFeed, -9))
    }
}
