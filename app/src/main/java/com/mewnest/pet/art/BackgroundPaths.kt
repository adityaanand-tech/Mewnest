package com.mewnest.pet.art

import androidx.compose.ui.graphics.Color

/**
 * SVG path data (`200x300` viewBox) for cozy illustrated day and night playground backgrounds.
 */
object BackgroundPaths {
    const val VIEWBOX_WIDTH = 200f
    const val VIEWBOX_HEIGHT = 300f

    // Rolling meadow hills
    const val HILLS_BACK =
        "M 0 144 Q 55 122 108 140 Q 158 156 200 134 L 200 300 L 0 300 Z"
    const val HILLS_FRONT =
        "M 0 162 Q 68 148 132 164 Q 170 174 200 160 L 200 300 L 0 300 Z"

    // Cozy garden fence rails & pickets along horizon
    const val FENCE_RAILS =
        "M 0 146 L 200 146 L 200 151 L 0 151 Z M 0 158 L 200 158 L 200 163 L 0 163 Z"
    const val FENCE_POSTS =
        "M 10 138 Q 14 132 18 138 L 18 168 L 10 168 Z " +
            "M 42 138 Q 46 132 50 138 L 50 168 L 42 168 Z " +
            "M 74 138 Q 78 132 82 138 L 82 168 L 74 168 Z " +
            "M 118 138 Q 122 132 126 138 L 126 168 L 118 168 Z " +
            "M 150 138 Q 154 132 158 138 L 158 168 L 150 168 Z " +
            "M 182 138 Q 186 132 190 138 L 190 168 L 182 168 Z"

    // Cozy sandy/cream play-mat where the pet roams + stitched outer rim
    const val PLAY_MAT_RIM =
        "M 22 183 Q 100 172 178 183 Q 189 226 178 271 Q 100 282 22 271 Q 11 226 22 183 Z"
    const val PLAY_MAT =
        "M 26 186 Q 100 176 174 186 Q 184 226 174 268 Q 100 278 26 268 Q 16 226 26 186 Z"

    // Scattered meadow wildflowers for cozy garden detail
    const val MEADOW_FLOWERS =
        "M 16 178 A 3 2.4 0 1 0 22 178 A 3 2.4 0 1 0 16 178 Z " +
            "M 180 174 A 3 2.4 0 1 0 186 174 A 3 2.4 0 1 0 180 174 Z " +
            "M 22 282 A 3.2 2.6 0 1 0 28.4 282 A 3.2 2.6 0 1 0 22 282 Z " +
            "M 170 284 A 3.2 2.6 0 1 0 176.4 284 A 3.2 2.6 0 1 0 170 284 Z"

    // Day sky elements: sun + halo + two fluffy clouds
    const val DAY_SUN_HALO =
        "M 140 44 A 26 26 0 1 0 192 44 A 26 26 0 1 0 140 44 Z"
    const val DAY_SUN =
        "M 148 44 A 18 18 0 1 0 184 44 A 18 18 0 1 0 148 44 Z"
    const val DAY_CLOUDS =
        "M 20 58 A 10 9 0 0 1 36 50 A 13 11 0 0 1 60 52 A 9 8 0 0 1 70 64 L 20 64 Z " +
            "M 102 78 A 8 7 0 0 1 116 72 A 10 9 0 0 1 134 74 A 8 7 0 0 1 142 84 L 102 84 Z"

    // Night sky elements: crescent moon + star sparkles
    const val NIGHT_MOON =
        "M 172 24 C 154 24 146 40 153 54 C 160 66 176 66 184 56 " +
            "C 172 60 162 52 162 40 C 162 32 166 26 172 24 Z"
    const val NIGHT_STARS =
        "M 34 32 Q 34 37 39 37 Q 34 37 34 42 Q 34 37 29 37 Q 34 37 34 32 Z " +
            "M 76 52 Q 76 56 80 56 Q 76 56 76 60 Q 76 56 72 56 Q 76 56 76 52 Z " +
            "M 118 28 Q 118 33 123 33 Q 118 33 118 38 Q 118 33 113 33 Q 118 33 118 28 Z " +
            "M 52 84 Q 52 87 55 87 Q 52 87 52 90 Q 52 87 49 87 Q 52 87 52 84 Z " +
            "M 134 68 Q 134 71 137 71 Q 134 71 134 74 Q 134 71 131 71 Q 134 71 134 68 Z"

    // Day palette
    val DaySkyTop = Color(0xFFCDE9FF)
    val DaySkyBottom = Color(0xFFFFF6E3)
    val DaySun = Color(0xFFFFD166)
    val DaySunHalo = Color(0x55FFE699)
    val DayCloud = Color(0xFFFFFFFF)
    val DayHillBack = Color(0xFFBAE09B)
    val DayHillFront = Color(0xFFD2ECC0)
    val DayFence = Color(0xFFDAB68C)
    val DayFencePost = Color(0xFFE7C7A1)
    val DayMat = Color(0xFFF9E5C8)

    // Night palette
    val NightSkyTop = Color(0xFF1A2140)
    val NightSkyBottom = Color(0xFF2D3963)
    val NightMoon = Color(0xFFFFE699)
    val NightStar = Color(0xFFFFF8D6)
    val NightHillBack = Color(0xFF24304E)
    val NightHillFront = Color(0xFF2F3E62)
    val NightFence = Color(0xFF3E4C6E)
    val NightMat = Color(0xFF39486E)
}
