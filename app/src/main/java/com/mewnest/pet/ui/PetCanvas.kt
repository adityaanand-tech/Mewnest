package com.mewnest.pet.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.mewnest.pet.art.EarStyle
import com.mewnest.pet.art.MarkingStyle
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.art.PetPalette
import com.mewnest.pet.art.PetPartCatalog
import com.mewnest.pet.art.PetPathCache
import com.mewnest.pet.art.PetPaths
import com.mewnest.pet.art.PetPreset
import com.mewnest.pet.art.PetSpecies
import com.mewnest.pet.art.TailStyle
import com.mewnest.pet.art.drawPetEffects
import com.mewnest.pet.art.drawPetPart
import com.mewnest.pet.game.PetIdlePose
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetState

private val PIVOT_CENTER = Offset(100f, 100f)
private val PIVOT_SHADOW = Offset(100f, 175f)
private val PIVOT_TAIL = Offset(120f, 144f)
private val PIVOT_BODY = Offset(100f, 156f)
private val PIVOT_EARS = Offset(100f, 56f)

/**
 * Renders the animated Mewnest pet (any of the 10 cats or 10 dogs) from SVG path layers
 * on a centered, scaled 200x200 viewBox. Allocates no objects per frame by reusing [PetPathCache].
 */
@Composable
fun PetCanvas(
    mood: PetMood,
    pose: PetIdlePose,
    modifier: Modifier = Modifier,
    preset: PetPreset = PetCatalog.cats.first(),
    palette: PetPalette = preset.palette,
    facingLeft: Boolean = false,
    isStepping: Boolean = false,
    state: PetState? = null,
    pathCache: PetPathCache = remember { PetPathCache() }
) {
    Canvas(modifier = modifier) {
        val side = size.minDimension
        if (side <= 0f) return@Canvas

        val scale = side / PetPaths.VIEWBOX_SIZE
        val dx = (size.width - side) / 2f
        val dy = (size.height - side) / 2f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            if (facingLeft) {
                scale(scaleX = -1f, scaleY = 1f, pivot = PIVOT_CENTER)
            }
        }) {
            drawPetLayers(
                preset = preset,
                mood = mood,
                pose = pose,
                palette = palette,
                isStepping = isStepping,
                state = state,
                pathCache = pathCache
            )
        }
    }
}

private fun DrawScope.drawPetLayers(
    preset: PetPreset,
    mood: PetMood,
    pose: PetIdlePose,
    palette: PetPalette,
    isStepping: Boolean,
    state: PetState?,
    pathCache: PetPathCache
) {
    // 1. Ground shadow
    withTransform({
        scale(scaleX = pose.shadowScale, scaleY = 1f, pivot = PIVOT_SHADOW)
    }) {
        drawPetPart(PetPartCatalog.shadow, palette, pathCache)
    }

    // 2. Species tail behind body, rotating around its base pivot
    val tailPart = when (preset.tailStyle) {
        TailStyle.CAT -> PetPartCatalog.tail
        TailStyle.DOG_CURL -> PetPartCatalog.tailDogCurl
        TailStyle.DOG_WAG -> PetPartCatalog.tailDogWag
    }
    withTransform({
        rotate(degrees = pose.tailAngleDegrees, pivot = PIVOT_TAIL)
    }) {
        drawPetPart(tailPart, palette, pathCache)
    }

    // 3. Standing legs tucked cleanly under hips, then torso + belly over hip seam
    val backPaws = if (isStepping) PetPartCatalog.backPawsStep else PetPartCatalog.backPawsStand
    drawPetPart(backPaws, palette, pathCache)

    // 4. Body + belly + optional collar with breathing scaleY around bottom pivot
    withTransform({
        scale(scaleX = 1f, scaleY = pose.bodyScaleY, pivot = PIVOT_BODY)
    }) {
        drawPetPart(PetPartCatalog.body, palette, pathCache)
        drawPetPart(PetPartCatalog.belly, palette, pathCache)
        if (preset.showCollar) {
            drawPetPart(PetPartCatalog.collar, palette, pathCache)
        }
    }

    // 5. Little front arms at the shoulders
    val frontPaws = if (isStepping) PetPartCatalog.frontPawsStep else PetPartCatalog.frontPawsStand
    drawPetPart(frontPaws, palette, pathCache)

    // 6. Head group (subtle breathing bob + ear twitch + markings)
    withTransform({
        translate(top = pose.headOffsetY)
    }) {
        val earPart = when (preset.earStyle) {
            EarStyle.CAT -> PetPartCatalog.ears
            EarStyle.DOG_POINTED -> PetPartCatalog.earsDogPointed
            EarStyle.DOG_FLOPPY -> PetPartCatalog.earsDogFloppy
            EarStyle.DOG_BUTTON -> PetPartCatalog.earsDogButton
        }

        // Floppy dog ears sit beside/over the head outline; upright ears sit behind the head outline.
        if (preset.earStyle != EarStyle.DOG_FLOPPY) {
            withTransform({
                rotate(degrees = pose.earAngleDegrees, pivot = PIVOT_EARS)
            }) {
                drawPetPart(earPart, palette, pathCache)
            }
        }

        drawPetPart(PetPartCatalog.head, palette, pathCache)

        when (preset.markingStyle) {
            MarkingStyle.TABBY -> drawPetPart(PetPartCatalog.markingTabby, palette, pathCache)
            MarkingStyle.SPOTS -> drawPetPart(PetPartCatalog.markingSpots, palette, pathCache)
            MarkingStyle.PUG_MASK -> drawPetPart(PetPartCatalog.markingPugMask, palette, pathCache)
            MarkingStyle.NONE -> Unit
        }

        if (preset.showMuzzlePatch) {
            drawPetPart(PetPartCatalog.muzzlePatch, palette, pathCache)
        }

        if (preset.earStyle == EarStyle.DOG_FLOPPY) {
            withTransform({
                rotate(degrees = pose.earAngleDegrees * 0.5f, pivot = PIVOT_EARS)
            }) {
                drawPetPart(earPart, palette, pathCache)
            }
        }

        val cheeksAlpha = cheeksAlphaForMood(mood)
        if (cheeksAlpha > 0f) {
            drawPetPart(PetPartCatalog.cheeks, palette, pathCache, alpha = cheeksAlpha)
        }

        if (preset.species == PetSpecies.CAT) {
            drawPetPart(PetPartCatalog.catWhiskers, palette, pathCache)
        }

        val nosePart = if (preset.species == PetSpecies.DOG) PetPartCatalog.noseDog else PetPartCatalog.nose
        drawPetPart(nosePart, palette, pathCache)
        drawPetPart(eyesForMood(mood, pose.isBlinking), palette, pathCache)
        drawPetPart(mouthForMood(mood), palette, pathCache)
    }

    // 7. Mood & interaction effects
    drawPetEffects(
        mood = mood,
        state = state,
        effectProgress = pose.effectProgress,
        palette = palette,
        cache = pathCache
    )
}

private fun cheeksAlphaForMood(mood: PetMood): Float = when (mood) {
    PetMood.HAPPY, PetMood.EATING -> 1f
    PetMood.NEUTRAL -> 0.45f
    PetMood.HUNGRY, PetMood.SLEEPY, PetMood.SAD, PetMood.ANGRY, PetMood.SLEEPING -> 0f
}

private fun eyesForMood(mood: PetMood, isBlinking: Boolean) = when {
    isBlinking -> PetPartCatalog.eyesClosed
    mood == PetMood.HAPPY -> PetPartCatalog.eyesHappy
    mood == PetMood.NEUTRAL || mood == PetMood.HUNGRY -> PetPartCatalog.eyesOpen
    mood == PetMood.SLEEPY -> PetPartCatalog.eyesSleepy
    mood == PetMood.SAD -> PetPartCatalog.eyesSad
    mood == PetMood.ANGRY -> PetPartCatalog.eyesAngry
    mood == PetMood.SLEEPING || mood == PetMood.EATING -> PetPartCatalog.eyesClosed
    else -> PetPartCatalog.eyesOpen
}

private fun mouthForMood(mood: PetMood) = when (mood) {
    PetMood.HAPPY -> PetPartCatalog.mouthSmile
    PetMood.NEUTRAL, PetMood.SLEEPY, PetMood.SLEEPING -> PetPartCatalog.mouthNeutral
    PetMood.HUNGRY, PetMood.SAD -> PetPartCatalog.mouthFrown
    PetMood.ANGRY -> PetPartCatalog.mouthAngry
    PetMood.EATING -> PetPartCatalog.mouthChew
}
