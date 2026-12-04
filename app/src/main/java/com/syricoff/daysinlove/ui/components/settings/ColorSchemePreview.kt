package com.syricoff.daysinlove.ui.components.settings

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.ui.theme.getStaticColorScheme

data class ColorSchemePreview(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val container: Color,
    val onContainer: Color
)

/**
 * Derives swatch colors from the real scheme definitions so the picker always
 * matches what the app will apply, in both light and dark modes.
 */
fun previewColorsFor(
    type: ColorSchemeType,
    dynamicScheme: ColorScheme? = null,
    isDark: Boolean = false
): ColorSchemePreview {
    if (type == ColorSchemeType.MONET) {
        val scheme = dynamicScheme
        return ColorSchemePreview(
            primary = scheme?.primary ?: Color(0xFF6750A4),
            secondary = scheme?.secondary ?: Color(0xFF625B71),
            tertiary = scheme?.tertiary ?: Color(0xFF7D5260),
            container = scheme?.primaryContainer ?: Color(0xFFEADDFF),
            onContainer = scheme?.onPrimaryContainer ?: Color(0xFF21005D)
        )
    }

    val scheme = getStaticColorScheme(type, isDark)
    return ColorSchemePreview(
        primary = scheme.primary,
        secondary = scheme.secondary,
        tertiary = scheme.tertiary,
        container = scheme.primaryContainer,
        onContainer = scheme.onPrimaryContainer
    )
}

val settingsColorSchemeTypes = listOf(
    ColorSchemeType.MONET,
    ColorSchemeType.BLUE,
    ColorSchemeType.GREEN,
    ColorSchemeType.RED,
    ColorSchemeType.PURPLE,
    ColorSchemeType.PINK
)
