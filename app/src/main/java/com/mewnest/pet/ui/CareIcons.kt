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
import androidx.compose.ui.graphics.drawscope.Stroke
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

/**
 * Custom vector Canvas icons matching Mewnest's warm thick-outline kawaii aesthetic.
 */
@Composable
fun CareVectorIcon(
    type: CareIconType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (type) {
            CareIconType.FEED, CareIconType.HUNGER -> {
                // Cute fish/snack bowl
                drawRoundRect(
                    color = PeachFur,
                    topLeft = Offset(w * 0.14f, h * 0.44f),
                    size = Size(w * 0.72f, h * 0.4f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawRoundRect(
                    color = CocoaOutline,
                    topLeft = Offset(w * 0.14f, h * 0.44f),
                    size = Size(w * 0.72f, h * 0.4f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    style = stroke
                )
                drawCircle(color = SunAccent, radius = w * 0.14f, center = Offset(w * 0.4f, h * 0.36f))
                drawCircle(color = CoralCheek, radius = w * 0.12f, center = Offset(w * 0.6f, h * 0.37f))
            }

            CareIconType.BALL -> {
                drawCircle(color = CoralCheek, radius = w * 0.38f, center = center)
                drawCircle(color = SunAccent, radius = w * 0.17f, center = center)
                drawCircle(color = CocoaOutline, radius = w * 0.38f, center = center, style = stroke)
            }

            CareIconType.CLEAN, CareIconType.CLEANLINESS -> {
                // Soap bubbles
                drawCircle(color = Color.White, radius = w * 0.22f, center = Offset(w * 0.38f, h * 0.56f))
                drawCircle(color = CocoaOutline, radius = w * 0.22f, center = Offset(w * 0.38f, h * 0.56f), style = stroke)
                drawCircle(color = Color(0xFFBCE6FF), radius = w * 0.16f, center = Offset(w * 0.66f, h * 0.38f))
                drawCircle(color = CocoaOutline, radius = w * 0.16f, center = Offset(w * 0.66f, h * 0.38f), style = stroke)
                drawCircle(color = Color.White, radius = w * 0.1f, center = Offset(w * 0.66f, h * 0.7f))
                drawCircle(color = CocoaOutline, radius = w * 0.1f, center = Offset(w * 0.66f, h * 0.7f), style = stroke)
            }

            CareIconType.SLEEP -> {
                // Crescent moon
                val moon = Path().apply {
                    moveTo(w * 0.62f, h * 0.18f)
                    cubicTo(w * 0.28f, h * 0.20f, w * 0.20f, h * 0.55f, w * 0.35f, h * 0.74f)
                    cubicTo(w * 0.48f, h * 0.88f, w * 0.74f, h * 0.84f, w * 0.82f, h * 0.68f)
                    cubicTo(w * 0.60f, h * 0.72f, w * 0.46f, h * 0.58f, w * 0.48f, h * 0.40f)
                    cubicTo(w * 0.50f, h * 0.28f, w * 0.55f, h * 0.21f, w * 0.62f, h * 0.18f)
                    close()
                }
                drawPath(path = moon, color = SunAccent)
                drawPath(path = moon, color = CocoaOutline, style = stroke)
            }

            CareIconType.WAKE -> {
                drawCircle(color = SunAccent, radius = w * 0.28f, center = center)
                drawCircle(color = CocoaOutline, radius = w * 0.28f, center = center, style = stroke)
            }

            CareIconType.HAPPINESS -> {
                val heart = Path().apply {
                    moveTo(w * 0.5f, h * 0.80f)
                    cubicTo(w * 0.18f, h * 0.60f, w * 0.14f, h * 0.32f, w * 0.30f, h * 0.22f)
                    cubicTo(w * 0.40f, h * 0.16f, w * 0.48f, h * 0.24f, w * 0.50f, h * 0.32f)
                    cubicTo(w * 0.52f, h * 0.24f, w * 0.60f, h * 0.16f, w * 0.70f, h * 0.22f)
                    cubicTo(w * 0.86f, h * 0.32f, w * 0.82f, h * 0.60f, w * 0.50f, h * 0.80f)
                    close()
                }
                drawPath(path = heart, color = CoralCheek)
                drawPath(path = heart, color = CocoaOutline, style = stroke)
            }

            CareIconType.ENERGY -> {
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.28f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.86f)
                    lineTo(w * 0.72f, h * 0.44f)
                    lineTo(w * 0.52f, h * 0.44f)
                    close()
                }
                drawPath(path = bolt, color = SunAccent)
                drawPath(path = bolt, color = CocoaOutline, style = stroke)
            }
        }
    }
}
