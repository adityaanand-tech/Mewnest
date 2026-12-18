package com.mewnest.pet.art

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser

/**
 * Pre-parsed Compose [Path] and [Stroke] cache so Canvas rendering allocates zero objects per frame.
 */
class PetPathCache {
    private val paths: Map<String, Path> = buildMap {
        val parser = PathParser()
        PetPartCatalog.allParts.forEach { part ->
            part.drawSpecs.forEach { spec ->
                putIfAbsent(spec.pathData, parser.parsePathString(spec.pathData).toPath())
            }
        }
    }

    private val strokes: Map<Float, Stroke> = buildMap {
        listOf(
            PetPaths.OUTLINE_WIDTH,
            PetPaths.LIMB_OUTLINE_WIDTH,
            PetPaths.DETAIL_STROKE_WIDTH,
            PetPaths.EFFECT_STROKE_WIDTH,
            3.8f,
            3.6f,
            3f,
            2.8f,
            2.2f
        ).forEach { width ->
            put(
                width,
                Stroke(
                    width = width,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }

    fun pathFor(pathData: String): Path? = paths[pathData]

    fun strokeFor(width: Float): Stroke =
        strokes[width] ?: Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
}

/**
 * Draws a [PetPartSpec] inside an already-scaled 200x200 viewBox transform.
 */
fun DrawScope.drawPetPart(
    part: PetPartSpec,
    palette: PetPalette,
    cache: PetPathCache,
    alpha: Float = 1f
) {
    part.drawSpecs.forEach { spec ->
        val path = cache.pathFor(spec.pathData) ?: return@forEach
        spec.fillColor(palette)?.let { fill ->
            drawPath(path = path, color = fill, alpha = alpha)
        }
        spec.strokeColor(palette)?.let { stroke ->
            drawPath(
                path = path,
                color = stroke,
                alpha = alpha,
                style = cache.strokeFor(spec.strokeWidth)
            )
        }
    }
}
