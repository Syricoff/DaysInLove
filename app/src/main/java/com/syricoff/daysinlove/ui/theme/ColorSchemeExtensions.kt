package com.syricoff.daysinlove.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Ensures static palettes include the full MD3 expressive surface container scale.
 */
fun ColorScheme.enrichWithSurfaceContainers(isDark: Boolean): ColorScheme {
    if (surfaceContainer != surface) return this

    val mixTarget = if (isDark) onSurface else onSurface
    val step = if (isDark) 0.07f else 0.035f

    return copy(
        surfaceContainerLowest = surface,
        surfaceContainerLow = lerp(surface, mixTarget, step),
        surfaceContainer = lerp(surface, mixTarget, step * 2f),
        surfaceContainerHigh = lerp(surface, mixTarget, step * 3f),
        surfaceContainerHighest = lerp(surface, mixTarget, step * 4f),
        surfaceDim = lerp(background, surface, 0.5f),
        surfaceBright = lerp(surface, mixTarget, if (isDark) 0.1f else 0.05f)
    )
}
