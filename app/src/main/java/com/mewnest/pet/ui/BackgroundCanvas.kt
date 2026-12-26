package com.mewnest.pet.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import com.mewnest.pet.art.BackgroundPaths

private class CachedBackgroundPaths {
    private val parser = PathParser()
    val hillsBack: Path = parser.parsePathString(BackgroundPaths.HILLS_BACK).toPath()
    val hillsFront: Path = parser.parsePathString(BackgroundPaths.HILLS_FRONT).toPath()
    val fenceRails: Path = parser.parsePathString(BackgroundPaths.FENCE_RAILS).toPath()
    val fencePosts: Path = parser.parsePathString(BackgroundPaths.FENCE_POSTS).toPath()
    val playMatRim: Path = parser.parsePathString(BackgroundPaths.PLAY_MAT_RIM).toPath()
    val playMat: Path = parser.parsePathString(BackgroundPaths.PLAY_MAT).toPath()
    val meadowFlowers: Path = parser.parsePathString(BackgroundPaths.MEADOW_FLOWERS).toPath()
    val daySunHalo: Path = parser.parsePathString(BackgroundPaths.DAY_SUN_HALO).toPath()
    val daySun: Path = parser.parsePathString(BackgroundPaths.DAY_SUN).toPath()
    val dayClouds: Path = parser.parsePathString(BackgroundPaths.DAY_CLOUDS).toPath()
    val nightMoon: Path = parser.parsePathString(BackgroundPaths.NIGHT_MOON).toPath()
    val nightStars: Path = parser.parsePathString(BackgroundPaths.NIGHT_STARS).toPath()
}

/**
 * Draws the cozy SVG-path garden playground (day or night) scaled to fill the playfield.
 */
@Composable
fun BackgroundCanvas(
    isNight: Boolean,
    modifier: Modifier = Modifier
) {
    val cached = remember { CachedBackgroundPaths() }
    val dayBrush = remember {
        Brush.verticalGradient(
            colors = listOf(BackgroundPaths.DaySkyTop, BackgroundPaths.DaySkyBottom)
        )
    }
    val nightBrush = remember {
        Brush.verticalGradient(
            colors = listOf(BackgroundPaths.NightSkyTop, BackgroundPaths.NightSkyBottom)
        )
    }

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        drawRect(brush = if (isNight) nightBrush else dayBrush)

        val scaleX = size.width / BackgroundPaths.VIEWBOX_WIDTH
        val scaleY = size.height / BackgroundPaths.VIEWBOX_HEIGHT

        withTransform({
            scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
        }) {
            if (isNight) {
                drawPath(path = cached.nightStars, color = BackgroundPaths.NightStar)
                drawPath(path = cached.nightMoon, color = BackgroundPaths.NightMoon)
                drawPath(path = cached.hillsBack, color = BackgroundPaths.NightHillBack)
                drawPath(path = cached.fenceRails, color = BackgroundPaths.NightFence)
                drawPath(path = cached.fencePosts, color = BackgroundPaths.NightFence)
                drawPath(path = cached.hillsFront, color = BackgroundPaths.NightHillFront)
                drawPath(path = cached.playMatRim, color = BackgroundPaths.NightFence)
                drawPath(path = cached.playMat, color = BackgroundPaths.NightMat)
                drawPath(path = cached.meadowFlowers, color = BackgroundPaths.NightMoon, alpha = 0.45f)
            } else {
                drawPath(path = cached.daySunHalo, color = BackgroundPaths.DaySunHalo)
                drawPath(path = cached.daySun, color = BackgroundPaths.DaySun)
                drawPath(path = cached.dayClouds, color = BackgroundPaths.DayCloud)
                drawPath(path = cached.hillsBack, color = BackgroundPaths.DayHillBack)
                drawPath(path = cached.fenceRails, color = BackgroundPaths.DayFence)
                drawPath(path = cached.fencePosts, color = BackgroundPaths.DayFencePost)
                drawPath(path = cached.hillsFront, color = BackgroundPaths.DayHillFront)
                drawPath(path = cached.meadowFlowers, color = BackgroundPaths.DaySun)
                drawPath(path = cached.playMatRim, color = BackgroundPaths.DayFencePost)
                drawPath(path = cached.playMat, color = BackgroundPaths.DayMat)
            }
        }
    }
}
