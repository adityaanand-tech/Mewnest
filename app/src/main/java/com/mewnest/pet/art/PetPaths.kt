package com.mewnest.pet.art

/**
 * SVG path data (`d` strings) for the plush mochi-chibi cat & dog layers.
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
        "M 64 175 A 36 7.5 0 1 0 136 175 A 36 7.5 0 1 0 64 175 Z"

    // viewBox 0 0 200 200, pivot for tail wag = (122, 146)
    const val TAIL =
        "M 120 151 C 145 154 167 141 170 113 C 171 100 157 96 153 108 C 149 124 137 137 119 141 Z"

    // viewBox 0 0 200 200, pivot = (161, 110)
    const val TAIL_TIP =
        "M 153 108 C 157 96 171 100 170 113 C 169 119 161 120 153 115 Z"

    // viewBox 0 0 200 200, pivot for curled dog tail = (122, 142)
    const val TAIL_DOG_CURL =
        "M 120 147 C 146 148 160 127 150 110 C 142 99 126 107 131 120 C 134 128 126 135 119 136 Z"

    // viewBox 0 0 200 200, pivot for wagging dog tail = (122, 144)
    const val TAIL_DOG_WAG =
        "M 120 149 C 141 149 158 134 161 114 C 162 105 151 102 147 111 C 143 124 133 134 119 138 Z"

    // viewBox 0 0 200 200, pivot = (100, 162)
    // Plump stubby bean hind paws
    const val BACK_PAWS_STAND =
        "M 76 149 C 72 162 76 174 85 174 C 93 174 96 167 95 152 Z " +
            "M 105 152 C 104 167 107 174 115 174 C 124 174 128 162 124 149 Z"

    // viewBox 0 0 200 200, pivot = (100, 162)
    const val BACK_PAWS_STEP =
        "M 74 143 C 70 155 74 166 83 166 C 91 166 94 159 93 145 Z " +
            "M 106 153 C 106 168 109 176 117 176 C 126 176 129 164 124 151 Z"

    // viewBox 0 0 200 200, pivot for breathing = (100, 160)
    // Cozy chubby teardrop chibi bean torso
    const val BODY =
        "M 76 120 C 76 108 86 105 100 105 C 114 105 124 108 124 120 " +
            "L 128 143 C 129 156 118 162 100 162 C 82 162 71 156 72 143 Z"

    // viewBox 0 0 200 200, pivot = (100, 114)
    const val BODY_CHIN_SHADOW =
        "M 80 113 Q 100 123 120 113 Q 100 117 80 113 Z"

    // viewBox 0 0 200 200, pivot = (100, 138)
    const val BELLY =
        "M 84 137 A 16 18 0 1 0 116 137 A 16 18 0 1 0 84 137 Z"

    // viewBox 0 0 200 200, pivot = (100, 115)
    const val COLLAR =
        "M 79 111 Q 100 120 121 111"

    // viewBox 0 0 200 200, pivot = (100, 118)
    const val COLLAR_BELL =
        "M 95 118.5 A 5 5 0 1 0 105 118.5 A 5 5 0 1 0 95 118.5 Z"

    // viewBox 0 0 200 200, pivot = (100, 134)
    // Short stubby marshmallow front paws
    const val FRONT_PAWS_STAND =
        "M 77 119 C 66 125 63 137 69 144 C 73 148 80 144 82 135 C 83 128 81 122 77 119 Z " +
            "M 123 119 C 134 125 137 137 131 144 C 127 148 120 144 118 135 C 117 128 119 122 123 119 Z"

    // viewBox 0 0 200 200, pivot = (100, 134)
    const val FRONT_PAWS_STEP =
        "M 76 116 C 64 119 60 130 66 137 C 70 141 77 137 80 130 C 82 124 80 119 76 116 Z " +
            "M 124 122 C 134 129 136 141 130 147 C 125 150 119 145 118 137 C 117 130 120 124 124 122 Z"

    // viewBox 0 0 200 200, pivot = (100, 169)
    const val PAW_SOCKS_STAND =
        "M 76 165 C 76 171 80 172 85 172 C 90 172 93 170 93 165 Z " +
            "M 107 165 C 107 170 110 172 115 172 C 120 172 124 171 124 165 Z"

    // viewBox 0 0 200 200, pivot = (100, 168)
    const val PAW_SOCKS_STEP =
        "M 74 158 C 74 163 78 164 83 164 C 88 164 91 162 91 158 Z " +
            "M 108 167 C 108 172 112 174 117 174 C 122 174 126 173 126 167 Z"

    // viewBox 0 0 200 200, pivot for ear twitch = (100, 54)
    const val EARS =
        "M 47 64 C 41 41 44 19 54 16 C 65 13 78 28 85 44 Z " +
            "M 153 64 C 159 41 156 19 146 16 C 135 13 122 28 115 44 Z"

    // viewBox 0 0 200 200, pivot = (100, 54)
    const val EARS_INNER =
        "M 52 55 C 49 40 51 27 57 25 C 63 24 72 34 77 45 Z " +
            "M 148 55 C 151 40 149 27 143 25 C 137 24 128 34 123 45 Z"

    // viewBox 0 0 200 200, pivot for pointed dog ears = (100, 54)
    const val EARS_DOG_POINTED =
        "M 46 65 C 40 40 45 16 57 15 C 69 14 79 31 84 45 Z " +
            "M 154 65 C 160 40 155 16 143 15 C 131 14 121 31 116 45 Z"

    // viewBox 0 0 200 200, pivot = (100, 54)
    const val EARS_DOG_POINTED_INNER =
        "M 52 56 C 49 40 52 24 59 23 C 66 23 73 35 77 46 Z " +
            "M 148 56 C 151 40 148 24 141 23 C 134 23 127 35 123 46 Z"

    // viewBox 0 0 200 200, pivot for floppy dog ears = (100, 60)
    const val EARS_DOG_FLOPPY =
        "M 51 53 C 36 53 29 73 34 94 C 37 104 49 102 51 89 C 53 76 55 65 51 53 Z " +
            "M 149 53 C 164 53 171 73 166 94 C 163 104 151 102 149 89 C 147 76 145 65 149 53 Z"

    // viewBox 0 0 200 200, pivot for button/bat dog ears = (100, 56)
    const val EARS_DOG_BUTTON =
        "M 49 60 C 37 45 38 25 50 23 C 63 21 75 33 79 46 Z " +
            "M 151 60 C 163 45 162 25 150 23 C 137 21 125 33 121 46 Z"

    // viewBox 0 0 200 200, pivot for head tilt/bob = (100, 110)
    // Extra-soft rounded mochi-cheek chibi silhouette
    const val HEAD =
        "M 42 84 C 42 52 65 37 100 37 C 135 37 158 52 158 84 " +
            "C 158 106 138 117 100 117 C 62 117 42 106 42 84 Z"

    // viewBox 0 0 200 200, pivot = (100, 46)
    const val HEAD_HIGHLIGHT =
        "M 64 51 Q 100 39 136 51 Q 100 45 64 51 Z"

    // viewBox 0 0 200 200, pivot = (100, 97)
    // Plush peanut-shaped muzzle
    const val MUZZLE_PATCH =
        "M 79 97 C 79 88 90 85 100 88 C 110 85 121 88 121 97 " +
            "C 121 106 110 110 100 107 C 90 110 79 106 79 97 Z"

    // viewBox 0 0 200 200, pivot = (100, 62)
    const val MARKING_TABBY =
        "M 92 41 L 92 54 M 100 39 L 100 56 M 108 41 L 108 54 " +
            "M 46 79 L 58 82 M 48 88 L 60 89 " +
            "M 154 79 L 142 82 M 152 88 L 140 89"

    // viewBox 0 0 200 200, pivot = (100, 92)
    const val MARKING_SPOTS =
        "M 57 55 A 9.5 7.5 0 1 0 76 55 A 9.5 7.5 0 1 0 57 55 Z " +
            "M 129 61 A 7.5 6 0 1 0 144 61 A 7.5 6 0 1 0 129 61 Z " +
            "M 105 130 A 8.5 7 0 1 0 122 130 A 8.5 7 0 1 0 105 130 Z " +
            "M 78 142 A 6.5 5 0 1 0 91 142 A 6.5 5 0 1 0 78 142 Z"

    // viewBox 0 0 200 200, pivot = (100, 96)
    const val MARKING_PUG_MASK =
        "M 79 95 A 21 13.5 0 1 0 121 95 A 21 13.5 0 1 0 79 95 Z"

    // viewBox 0 0 200 200, pivot = (100, 93)
    const val CHEEKS =
        "M 49 93 A 9.5 5 0 1 0 68 93 A 9.5 5 0 1 0 49 93 Z " +
            "M 132 93 A 9.5 5 0 1 0 151 93 A 9.5 5 0 1 0 132 93 Z"

    // viewBox 0 0 200 200, pivot = (100, 90)
    const val CAT_WHISKERS =
        "M 44 86 Q 36 85 31 87 M 45 92 Q 36 93 31 95 " +
            "M 156 86 Q 164 85 169 87 M 155 92 Q 164 93 169 95"

    // viewBox 0 0 200 200, pivot = (100, 78)
    // Larger lower kawaii eyes closer to the muzzle
    const val EYES_OPEN =
        "M 64.5 78 A 10.5 11.5 0 1 0 85.5 78 A 10.5 11.5 0 1 0 64.5 78 Z " +
            "M 114.5 78 A 10.5 11.5 0 1 0 135.5 78 A 10.5 11.5 0 1 0 114.5 78 Z"

    const val EYES_OPEN_IRIS_CRESCENT =
        "M 67 81 A 8 7.5 0 0 0 83 81 A 8 4.4 0 0 1 67 81 Z " +
            "M 117 81 A 8 7.5 0 0 0 133 81 A 8 4.4 0 0 1 117 81 Z"

    const val EYES_OPEN_LASH =
        "M 62 72 Q 74 63 86 71 M 138 72 Q 126 63 114 71"

    // viewBox 0 0 200 200, pivot = (100, 75)
    const val EYES_OPEN_HIGHLIGHT =
        "M 66.5 72.5 A 3.8 4.1 0 1 0 74.1 72.5 A 3.8 4.1 0 1 0 66.5 72.5 Z " +
            "M 116.5 72.5 A 3.8 4.1 0 1 0 124.1 72.5 A 3.8 4.1 0 1 0 116.5 72.5 Z " +
            "M 77.5 82.5 A 1.7 1.7 0 1 0 80.9 82.5 A 1.7 1.7 0 1 0 77.5 82.5 Z " +
            "M 127.5 82.5 A 1.7 1.7 0 1 0 130.9 82.5 A 1.7 1.7 0 1 0 127.5 82.5 Z"

    // viewBox 0 0 200 200, pivot = (100, 79)
    const val EYES_CLOSED =
        "M 65 80 Q 75 87 85 80 M 115 80 Q 125 87 135 80"

    // viewBox 0 0 200 200, pivot = (100, 79)
    const val EYES_HAPPY =
        "M 65 81 Q 75 68 85 81 M 115 81 Q 125 68 135 81"

    // viewBox 0 0 200 200, pivot = (100, 79)
    const val EYES_SAD =
        "M 67 80 A 8.5 9.5 0 1 0 84 80 A 8.5 9.5 0 1 0 67 80 Z " +
            "M 116 80 A 8.5 9.5 0 1 0 133 80 A 8.5 9.5 0 1 0 116 80 Z"

    // viewBox 0 0 200 200, pivot = (100, 79)
    const val EYES_SAD_HIGHLIGHT =
        "M 69 75.5 A 3 3.4 0 1 0 75 75.5 A 3 3.4 0 1 0 69 75.5 Z " +
            "M 118 75.5 A 3 3.4 0 1 0 124 75.5 A 3 3.4 0 1 0 118 75.5 Z " +
            "M 76.5 83.5 A 1.5 1.5 0 1 0 79.5 83.5 A 1.5 1.5 0 1 0 76.5 83.5 Z " +
            "M 125.5 83.5 A 1.5 1.5 0 1 0 128.5 83.5 A 1.5 1.5 0 1 0 125.5 83.5 Z"

    // viewBox 0 0 200 200, pivot = (100, 68)
    const val EYES_SAD_BROWS =
        "M 65 70 L 85 66 M 135 70 L 115 66"

    // viewBox 0 0 200 200, pivot = (100, 78)
    const val EYES_ANGRY =
        "M 68 79 A 7.5 8.2 0 1 0 83 79 A 7.5 8.2 0 1 0 68 79 Z " +
            "M 117 79 A 7.5 8.2 0 1 0 132 79 A 7.5 8.2 0 1 0 117 79 Z"

    // viewBox 0 0 200 200, pivot = (100, 68)
    const val EYES_ANGRY_BROWS =
        "M 65 67 L 86 74 M 135 67 L 114 74"

    // viewBox 0 0 200 200, pivot = (100, 79)
    const val EYES_SLEEPY =
        "M 64 78 L 86 78 M 68 78 A 7.5 6.5 0 0 0 83 78 " +
            "M 114 78 L 136 78 M 117 78 A 7.5 6.5 0 0 0 132 78"

    // viewBox 0 0 200 200, pivot = (100, 90)
    const val NOSE =
        "M 95.5 89.5 Q 100 87 104.5 89.5 Q 102.2 93.8 100 93.8 Q 97.8 93.8 95.5 89.5 Z"

    // viewBox 0 0 200 200, pivot = (100, 90)
    const val NOSE_DOG =
        "M 93.5 88.5 Q 100 85 106.5 88.5 Q 104 94.5 100 94.5 Q 96 94.5 93.5 88.5 Z"

    // Tiny glossy nose highlight dot
    const val NOSE_HIGHLIGHT =
        "M 97.2 88.8 A 1.3 0.9 0 1 0 99.8 88.8 A 1.3 0.9 0 1 0 97.2 88.8 Z"

    // viewBox 0 0 200 200, pivot = (100, 98)
    const val MOUTH_NEUTRAL =
        "M 91 97 Q 95.5 102 100 96 Q 104.5 102 109 97"

    // viewBox 0 0 200 200, pivot = (100, 98)
    const val MOUTH_SMILE =
        "M 88.5 96 Q 94.8 105 100 96 Q 105.2 105 111.5 96"

    // Cute tiny happy tongue peek below MOUTH_SMILE
    const val MOUTH_SMILE_TONGUE =
        "M 95.5 100 Q 100 108.5 104.5 100 Z"

    // viewBox 0 0 200 200, pivot = (100, 100)
    const val MOUTH_OPEN =
        "M 92.5 96 Q 100 95 107.5 96 Q 106.5 107.5 100 107.5 Q 93.5 107.5 92.5 96 Z"

    // viewBox 0 0 200 200, pivot = (100, 100)
    const val MOUTH_FROWN =
        "M 91 102 Q 100 95 109 102"

    // viewBox 0 0 200 200, pivot = (100, 100)
    const val MOUTH_ANGRY =
        "M 91 101 L 96 97 L 100 101 L 104 97 L 109 101"

    // viewBox 0 0 200 200, pivot = (100, 100)
    const val MOUTH_CHEW =
        "M 95 100 A 5 4.2 0 1 0 105 100 A 5 4.2 0 1 0 95 100 Z"

    // viewBox 0 0 200 200, pivot = (168, 32)
    const val EFFECT_ZZZ =
        "M 155 36 L 165 36 L 155 46 L 165 46 " +
            "M 167 22 L 179 22 L 167 34 L 179 34 " +
            "M 178 10 L 191 10 L 178 22 L 191 22"

    // viewBox 0 0 200 200, pivot = (166, 36)
    const val EFFECT_HEART =
        "M 166 46 C 156 39 154 31 159 27 C 162 24 165 26 166 29 " +
            "C 167 26 170 24 173 27 C 178 31 176 39 166 46 Z"

    const val EFFECT_HEART_HIGHLIGHT =
        "M 159.5 30 A 1.4 1.4 0 1 0 162.3 30 A 1.4 1.4 0 1 0 159.5 30 Z"

    // viewBox 0 0 200 200, pivot = (38, 56)
    const val EFFECT_SWEAT =
        "M 38 46 C 43 54 44 60 38 63 C 32 60 33 54 38 46 Z"

    // viewBox 0 0 200 200, pivot = (100, 110)
    const val EFFECT_CRUMBS =
        "M 80 108 A 2.8 2.4 0 1 0 85.6 108 A 2.8 2.4 0 1 0 80 108 Z " +
            "M 114 109 A 2.6 2.2 0 1 0 119.2 109 A 2.6 2.2 0 1 0 114 109 Z " +
            "M 86 115 A 2 2 0 1 0 90 115 A 2 2 0 1 0 86 115 Z " +
            "M 110 115 A 2.2 1.8 0 1 0 114.4 115 A 2.2 1.8 0 1 0 110 115 Z"

    // viewBox 0 0 200 200, pivot = (100, 44)
    const val EFFECT_SPARKLE =
        "M 34 26 Q 34 34 42 34 Q 34 34 34 42 Q 34 34 26 34 Q 34 34 34 26 Z " +
            "M 166 52 Q 166 58 172 58 Q 166 58 166 64 Q 166 58 160 58 Q 166 58 166 52 Z"

    // viewBox 0 0 200 200, pivot = (100, 80)
    const val EFFECT_BUBBLES =
        "M 32 74 A 8 8 0 1 0 48 74 A 8 8 0 1 0 32 74 Z " +
            "M 152 66 A 10 10 0 1 0 172 66 A 10 10 0 1 0 152 66 Z " +
            "M 144 94 A 6 6 0 1 0 156 94 A 6 6 0 1 0 144 94 Z " +
            "M 42 104 A 5 5 0 1 0 52 104 A 5 5 0 1 0 42 104 Z"

    const val EFFECT_BUBBLES_HIGHLIGHT =
        "M 35 71 A 1.8 1.8 0 1 0 38.6 71 A 1.8 1.8 0 1 0 35 71 Z " +
            "M 156 62 A 2.2 2.2 0 1 0 160.4 62 A 2.2 2.2 0 1 0 156 62 Z"

    // viewBox 0 0 200 200, pivot = (160, 32)
    const val EFFECT_ANGRY =
        "M 153 26 Q 158 31 153 36 M 165 26 Q 160 31 165 36 " +
            "M 154 23 Q 159 28 164 23 M 154 39 Q 159 34 164 39"
}
