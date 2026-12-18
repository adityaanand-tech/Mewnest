package com.mewnest.pet.art

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Color palette for a cat or dog preset.
 */
@Immutable
data class PetPalette(
    val fur: Color,
    val belly: Color,
    val outline: Color,
    val cheeks: Color,
    val accent: Color,
    val marking: Color = outline,
    val eyeIris: Color = outline,
    val nose: Color = cheeks
)

/**
 * Default warm ginger tabby palette matching the Mewnest art spec.
 */
val DefaultCatPalette = PetPalette(
    fur = Color(0xFFF4B183),
    belly = Color(0xFFFFFFFF),
    outline = Color(0xFF3B2A20),
    cheeks = Color(0xFFF08080),
    accent = Color(0xFFFFD166),
    marking = Color(0xFFC96F3B),
    eyeIris = Color(0xFF3B2A20),
    nose = Color(0xFFF08080)
)
