package com.mewnest.pet.art

import androidx.compose.ui.graphics.vector.PathParser
import org.junit.Assert.assertFalse
import org.junit.Test

class BackgroundPathsTest {

    @Test
    fun allBackgroundPathsParseCleanly() {
        val paths = listOf(
            BackgroundPaths.HILLS_BACK,
            BackgroundPaths.HILLS_FRONT,
            BackgroundPaths.DAY_SUN,
            BackgroundPaths.DAY_CLOUDS,
            BackgroundPaths.NIGHT_MOON,
            BackgroundPaths.NIGHT_STARS
        )
        paths.forEach { d ->
            val nodes = PathParser().parsePathString(d).toNodes()
            assertFalse("Background path parsed empty: $d", nodes.isEmpty())
        }
    }
}
