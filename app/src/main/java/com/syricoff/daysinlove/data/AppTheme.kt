package com.syricoff.daysinlove.data

/**
 * Represents the complete theme configuration for the app
 */
data class AppTheme(
    val themeMode: ThemeMode,
    val colorScheme: ColorSchemeType
) {
    companion object {
        fun default() = AppTheme(
            themeMode = ThemeMode.SYSTEM,
            colorScheme = ColorSchemeType.MONET
        )
    }
}

/**
 * Theme mode options for the app
 */
enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    PITCH_BLACK("Pitch Black")
}

/**
 * Color scheme options for the app
 */
enum class ColorSchemeType(val displayName: String) {
    MONET("Material You"),
    BLUE("Blue"),
    GREEN("Green"),
    RED("Red"),
    PURPLE("Purple"),
    PINK("Pink")
}
