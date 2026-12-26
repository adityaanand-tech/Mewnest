package com.mewnest.pet.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import com.mewnest.pet.game.FoodType
import com.mewnest.pet.ui.theme.CocoaOutline
import com.mewnest.pet.ui.theme.CoralCheek
import com.mewnest.pet.ui.theme.PeachFur
import com.mewnest.pet.ui.theme.SunAccent

enum class CareIconType {
    FEED,
    BALL,
    CLEAN,
    SLEEP,
    WAKE,
    HUNGER,
    HAPPINESS,
    ENERGY,
    CLEANLINESS
}

private object PropVectorCache {
    private val normalizedStroke = Stroke(
        width = 0.065f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    private val thinNormalizedStroke = Stroke(
        width = 0.045f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    val unitOutlineStroke: Stroke get() = normalizedStroke
    val unitDetailStroke: Stroke get() = thinNormalizedStroke

    val kibbleBrown = Color(0xFFC26A38)
    val kibbleDark = Color(0xFF944922)
    val biscuitRim = Color(0xFFE6A74E)
    val salmonBelly = Color(0xFFFFDDD6)
    val spongeTop = Color(0xFFF39C6B)
    val soapSky = Color(0xFFBCE6FF)
    val starCream = Color(0xFFFFF5C2)

    val heartPath: Path = PathParser().parsePathString(
        "M 0.50 0.82 C 0.17 0.61 0.13 0.32 0.29 0.21 " +
            "C 0.39 0.15 0.48 0.23 0.50 0.31 " +
            "C 0.52 0.23 0.61 0.15 0.71 0.21 " +
            "C 0.87 0.32 0.83 0.61 0.50 0.82 Z"
    ).toPath()

    val miniHeartPath: Path = PathParser().parsePathString(
        "M 0.50 0.64 C 0.35 0.54 0.33 0.41 0.41 0.36 " +
            "C 0.45 0.33 0.49 0.37 0.50 0.40 " +
            "C 0.51 0.37 0.55 0.33 0.59 0.36 " +
            "C 0.67 0.41 0.65 0.54 0.50 0.64 Z"
    ).toPath()

    val fishBodyPath: Path = PathParser().parsePathString(
        "M 0.14 0.52 C 0.22 0.26 0.56 0.24 0.72 0.44 " +
            "L 0.88 0.30 C 0.90 0.44 0.90 0.60 0.88 0.74 " +
            "L 0.72 0.60 C 0.56 0.80 0.22 0.78 0.14 0.52 Z"
    ).toPath()

    val fishFinPath: Path = PathParser().parsePathString(
        "M 0.42 0.31 Q 0.52 0.16 0.60 0.33 Z"
    ).toPath()

    val fishBellyPath: Path = PathParser().parsePathString(
        "M 0.23 0.56 Q 0.45 0.72 0.63 0.58 Q 0.44 0.60 0.23 0.56 Z"
    ).toPath()

    val fishGillPath: Path = PathParser().parsePathString(
        "M 0.39 0.43 Q 0.44 0.52 0.39 0.61"
    ).toPath()

    val bowlBasePath: Path = PathParser().parsePathString(
        "M 0.12 0.52 L 0.88 0.52 L 0.82 0.80 C 0.80 0.86 0.74 0.88 0.50 0.88 " +
            "C 0.26 0.88 0.20 0.86 0.18 0.80 Z"
    ).toPath()

    val bowlRimPath: Path = PathParser().parsePathString(
        "M 0.10 0.49 Q 0.50 0.45 0.90 0.49 Q 0.90 0.56 0.50 0.56 Q 0.10 0.56 0.10 0.49 Z"
    ).toPath()

    val ballStripePath: Path = PathParser().parsePathString(
        "M 0.28 0.18 Q 0.50 0.50 0.28 0.82 M 0.72 0.18 Q 0.50 0.50 0.72 0.82"
    ).toPath()

    val moonPath: Path = PathParser().parsePathString(
        "M 0.62 0.16 C 0.28 0.18 0.20 0.53 0.34 0.73 " +
            "C 0.47 0.88 0.73 0.85 0.82 0.69 " +
            "C 0.59 0.73 0.45 0.58 0.47 0.39 " +
            "C 0.49 0.27 0.54 0.19 0.62 0.16 Z"
    ).toPath()

    val starSparklePath: Path = PathParser().parsePathString(
        "M 0.76 0.20 Q 0.76 0.30 0.86 0.30 Q 0.76 0.30 0.76 0.40 " +
            "Q 0.76 0.30 0.66 0.30 Q 0.76 0.30 0.76 0.20 Z " +
            "M 0.84 0.48 Q 0.84 0.54 0.90 0.54 Q 0.84 0.54 0.84 0.60 " +
            "Q 0.84 0.54 0.78 0.54 Q 0.84 0.54 0.84 0.48 Z"
    ).toPath()

    val boltPath: Path = PathParser().parsePathString(
        "M 0.57 0.13 L 0.27 0.54 L 0.47 0.54 L 0.41 0.87 L 0.73 0.44 L 0.52 0.44 Z"
    ).toPath()

    val cleanSparklePath: Path = PathParser().parsePathString(
        "M 0.24 0.18 Q 0.24 0.27 0.33 0.27 Q 0.24 0.27 0.24 0.36 " +
            "Q 0.24 0.27 0.15 0.27 Q 0.24 0.27 0.24 0.18 Z"
    ).toPath()
}

/**
 * Custom vector Canvas icons matching Mewnest's warm thick-outline kawaii aesthetic.
 */
@Composable
fun CareVectorIcon(
    type: CareIconType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val side = minOf(size.width, size.height)
        val topLeft = Offset((size.width - side) * 0.5f, (size.height - side) * 0.5f)

        when (type) {
            CareIconType.FEED, CareIconType.HUNGER -> {
                drawFoodIllustration(center = center, sizePx = side, food = FoodType.KIBBLE)
            }

            CareIconType.BALL -> {
                drawKawaiiBall(center = center, radiusPx = side * 0.39f)
            }

            CareIconType.CLEAN, CareIconType.CLEANLINESS -> {
                withTransform({
                    translate(left = topLeft.x, top = topLeft.y)
                    scale(scaleX = side, scaleY = side, pivot = Offset.Zero)
                }) {
                    drawPath(path = PropVectorCache.cleanSparklePath, color = SunAccent)
                    drawCircle(color = Color.White, radius = 0.22f, center = Offset(0.39f, 0.59f))
                    drawCircle(color = CocoaOutline, radius = 0.22f, center = Offset(0.39f, 0.59f), style = PropVectorCache.unitOutlineStroke)
                    drawCircle(color = Color.White, radius = 0.055f, center = Offset(0.32f, 0.52f))

                    drawCircle(color = PropVectorCache.soapSky, radius = 0.17f, center = Offset(0.68f, 0.36f))
                    drawCircle(color = CocoaOutline, radius = 0.17f, center = Offset(0.68f, 0.36f), style = PropVectorCache.unitOutlineStroke)
                    drawCircle(color = Color.White, radius = 0.045f, center = Offset(0.63f, 0.30f))

                    drawCircle(color = Color.White, radius = 0.11f, center = Offset(0.70f, 0.72f))
                    drawCircle(color = CocoaOutline, radius = 0.11f, center = Offset(0.70f, 0.72f), style = PropVectorCache.unitOutlineStroke)
                }
            }

            CareIconType.SLEEP -> {
                withTransform({
                    translate(left = topLeft.x, top = topLeft.y)
                    scale(scaleX = side, scaleY = side, pivot = Offset.Zero)
                }) {
                    drawPath(path = PropVectorCache.moonPath, color = SunAccent)
                    drawPath(path = PropVectorCache.moonPath, color = CocoaOutline, style = PropVectorCache.unitOutlineStroke)
                    drawPath(path = PropVectorCache.starSparklePath, color = PropVectorCache.starCream)
                }
            }

            CareIconType.WAKE -> {
                withTransform({
                    translate(left = topLeft.x, top = topLeft.y)
                    scale(scaleX = side, scaleY = side, pivot = Offset.Zero)
                }) {
                    val rayStroke = PropVectorCache.unitOutlineStroke
                    val rayOffsets = arrayOf(
                        Offset(0.50f, 0.12f) to Offset(0.50f, 0.21f),
                        Offset(0.50f, 0.79f) to Offset(0.50f, 0.88f),
                        Offset(0.12f, 0.50f) to Offset(0.21f, 0.50f),
                        Offset(0.79f, 0.50f) to Offset(0.88f, 0.50f),
                        Offset(0.23f, 0.23f) to Offset(0.30f, 0.30f),
                        Offset(0.70f, 0.70f) to Offset(0.77f, 0.77f),
                        Offset(0.77f, 0.23f) to Offset(0.70f, 0.30f),
                        Offset(0.30f, 0.70f) to Offset(0.23f, 0.77f)
                    )
                    rayOffsets.forEach { (start, end) ->
                        drawLine(color = SunAccent, start = start, end = end, strokeWidth = 0.08f, cap = StrokeCap.Round)
                    }
                    drawCircle(color = SunAccent, radius = 0.24f, center = Offset(0.50f, 0.50f))
                    drawCircle(color = CocoaOutline, radius = 0.24f, center = Offset(0.50f, 0.50f), style = rayStroke)
                    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 0.055f, center = Offset(0.42f, 0.42f))
                }
            }

            CareIconType.HAPPINESS -> {
                withTransform({
                    translate(left = topLeft.x, top = topLeft.y)
                    scale(scaleX = side, scaleY = side, pivot = Offset.Zero)
                }) {
                    drawPath(path = PropVectorCache.heartPath, color = CoralCheek)
                    drawPath(path = PropVectorCache.heartPath, color = CocoaOutline, style = PropVectorCache.unitOutlineStroke)
                    drawCircle(color = Color.White.copy(alpha = 0.75f), radius = 0.06f, center = Offset(0.33f, 0.34f))
                }
            }

            CareIconType.ENERGY -> {
                withTransform({
                    translate(left = topLeft.x, top = topLeft.y)
                    scale(scaleX = side, scaleY = side, pivot = Offset.Zero)
                }) {
                    drawPath(path = PropVectorCache.boltPath, color = SunAccent)
                    drawPath(path = PropVectorCache.boltPath, color = CocoaOutline, style = PropVectorCache.unitOutlineStroke)
                }
            }
        }
    }
}

/**
 * Illustrated kawaii vector icon for each [FoodType] shown in the food tray and while dragging.
 */
@Composable
fun FoodVectorIcon(
    food: FoodType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val side = minOf(size.width, size.height)
        drawFoodIllustration(center = center, sizePx = side, food = food, withShadow = false)
    }
}

/**
 * Draws an illustrated [FoodType] (heart biscuit treat, stacked kibble bowl, or salmon fish)
 * using zero per-frame allocations.
 */
fun DrawScope.drawFoodIllustration(
    center: Offset,
    sizePx: Float,
    food: FoodType,
    withShadow: Boolean = false
) {
    val left = center.x - sizePx * 0.5f
    val top = center.y - sizePx * 0.5f

    withTransform({
        translate(left = left, top = top)
        scale(scaleX = sizePx, scaleY = sizePx, pivot = Offset.Zero)
    }) {
        if (withShadow) {
            drawOval(
                color = CocoaOutline.copy(alpha = 0.16f),
                topLeft = Offset(0.16f, 0.78f),
                size = Size(0.68f, 0.16f)
            )
        }

        when (food) {
            FoodType.TREAT -> {
                // Baked golden heart cookie with coral-pink frosting swirl
                drawPath(path = PropVectorCache.heartPath, color = SunAccent)
                drawPath(
                    path = PropVectorCache.heartPath,
                    color = PropVectorCache.biscuitRim,
                    style = PropVectorCache.unitDetailStroke
                )
                drawPath(path = PropVectorCache.heartPath, color = CocoaOutline, style = PropVectorCache.unitOutlineStroke)
                drawPath(path = PropVectorCache.miniHeartPath, color = CoralCheek)
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 0.05f, center = Offset(0.34f, 0.34f))
            }

            FoodType.KIBBLE -> {
                // Crunchy toasted kibble puffs piled inside a cozy scalloped pet bowl
                drawCircle(color = PropVectorCache.kibbleBrown, radius = 0.11f, center = Offset(0.33f, 0.43f))
                drawCircle(color = CocoaOutline, radius = 0.11f, center = Offset(0.33f, 0.43f), style = PropVectorCache.unitDetailStroke)
                drawCircle(color = PropVectorCache.kibbleDark, radius = 0.11f, center = Offset(0.67f, 0.43f))
                drawCircle(color = CocoaOutline, radius = 0.11f, center = Offset(0.67f, 0.43f), style = PropVectorCache.unitDetailStroke)
                drawCircle(color = SunAccent, radius = 0.12f, center = Offset(0.50f, 0.35f))
                drawCircle(color = CocoaOutline, radius = 0.12f, center = Offset(0.50f, 0.35f), style = PropVectorCache.unitDetailStroke)
                drawCircle(color = PropVectorCache.kibbleBrown, radius = 0.10f, center = Offset(0.45f, 0.47f))
                drawCircle(color = PropVectorCache.kibbleDark, radius = 0.10f, center = Offset(0.57f, 0.47f))

                drawPath(path = PropVectorCache.bowlBasePath, color = PeachFur)
                drawPath(path = PropVectorCache.bowlBasePath, color = CocoaOutline, style = PropVectorCache.unitOutlineStroke)
                drawPath(path = PropVectorCache.bowlRimPath, color = Color(0xFFFFE5CA))
                drawPath(path = PropVectorCache.bowlRimPath, color = CocoaOutline, style = PropVectorCache.unitDetailStroke)
                // Little cream heart emblem on front of bowl
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 0.065f, center = Offset(0.50f, 0.70f))
                drawCircle(color = CoralCheek, radius = 0.042f, center = Offset(0.50f, 0.70f))
            }

            FoodType.FISH -> {
                // Cute salmon-coral fish with dorsal fin, cream belly, eye & shine dot
                drawPath(path = PropVectorCache.fishFinPath, color = SunAccent)
                drawPath(path = PropVectorCache.fishFinPath, color = CocoaOutline, style = PropVectorCache.unitDetailStroke)

                drawPath(path = PropVectorCache.fishBodyPath, color = CoralCheek)
                drawPath(path = PropVectorCache.fishBellyPath, color = PropVectorCache.salmonBelly)
                drawPath(path = PropVectorCache.fishBodyPath, color = CocoaOutline, style = PropVectorCache.unitOutlineStroke)
                drawPath(path = PropVectorCache.fishGillPath, color = CocoaOutline, style = PropVectorCache.unitDetailStroke)

                drawCircle(color = CocoaOutline, radius = 0.055f, center = Offset(0.28f, 0.46f))
                drawCircle(color = Color.White, radius = 0.02f, center = Offset(0.265f, 0.445f))
                drawCircle(color = Color.White.copy(alpha = 0.65f), radius = 0.035f, center = Offset(0.50f, 0.39f))
            }
        }
    }
}

/**
 * Draws a kawaii striped toy ball with specular highlight and optional ground shadow.
 */
fun DrawScope.drawKawaiiBall(
    center: Offset,
    radiusPx: Float,
    withShadow: Boolean = false
) {
    val sizePx = radiusPx * 2f
    val left = center.x - radiusPx
    val top = center.y - radiusPx

    withTransform({
        translate(left = left, top = top)
        scale(scaleX = sizePx, scaleY = sizePx, pivot = Offset.Zero)
    }) {
        if (withShadow) {
            drawOval(
                color = CocoaOutline.copy(alpha = 0.16f),
                topLeft = Offset(0.14f, 0.88f),
                size = Size(0.72f, 0.18f)
            )
        }
        drawCircle(color = CoralCheek, radius = 0.46f, center = Offset(0.50f, 0.50f))
        drawOval(
            color = SunAccent,
            topLeft = Offset(0.32f, 0.07f),
            size = Size(0.36f, 0.86f)
        )
        drawPath(path = PropVectorCache.ballStripePath, color = CocoaOutline, style = PropVectorCache.unitDetailStroke)
        drawCircle(color = Color.White, radius = 0.13f, center = Offset(0.50f, 0.50f))
        drawCircle(color = CocoaOutline, radius = 0.13f, center = Offset(0.50f, 0.50f), style = PropVectorCache.unitDetailStroke)
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 0.065f, center = Offset(0.31f, 0.31f))
        drawCircle(color = CocoaOutline, radius = 0.46f, center = Offset(0.50f, 0.50f), style = PropVectorCache.unitOutlineStroke)
    }
}

/**
 * Draws a sudsy plush two-tone bath sponge with foam bubbles.
 */
fun DrawScope.drawKawaiiSponge(
    center: Offset,
    widthPx: Float,
    heightPx: Float,
    withShadow: Boolean = false
) {
    val left = center.x - widthPx * 0.5f
    val top = center.y - heightPx * 0.5f

    withTransform({
        translate(left = left, top = top)
        scale(scaleX = widthPx, scaleY = heightPx, pivot = Offset.Zero)
    }) {
        if (withShadow) {
            drawOval(
                color = CocoaOutline.copy(alpha = 0.14f),
                topLeft = Offset(0.10f, 0.85f),
                size = Size(0.80f, 0.22f)
            )
        }
        // Main yellow plush sponge block
        drawRoundRect(
            color = SunAccent,
            topLeft = Offset(0.06f, 0.18f),
            size = Size(0.88f, 0.72f),
            cornerRadius = CornerRadius(0.24f, 0.24f)
        )
        // Soft scrub top strip
        drawRoundRect(
            color = PropVectorCache.spongeTop,
            topLeft = Offset(0.06f, 0.18f),
            size = Size(0.88f, 0.26f),
            cornerRadius = CornerRadius(0.20f, 0.20f)
        )
        // Sponge pores
        drawCircle(color = CocoaOutline.copy(alpha = 0.22f), radius = 0.045f, center = Offset(0.26f, 0.60f))
        drawCircle(color = CocoaOutline.copy(alpha = 0.22f), radius = 0.035f, center = Offset(0.46f, 0.72f))
        drawCircle(color = CocoaOutline.copy(alpha = 0.22f), radius = 0.050f, center = Offset(0.68f, 0.58f))
        drawCircle(color = CocoaOutline.copy(alpha = 0.20f), radius = 0.032f, center = Offset(0.76f, 0.74f))

        drawRoundRect(
            color = CocoaOutline,
            topLeft = Offset(0.06f, 0.18f),
            size = Size(0.88f, 0.72f),
            cornerRadius = CornerRadius(0.24f, 0.24f),
            style = Stroke(width = 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Clinging white/sky soap foam bubbles
        drawCircle(color = Color.White, radius = 0.14f, center = Offset(0.14f, 0.18f))
        drawCircle(color = CocoaOutline, radius = 0.14f, center = Offset(0.14f, 0.18f), style = Stroke(width = 0.045f))
        drawCircle(color = PropVectorCache.soapSky, radius = 0.10f, center = Offset(0.86f, 0.22f))
        drawCircle(color = CocoaOutline, radius = 0.10f, center = Offset(0.86f, 0.22f), style = Stroke(width = 0.045f))
        drawCircle(color = Color.White, radius = 0.08f, center = Offset(0.28f, 0.12f))
        drawCircle(color = CocoaOutline, radius = 0.08f, center = Offset(0.28f, 0.12f), style = Stroke(width = 0.04f))
    }
}
