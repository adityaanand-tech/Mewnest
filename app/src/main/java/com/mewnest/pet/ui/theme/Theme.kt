package com.mewnest.pet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = PeachFur,
    onPrimary = CocoaOutline,
    secondary = SunAccent,
    onSecondary = CocoaOutline,
    tertiary = CoralCheek,
    background = WarmCream,
    onBackground = DeepCocoa,
    surface = WarmSand,
    onSurface = DeepCocoa
)

@Composable
fun MewnestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = MewnestTypography,
        content = content
    )
}
