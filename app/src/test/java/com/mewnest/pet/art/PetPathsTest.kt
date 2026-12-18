package com.mewnest.pet.art

import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PetPathsTest {

    @Test
    fun allPartsHaveUniqueIds() {
        val ids = PetPartCatalog.allParts.map { it.id }
        assertEquals(ids.distinct().size, ids.size)
        assertEquals(42, ids.size)
    }

    @Test
    fun allPathStringsParseAndStayInsideViewBox() {
        PetPartCatalog.allParts.forEach { part ->
            assertTrue("Part ${part.id} has no draw specs", part.drawSpecs.isNotEmpty())
            part.drawSpecs.forEach { spec ->
                val nodes = PathParser().parsePathString(spec.pathData).toNodes()
                assertFalse("Part ${part.id} parsed to empty nodes", nodes.isEmpty())

                nodes.forEach { node ->
                    node.coordinatePoints().forEach { (x, y) ->
                        assertTrue(
                            "Part ${part.id} has point ($x, $y) outside 0..${PetPaths.VIEWBOX_SIZE}",
                            x in 0f..PetPaths.VIEWBOX_SIZE && y in 0f..PetPaths.VIEWBOX_SIZE
                        )
                    }
                }
            }
        }
    }

    private fun PathNode.coordinatePoints(): List<Pair<Float, Float>> = when (this) {
        is PathNode.MoveTo -> listOf(x to y)
        is PathNode.LineTo -> listOf(x to y)
        is PathNode.CurveTo -> listOf(x1 to y1, x2 to y2, x3 to y3)
        is PathNode.QuadTo -> listOf(x1 to y1, x2 to y2)
        is PathNode.ArcTo -> listOf(arcStartX to arcStartY)
        else -> emptyList()
    }
}
