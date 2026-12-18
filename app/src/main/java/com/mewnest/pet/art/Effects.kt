package com.mewnest.pet.art

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetState
import kotlin.math.PI
import kotlin.math.sin

/**
 * Draws mood- and action-driven floating particle effects (hearts, zzz, sweat, crumbs,
 * sparkles, soap bubbles) inside the shared 200x200 viewBox.
 */
fun DrawScope.drawPetEffects(
    mood: PetMood,
    state: PetState?,
    effectProgress: Float,
    palette: PetPalette,
    cache: PetPathCache
) {
    val clamped = effectProgress.coerceIn(0f, 1f)
    val rise = -clamped * GameBalance.EFFECT_FLOAT_RISE_UNITS
    val alpha = sin(clamped * PI.toFloat()).coerceIn(0.2f, 1f)

    when (state) {
        is PetState.BeingCleaned -> {
            withTransform({ translate(top = rise) }) {
                drawPetPart(PetPartCatalog.effectBubbles, palette, cache, alpha = alpha)
            }
            return
        }
        is PetState.BeingPetted -> {
            withTransform({ translate(top = rise) }) {
                drawPetPart(PetPartCatalog.effectHeart, palette, cache, alpha = alpha)
                drawPetPart(PetPartCatalog.effectSparkle, palette, cache, alpha = alpha)
            }
            return
        }
        is PetState.Eating -> {
            withTransform({ translate(top = -rise * 0.35f) }) {
                drawPetPart(PetPartCatalog.effectCrumbs, palette, cache, alpha = alpha)
            }
            withTransform({ translate(top = rise * 0.7f) }) {
                drawPetPart(PetPartCatalog.effectHeart, palette, cache, alpha = alpha)
            }
            return
        }
        is PetState.Playing -> {
            withTransform({ translate(top = rise * 0.5f) }) {
                drawPetPart(PetPartCatalog.effectSparkle, palette, cache, alpha = alpha)
            }
            return
        }
        else -> Unit
    }

    when (mood) {
        PetMood.HAPPY -> {
            withTransform({ translate(top = rise) }) {
                drawPetPart(PetPartCatalog.effectHeart, palette, cache, alpha = alpha)
                drawPetPart(PetPartCatalog.effectSparkle, palette, cache, alpha = alpha)
            }
        }
        PetMood.HUNGRY -> {
            withTransform({ translate(top = -rise * 0.5f) }) {
                drawPetPart(PetPartCatalog.effectSweat, palette, cache, alpha = alpha)
            }
        }
        PetMood.SLEEPY, PetMood.SLEEPING -> {
            withTransform({ translate(top = rise) }) {
                drawPetPart(PetPartCatalog.effectZzz, palette, cache, alpha = alpha)
            }
        }
        PetMood.ANGRY -> {
            withTransform({ translate(top = rise * 0.45f) }) {
                drawPetPart(PetPartCatalog.effectAngry, palette, cache, alpha = alpha)
            }
        }
        PetMood.EATING -> {
            withTransform({ translate(top = -rise * 0.35f) }) {
                drawPetPart(PetPartCatalog.effectCrumbs, palette, cache, alpha = alpha)
            }
        }
        PetMood.NEUTRAL, PetMood.SAD -> Unit
    }
}
