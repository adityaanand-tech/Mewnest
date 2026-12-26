package com.mewnest.pet.art

import androidx.compose.ui.graphics.Color

/**
 * Single SVG path draw instruction inside the shared `200x200` viewBox.
 */
data class PetVectorStrokeFill(
    val pathData: String,
    val fillColor: (PetPalette) -> Color? = { null },
    val strokeColor: (PetPalette) -> Color? = { null },
    val strokeWidth: Float = PetPaths.OUTLINE_WIDTH
)

/**
 * Named pet part entry for previewing and SVG path validation.
 */
data class PetPartSpec(
    val id: String,
    val label: String,
    val pivot: String,
    val drawSpecs: List<PetVectorStrokeFill>
)

/**
 * Ordered catalog of every individual SVG part in the Mewnest art kit.
 */
object PetPartCatalog {
    val shadow = PetPartSpec(
        id = "shadow",
        label = "Shadow",
        pivot = "(100, 178)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.SHADOW,
                fillColor = { it.outline.copy(alpha = 0.16f) }
            )
        )
    )

    val tail = PetPartSpec(
        id = "tail",
        label = "Tail (Cat)",
        pivot = "(120, 144)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.TAIL,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            )
        )
    )

    val tailDogCurl = PetPartSpec(
        id = "tail_dog_curl",
        label = "Tail (Dog Curl)",
        pivot = "(120, 140)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.TAIL_DOG_CURL,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            )
        )
    )

    val tailDogWag = PetPartSpec(
        id = "tail_dog_wag",
        label = "Tail (Dog Wag)",
        pivot = "(120, 142)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.TAIL_DOG_WAG,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            )
        )
    )

    val backPawsStand = PetPartSpec(
        id = "back_paws_stand",
        label = "Standing Legs (Stand)",
        pivot = "(100, 160)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.BACK_PAWS_STAND,
                fillColor = { it.fur },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.LIMB_OUTLINE_WIDTH
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.PAW_SOCKS_STAND,
                fillColor = { it.belly }
            )
        )
    )

    val backPawsStep = PetPartSpec(
        id = "back_paws_step",
        label = "Standing Legs (Step)",
        pivot = "(100, 160)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.BACK_PAWS_STEP,
                fillColor = { it.fur },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.LIMB_OUTLINE_WIDTH
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.PAW_SOCKS_STEP,
                fillColor = { it.belly }
            )
        )
    )

    val body = PetPartSpec(
        id = "body",
        label = "Body",
        pivot = "(100, 156)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.BODY,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.BODY_CHIN_SHADOW,
                fillColor = { it.outline.copy(alpha = 0.12f) }
            )
        )
    )

    val belly = PetPartSpec(
        id = "belly",
        label = "Belly",
        pivot = "(100, 134)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.BELLY,
                fillColor = { it.belly }
            )
        )
    )

    val collar = PetPartSpec(
        id = "collar",
        label = "Collar & Bell",
        pivot = "(100, 114)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.COLLAR,
                strokeColor = { it.accent },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.COLLAR_BELL,
                fillColor = { it.accent },
                strokeColor = { it.outline },
                strokeWidth = 3f
            )
        )
    )

    val frontPawsStand = PetPartSpec(
        id = "front_paws_stand",
        label = "Front Arms (Stand)",
        pivot = "(100, 130)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.FRONT_PAWS_STAND,
                fillColor = { it.fur },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.LIMB_OUTLINE_WIDTH
            )
        )
    )

    val frontPawsStep = PetPartSpec(
        id = "front_paws_step",
        label = "Front Arms (Step)",
        pivot = "(100, 130)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.FRONT_PAWS_STEP,
                fillColor = { it.fur },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.LIMB_OUTLINE_WIDTH
            )
        )
    )

    val ears = PetPartSpec(
        id = "ears",
        label = "Ears (Cat)",
        pivot = "(100, 56)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EARS,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EARS_INNER,
                fillColor = { it.cheeks.copy(alpha = 0.7f) }
            )
        )
    )

    val earsDogPointed = PetPartSpec(
        id = "ears_dog_pointed",
        label = "Ears (Dog Pointed)",
        pivot = "(100, 56)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EARS_DOG_POINTED,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EARS_DOG_POINTED_INNER,
                fillColor = { it.cheeks.copy(alpha = 0.65f) }
            )
        )
    )

    val earsDogFloppy = PetPartSpec(
        id = "ears_dog_floppy",
        label = "Ears (Dog Floppy)",
        pivot = "(100, 60)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EARS_DOG_FLOPPY,
                fillColor = { it.marking },
                strokeColor = { it.outline }
            )
        )
    )

    val earsDogButton = PetPartSpec(
        id = "ears_dog_button",
        label = "Ears (Dog Button)",
        pivot = "(100, 56)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EARS_DOG_BUTTON,
                fillColor = { it.marking },
                strokeColor = { it.outline }
            )
        )
    )

    val head = PetPartSpec(
        id = "head",
        label = "Head",
        pivot = "(100, 108)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.HEAD,
                fillColor = { it.fur },
                strokeColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.HEAD_HIGHLIGHT,
                fillColor = { Color.White.copy(alpha = 0.25f) }
            )
        )
    )

    val muzzlePatch = PetPartSpec(
        id = "muzzle_patch",
        label = "Muzzle Patch",
        pivot = "(100, 94)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MUZZLE_PATCH,
                fillColor = { it.belly }
            )
        )
    )

    val markingTabby = PetPartSpec(
        id = "marking_tabby",
        label = "Tabby Stripes",
        pivot = "(100, 62)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MARKING_TABBY,
                strokeColor = { it.marking },
                strokeWidth = 3.8f
            )
        )
    )

    val markingSpots = PetPartSpec(
        id = "marking_spots",
        label = "Breed Spots",
        pivot = "(100, 92)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MARKING_SPOTS,
                fillColor = { it.marking.copy(alpha = 0.9f) }
            )
        )
    )

    val markingPugMask = PetPartSpec(
        id = "marking_pug_mask",
        label = "Snout Mask",
        pivot = "(100, 94)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MARKING_PUG_MASK,
                fillColor = { it.marking.copy(alpha = 0.88f) }
            )
        )
    )

    val cheeks = PetPartSpec(
        id = "cheeks",
        label = "Cheeks",
        pivot = "(100, 91)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.CHEEKS,
                fillColor = { it.cheeks.copy(alpha = 0.72f) }
            )
        )
    )

    val catWhiskers = PetPartSpec(
        id = "cat_whiskers",
        label = "Whiskers (Cat)",
        pivot = "(100, 90)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.CAT_WHISKERS,
                strokeColor = { it.outline.copy(alpha = 0.58f) },
                strokeWidth = 2.2f
            )
        )
    )

    val nose = PetPartSpec(
        id = "nose",
        label = "Nose (Cat)",
        pivot = "(100, 88)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.NOSE,
                fillColor = { it.nose }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.NOSE_HIGHLIGHT,
                fillColor = { Color.White.copy(alpha = 0.7f) }
            )
        )
    )

    val noseDog = PetPartSpec(
        id = "nose_dog",
        label = "Nose (Dog)",
        pivot = "(100, 87)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.NOSE_DOG,
                fillColor = { it.nose }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.NOSE_HIGHLIGHT,
                fillColor = { Color.White.copy(alpha = 0.7f) }
            )
        )
    )

    val eyesOpen = PetPartSpec(
        id = "eyes_open",
        label = "Eyes (Open)",
        pivot = "(100, 76)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_OPEN,
                fillColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_OPEN_IRIS_CRESCENT,
                fillColor = { it.eyeIris.copy(alpha = 0.85f) }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_OPEN_LASH,
                strokeColor = { it.outline },
                strokeWidth = 2.8f
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_OPEN_HIGHLIGHT,
                fillColor = { Color.White }
            )
        )
    )

    val eyesClosed = PetPartSpec(
        id = "eyes_closed",
        label = "Eyes (Closed)",
        pivot = "(100, 77)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_CLOSED,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val eyesHappy = PetPartSpec(
        id = "eyes_happy",
        label = "Eyes (Happy)",
        pivot = "(100, 76)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_HAPPY,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val eyesSad = PetPartSpec(
        id = "eyes_sad",
        label = "Eyes (Sad)",
        pivot = "(100, 77)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_SAD,
                fillColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_SAD_HIGHLIGHT,
                fillColor = { Color.White }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_SAD_BROWS,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.EFFECT_STROKE_WIDTH
            )
        )
    )

    val eyesAngry = PetPartSpec(
        id = "eyes_angry",
        label = "Eyes (Angry)",
        pivot = "(100, 76)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_ANGRY,
                fillColor = { it.outline }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_SAD_HIGHLIGHT,
                fillColor = { Color.White }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_ANGRY_BROWS,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val eyesSleepy = PetPartSpec(
        id = "eyes_sleepy",
        label = "Eyes (Sleepy)",
        pivot = "(100, 77)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EYES_SLEEPY,
                fillColor = { it.outline },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val mouthNeutral = PetPartSpec(
        id = "mouth_neutral",
        label = "Mouth (Neutral)",
        pivot = "(100, 96)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_NEUTRAL,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val mouthSmile = PetPartSpec(
        id = "mouth_smile",
        label = "Mouth (Smile)",
        pivot = "(100, 96)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_SMILE_TONGUE,
                fillColor = { it.cheeks }
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_SMILE,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val mouthOpen = PetPartSpec(
        id = "mouth_open",
        label = "Mouth (Open)",
        pivot = "(100, 98)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_OPEN,
                fillColor = { it.cheeks },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val mouthFrown = PetPartSpec(
        id = "mouth_frown",
        label = "Mouth (Frown)",
        pivot = "(100, 98)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_FROWN,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val mouthAngry = PetPartSpec(
        id = "mouth_angry",
        label = "Mouth (Angry)",
        pivot = "(100, 98)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_ANGRY,
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val mouthChew = PetPartSpec(
        id = "mouth_chew",
        label = "Mouth (Chew)",
        pivot = "(100, 98)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.MOUTH_CHEW,
                fillColor = { it.cheeks },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.DETAIL_STROKE_WIDTH
            )
        )
    )

    val effectZzz = PetPartSpec(
        id = "effect_zzz",
        label = "Effect (Zzz)",
        pivot = "(168, 32)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_ZZZ,
                strokeColor = { it.accent },
                strokeWidth = PetPaths.EFFECT_STROKE_WIDTH
            )
        )
    )

    val effectHeart = PetPartSpec(
        id = "effect_heart",
        label = "Effect (Heart)",
        pivot = "(166, 36)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_HEART,
                fillColor = { it.cheeks },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.EFFECT_STROKE_WIDTH
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_HEART_HIGHLIGHT,
                fillColor = { Color.White.copy(alpha = 0.8f) }
            )
        )
    )

    val effectSweat = PetPartSpec(
        id = "effect_sweat",
        label = "Effect (Sweat)",
        pivot = "(38, 56)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_SWEAT,
                fillColor = { Color.White },
                strokeColor = { it.outline },
                strokeWidth = PetPaths.EFFECT_STROKE_WIDTH
            )
        )
    )

    val effectCrumbs = PetPartSpec(
        id = "effect_crumbs",
        label = "Effect (Crumbs)",
        pivot = "(100, 108)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_CRUMBS,
                fillColor = { it.accent },
                strokeColor = { it.outline },
                strokeWidth = 3f
            )
        )
    )

    val effectSparkle = PetPartSpec(
        id = "effect_sparkle",
        label = "Effect (Sparkle)",
        pivot = "(100, 44)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_SPARKLE,
                fillColor = { it.accent }
            )
        )
    )

    val effectBubbles = PetPartSpec(
        id = "effect_bubbles",
        label = "Effect (Bubbles)",
        pivot = "(100, 80)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_BUBBLES,
                fillColor = { Color(0xFFBCE6FF).copy(alpha = 0.72f) },
                strokeColor = { it.outline },
                strokeWidth = 3f
            ),
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_BUBBLES_HIGHLIGHT,
                fillColor = { Color.White }
            )
        )
    )

    val effectAngry = PetPartSpec(
        id = "effect_angry",
        label = "Effect (Angry)",
        pivot = "(160, 32)",
        drawSpecs = listOf(
            PetVectorStrokeFill(
                pathData = PetPaths.EFFECT_ANGRY,
                strokeColor = { Color(0xFFE55353) },
                strokeWidth = 3.6f
            )
        )
    )

    val allParts: List<PetPartSpec> = listOf(
        shadow,
        tail,
        tailDogCurl,
        tailDogWag,
        backPawsStand,
        backPawsStep,
        body,
        belly,
        collar,
        frontPawsStand,
        frontPawsStep,
        ears,
        earsDogPointed,
        earsDogFloppy,
        earsDogButton,
        head,
        muzzlePatch,
        markingTabby,
        markingSpots,
        markingPugMask,
        cheeks,
        catWhiskers,
        nose,
        noseDog,
        eyesOpen,
        eyesClosed,
        eyesHappy,
        eyesSad,
        eyesAngry,
        eyesSleepy,
        mouthNeutral,
        mouthSmile,
        mouthOpen,
        mouthFrown,
        mouthAngry,
        mouthChew,
        effectZzz,
        effectHeart,
        effectSweat,
        effectCrumbs,
        effectSparkle,
        effectBubbles,
        effectAngry
    )
}
