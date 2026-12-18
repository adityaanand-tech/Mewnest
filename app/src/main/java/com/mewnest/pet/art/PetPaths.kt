package com.mewnest.pet.art

/**
 * SVG path data (`d` strings) for the polished standing chibi cat & dog layers.
 *
 * All coordinates share the `0 0 200 200` viewBox and origin so every species,
 * ear style, tail style, marking, shading highlight, and expression aligns cleanly.
 */
object PetPaths {
    const val VIEWBOX_SIZE = 200f
    const val OUTLINE_WIDTH = 5.0f
    const val LIMB_OUTLINE_WIDTH = 4.4f
    const val DETAIL_STROKE_WIDTH = 3.6f
    const val EFFECT_STROKE_WIDTH = 3.2f

    // viewBox 0 0 200 200, pivot = (100, 175)
    const val SHADOW =
        "M 68 175 A 32 7 0 1 0 132 175 A 32 7 0 1 0 68 175 Z"

    // viewBox 0 0 200 200, pivot for tail wag = (120, 144)
    const val TAIL =
        "M 118 148 C 142 151 162 137 165 112 C 166 101 154 98 151 109 C 148 124 136 135 117 139 Z"

    // viewBox 0 0 200 200, pivot = (158, 110)
    const val TAIL_TIP =
        "M 151 109 C 154 98 166 101 165 112 C 164 117 157 118 151 114 Z"

    // viewBox 0 0 200 200, pivot for curled dog tail = (120, 140)
    const val TAIL_DOG_CURL =
        "M 118 144 C 142 145 156 125 147 110 C 140 100 125 107 129 119 C 131 126 124 133 117 134 Z"

    // viewBox 0 0 200 200, pivot for wagging dog tail = (120, 142)
    const val TAIL_DOG_WAG =
        "M 118 146 C 138 146 154 132 157 114 C 158 106 148 104 145 112 C 141 123 131 132 117 136 Z"

    // viewBox 0 0 200 200, pivot = (100, 160)
    // Standing hind legs emerging smoothly from beneath the hips
    const val BACK_PAWS_STAND =
        "M 81 144 L 78 164 C 77 171 81 174 87 174 C 93 174 96 170 95 163 L 94 144 Z " +
            "M 106 144 L 105 163 C 104 170 107 174 113 174 C 119 174 123 171 122 164 L 119 144 Z"

    // viewBox 0 0 200 200, pivot = (100, 160)
    const val BACK_PAWS_STEP =
        "M 79 139 L 75 157 C 74 163 78 166 84 166 C 90 166 93 162 92 155 L 92 139 Z " +
            "M 107 146 L 107 165 C 106 172 109 176 115 176 C 121 176 125 172 123 165 L 120 146 Z"

    // viewBox 0 0 200 200, pivot for breathing = (100, 156)
    const val BODY =
        "M 80 118 C 80 106 88 103 100 103 C 112 103 120 106 120 118 " +
            "L 124 140 C 125 151 116 156 100 156 C 84 156 75 151 76 140 Z"

    // viewBox 0 0 200 200, pivot = (100, 110)
    const val BODY_CHIN_SHADOW =
        "M 82 110 Q 100 120 118 110 Q 100 114 82 110 Z"

    // viewBox 0 0 200 200, pivot = (100, 134)
    const val BELLY =
        "M 87 132 A 13 17 0 1 0 113 132 A 13 17 0 1 0 87 132 Z"

    // viewBox 0 0 200 200, pivot = (100, 112)
    const val COLLAR =
        "M 82 108 Q 100 116 118 108"

    // viewBox 0 0 200 200, pivot = (100, 115)
    const val COLLAR_BELL =
        "M 95.5 115 A 4.5 4.5 0 1 0 104.5 115 A 4.5 4.5 0 1 0 95.5 115 Z"

    // viewBox 0 0 200 200, pivot = (100, 130)
    // Cute stubby chibi arms curving softly from the shoulders
    const val FRONT_PAWS_STAND =
        "M 81 115 C 71 121 67 134 71 143 C 74 148 81 146 83 138 C 84 130 83 122 81 115 Z " +
            "M 119 115 C 129 121 133 134 129 143 C 126 148 119 146 117 138 C 116 130 117 122 119 115 Z"

    // viewBox 0 0 200 200, pivot = (100, 130)
    const val FRONT_PAWS_STEP =
        "M 80 113 C 69 116 64 127 68 135 C 71 140 78 138 81 131 C 83 125 82 119 80 113 Z " +
            "M 120 117 C 129 125 133 138 128 146 C 124 150 118 147 117 139 C 116 131 118 124 120 117 Z"

    // viewBox 0 0 200 200, pivot = (100, 169)
    // Soft paw tips on the bottom of the standing feet
    const val PAW_SOCKS_STAND =
        "M 79 166 C 79 171 82 172 87 172 C 91 172 94 170 94 166 Z " +
            "M 106 166 C 106 170 109 172 113 172 C 118 172 121 171 121 166 Z"

    // viewBox 0 0 200 200, pivot = (100, 168)
    const val PAW_SOCKS_STEP =
        "M 76 159 C 76 163 79 164 84 164 C 88 164 91 162 91 159 Z " +
            "M 108 168 C 108 172 111 174 115 174 C 120 174 123 173 123 168 Z"

    // viewBox 0 0 200 200, pivot for ear twitch = (100, 56)
    const val EARS =
        "M 50 64 C 44 43 47 21 56 18 C 66 15 79 29 86 44 Z " +
            "M 150 64 C 156 43 153 21 144 18 C 134 15 121 29 114 44 Z"

    // viewBox 0 0 200 200, pivot = (100, 56)
    const val EARS_INNER =
        "M 55 55 C 52 41 54 28 59 26 C 65 25 73 34 78 45 Z " +
            "M 145 55 C 148 41 146 28 141 26 C 135 25 127 34 122 45 Z"

    // viewBox 0 0 200 200, pivot for pointed dog ears = (100, 56)
    const val EARS_DOG_POINTED =
        "M 49 65 C 43 42 48 18 59 17 C 70 16 80 32 85 45 Z " +
            "M 151 65 C 157 42 152 18 141 17 C 130 16 120 32 115 45 Z"

    // viewBox 0 0 200 200, pivot = (100, 56)
    const val EARS_DOG_POINTED_INNER =
        "M 55 56 C 52 41 55 26 61 25 C 67 25 74 36 78 46 Z " +
            "M 145 56 C 148 41 145 26 139 25 C 133 25 126 36 122 46 Z"

    // viewBox 0 0 200 200, pivot for floppy dog ears = (100, 60)
    const val EARS_DOG_FLOPPY =
        "M 54 53 C 40 53 33 72 37 92 C 40 102 51 100 53 88 C 55 76 57 65 54 53 Z " +
            "M 146 53 C 160 53 167 72 163 92 C 160 102 149 100 147 88 C 145 76 143 65 146 53 Z"

    // viewBox 0 0 200 200, pivot for button/bat dog ears = (100, 56)
    const val EARS_DOG_BUTTON =
        "M 52 60 C 40 46 41 27 52 25 C 64 23 76 34 80 46 Z " +
            "M 148 60 C 160 46 159 27 148 25 C 136 23 124 34 120 46 Z"

    // viewBox 0 0 200 200, pivot for head tilt/bob = (100, 108)
    // Soft mochi-cheek chibi silhouette (slightly fuller cheeks, gently tapered crown)
    const val HEAD =
        "M 45 81 C 45 52 67 39 100 39 C 133 39 155 52 155 81 " +
            "C 155 101 137 113 100 113 C 63 113 45 101 45 81 Z"

    // viewBox 0 0 200 200, pivot = (100, 48)
    const val HEAD_HIGHLIGHT =
        "M 66 53 Q 100 42 134 53 Q 100 47 66 53 Z"

    // viewBox 0 0 200 200, pivot = (100, 94)
    // Peanut-shaped soft plush muzzle
    const val MUZZLE_PATCH =
        "M 80 94 C 80 86 90 83 100 86 C 110 83 120 86 120 94 " +
            "C 120 103 110 107 100 104 C 90 107 80 103 80 94 Z"

    // viewBox 0 0 200 200, pivot = (100, 62)
    const val MARKING_TABBY =
        "M 92 43 L 92 55 M 100 41 L 100 57 M 108 43 L 108 55 " +
            "M 49 77 L 61 80 M 51 86 L 62 87 " +
            "M 151 77 L 139 80 M 149 86 L 138 87"

    // viewBox 0 0 200 200, pivot = (100, 92)
    const val MARKING_SPOTS =
        "M 60 56 A 9 7 0 1 0 78 56 A 9 7 0 1 0 60 56 Z " +
            "M 128 62 A 7 6 0 1 0 142 62 A 7 6 0 1 0 128 62 Z " +
            "M 104 126 A 8 7 0 1 0 120 126 A 8 7 0 1 0 104 126 Z " +
            "M 80 138 A 6 5 0 1 0 92 138 A 6 5 0 1 0 80 138 Z"

    // viewBox 0 0 200 200, pivot = (100, 94)
    const val MARKING_PUG_MASK =
        "M 80 92 A 20 13 0 1 0 120 92 A 20 13 0 1 0 80 92 Z"

    // viewBox 0 0 200 200, pivot = (100, 91)
    const val CHEEKS =
        "M 52 90 A 8.5 4.5 0 1 0 69 90 A 8.5 4.5 0 1 0 52 90 Z " +
            "M 131 90 A 8.5 4.5 0 1 0 148 90 A 8.5 4.5 0 1 0 131 90 Z"

    // viewBox 0 0 200 200, pivot = (100, 76)
    const val EYES_OPEN =
        "M 68 75 A 9 10.5 0 1 0 86 75 A 9 10.5 0 1 0 68 75 Z " +
            "M 114 75 A 9 10.5 0 1 0 132 75 A 9 10.5 0 1 0 114 75 Z"

    // Soft colored lower iris crescent for kawaii anime eye depth
    const val EYES_OPEN_IRIS_CRESCENT =
        "M 70 78 A 7 7 0 0 0 84 78 A 7 4 0 0 1 70 78 Z " +
            "M 116 78 A 7 7 0 0 0 130 78 A 7 4 0 0 1 116 78 Z"

    // Cute subtle upper lash flick
    const val EYES_OPEN_LASH =
        "M 66 70 Q 76 62 86 69 M 134 70 Q 124 62 114 69"

    // viewBox 0 0 200 200, pivot = (100, 73)
    const val EYES_OPEN_HIGHLIGHT =
        "M 70 70 A 3.2 3.6 0 1 0 76.4 70 A 3.2 3.6 0 1 0 70 70 Z " +
            "M 116 70 A 3.2 3.6 0 1 0 122.4 70 A 3.2 3.6 0 1 0 116 70 Z " +
            "M 79 79 A 1.5 1.5 0 1 0 82 79 A 1.5 1.5 0 1 0 79 79 Z " +
            "M 125 79 A 1.5 1.5 0 1 0 128 79 A 1.5 1.5 0 1 0 125 79 Z"

    // viewBox 0 0 200 200, pivot = (100, 77)
    const val EYES_CLOSED =
        "M 68 78 Q 77 84 86 78 M 114 78 Q 123 84 132 78"

    // viewBox 0 0 200 200, pivot = (100, 76)
    const val EYES_HAPPY =
        "M 68 79 Q 77 67 86 79 M 114 79 Q 123 67 132 79"

    // viewBox 0 0 200 200, pivot = (100, 77)
    const val EYES_SAD =
        "M 69.5 79 A 7.5 8.5 0 1 0 84.5 79 A 7.5 8.5 0 1 0 69.5 79 Z " +
            "M 115.5 79 A 7.5 8.5 0 1 0 130.5 79 A 7.5 8.5 0 1 0 115.5 79 Z"

    // viewBox 0 0 200 200, pivot = (100, 77)
    const val EYES_SAD_HIGHLIGHT =
        "M 71.5 75 A 2.6 3 0 1 0 76.7 75 A 2.6 3 0 1 0 71.5 75 Z " +
            "M 117.5 75 A 2.6 3 0 1 0 122.7 75 A 2.6 3 0 1 0 117.5 75 Z " +
            "M 78 82 A 1.4 1.4 0 1 0 80.8 82 A 1.4 1.4 0 1 0 78 82 Z " +
            "M 124 82 A 1.4 1.4 0 1 0 126.8 82 A 1.4 1.4 0 1 0 124 82 Z"

    // viewBox 0 0 200 200, pivot = (100, 66)
    const val EYES_SAD_BROWS =
        "M 67 69 L 85 65 M 133 69 L 115 65"

    // viewBox 0 0 200 200, pivot = (100, 76)
    const val EYES_ANGRY =
        "M 70 78 A 6.8 7.5 0 1 0 83.6 78 A 6.8 7.5 0 1 0 70 78 Z " +
            "M 116.4 78 A 6.8 7.5 0 1 0 130 78 A 6.8 7.5 0 1 0 116.4 78 Z"

    // viewBox 0 0 200 200, pivot = (100, 66)
    const val EYES_ANGRY_BROWS =
        "M 67 65 L 87 72 M 133 65 L 113 72"

    // viewBox 0 0 200 200, pivot = (100, 77)
    const val EYES_SLEEPY =
        "M 67 76 L 87 76 M 70 76 A 7 6 0 0 0 84 76 " +
            "M 113 76 L 133 76 M 116 76 A 7 6 0 0 0 130 76"

    // viewBox 0 0 200 200, pivot = (100, 88)
    const val NOSE =
        "M 96 87 Q 100 85 104 87 Q 102 91 100 91 Q 98 91 96 87 Z"

    // viewBox 0 0 200 200, pivot = (100, 87)
    const val NOSE_DOG =
        "M 94 86 Q 100 83 106 86 Q 104 92 100 92 Q 96 92 94 86 Z"

    // Tiny glossy nose highlight dot
    const val NOSE_HIGHLIGHT =
        "M 97.5 86.5 A 1.2 0.9 0 1 0 99.9 86.5 A 1.2 0.9 0 1 0 97.5 86.5 Z"

    // viewBox 0 0 200 200, pivot = (100, 96)
    const val MOUTH_NEUTRAL =
        "M 92 95 Q 96 99 100 94 Q 104 99 108 95"

    // viewBox 0 0 200 200, pivot = (100, 96)
    const val MOUTH_SMILE =
        "M 89 94 Q 95 102 100 94 Q 105 102 111 94"

    // Cute tiny happy tongue peek below MOUTH_SMILE
    const val MOUTH_SMILE_TONGUE =
        "M 96 97 Q 100 105 104 97 Z"

    // viewBox 0 0 200 200, pivot = (100, 98)
    const val MOUTH_OPEN =
        "M 93 94 Q 100 93 107 94 Q 106 105 100 105 Q 94 105 93 94 Z"

    // viewBox 0 0 200 200, pivot = (100, 98)
    const val MOUTH_FROWN =
        "M 92 100 Q 100 93 108 100"

    // viewBox 0 0 200 200, pivot = (100, 98)
    const val MOUTH_ANGRY =
        "M 91 99 L 96 95 L 100 99 L 104 95 L 109 99"

    // viewBox 0 0 200 200, pivot = (100, 98)
    const val MOUTH_CHEW =
        "M 95 98 A 5 4 0 1 0 105 98 A 5 4 0 1 0 95 98 Z"

    // viewBox 0 0 200 200, pivot = (168, 32)
    const val EFFECT_ZZZ =
        "M 155 36 L 165 36 L 155 46 L 165 46 " +
            "M 167 22 L 179 22 L 167 34 L 179 34 " +
            "M 178 10 L 191 10 L 178 22 L 191 22"

    // viewBox 0 0 200 200, pivot = (166, 36)
    const val EFFECT_HEART =
        "M 166 46 C 156 39 154 31 159 27 C 162 24 165 26 166 29 " +
            "C 167 26 170 24 173 27 C 178 31 176 39 166 46 Z"

    // viewBox 0 0 200 200, pivot = (38, 56)
    const val EFFECT_SWEAT =
        "M 38 46 C 43 54 44 60 38 63 C 32 60 33 54 38 46 Z"

    // viewBox 0 0 200 200, pivot = (100, 108)
    const val EFFECT_CRUMBS =
        "M 81 105 A 2.8 2.4 0 1 0 86.6 105 A 2.8 2.4 0 1 0 81 105 Z " +
            "M 113 106 A 2.6 2.2 0 1 0 118.2 106 A 2.6 2.2 0 1 0 113 106 Z " +
            "M 87 112 A 2 2 0 1 0 91 112 A 2 2 0 1 0 87 112 Z " +
            "M 109 112 A 2.2 1.8 0 1 0 113.4 112 A 2.2 1.8 0 1 0 109 112 Z"

    // viewBox 0 0 200 200, pivot = (100, 44)
    const val EFFECT_SPARKLE =
        "M 34 26 Q 34 34 42 34 Q 34 34 34 42 Q 34 34 26 34 Q 34 34 34 26 Z " +
            "M 166 52 Q 166 58 172 58 Q 166 58 166 64 Q 166 58 160 58 Q 166 58 166 52 Z"

    // viewBox 0 0 200 200, pivot = (100, 80)
    const val EFFECT_BUBBLES =
        "M 34 74 A 8 8 0 1 0 50 74 A 8 8 0 1 0 34 74 Z " +
            "M 150 66 A 10 10 0 1 0 170 66 A 10 10 0 1 0 150 66 Z " +
            "M 142 94 A 6 6 0 1 0 154 94 A 6 6 0 1 0 142 94 Z " +
            "M 44 104 A 5 5 0 1 0 54 104 A 5 5 0 1 0 44 104 Z"

    // viewBox 0 0 200 200, pivot = (160, 32)
    const val EFFECT_ANGRY =
        "M 153 26 Q 158 31 153 36 M 165 26 Q 160 31 165 36 " +
            "M 154 23 Q 159 28 164 23 M 154 39 Q 159 34 164 39"
}
