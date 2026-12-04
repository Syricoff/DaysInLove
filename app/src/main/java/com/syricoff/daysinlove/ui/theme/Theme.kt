package com.syricoff.daysinlove.ui.theme

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.syricoff.daysinlove.data.AppTheme
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.ThemeMode

// Blue Color Schemes
private val LightBlueScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF535F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F7),
    onSecondaryContainer = Color(0xFF101C2B),
    tertiary = Color(0xFF6B5778),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF2DAFF),
    onTertiaryContainer = Color(0xFF251431),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFDFCFF),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFDFCFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFDFE2EB),
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C7CF),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2F3033),
    inverseOnSurface = Color(0xFFF1F0F4),
    inversePrimary = Color(0xFF9ECAFF)
)

private val DarkBlueScheme = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F7),
    tertiary = Color(0xFFD6BEE4),
    onTertiary = Color(0xFF3B2948),
    tertiaryContainer = Color(0xFF52405F),
    onTertiaryContainer = Color(0xFFF2DAFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1C1E),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF1A1C1E),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C7CF),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE2E2E6),
    inverseOnSurface = Color(0xFF2F3033),
    inversePrimary = Color(0xFF0061A4)
)

// Green Color Schemes
private val LightGreenScheme = lightColorScheme(
    primary = Color(0xFF006E1C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF96F990),
    onPrimaryContainer = Color(0xFF002204),
    secondary = Color(0xFF526350),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E8D0),
    onSecondaryContainer = Color(0xFF101F10),
    tertiary = Color(0xFF39656B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBCEBF2),
    onTertiaryContainer = Color(0xFF001F23),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFCFDF7),
    onBackground = Color(0xFF1A1C19),
    surface = Color(0xFFFCFDF7),
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFDEE5D9),
    onSurfaceVariant = Color(0xFF424940),
    outline = Color(0xFF72796F),
    outlineVariant = Color(0xFFC2C9BD),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2F312D),
    inverseOnSurface = Color(0xFFF1F1EB),
    inversePrimary = Color(0xFF7ADC77)
)

private val DarkGreenScheme = darkColorScheme(
    primary = Color(0xFF7ADC77),
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF005313),
    onPrimaryContainer = Color(0xFF96F990),
    secondary = Color(0xFFB9CCB5),
    onSecondary = Color(0xFF243424),
    secondaryContainer = Color(0xFF3A4B39),
    onSecondaryContainer = Color(0xFFD5E8D0),
    tertiary = Color(0xFFA1CED5),
    onTertiary = Color(0xFF00363C),
    tertiaryContainer = Color(0xFF1F4D53),
    onTertiaryContainer = Color(0xFFBCEBF2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1C19),
    onBackground = Color(0xFFE2E3DD),
    surface = Color(0xFF1A1C19),
    onSurface = Color(0xFFE2E3DD),
    surfaceVariant = Color(0xFF424940),
    onSurfaceVariant = Color(0xFFC2C9BD),
    outline = Color(0xFF8C9388),
    outlineVariant = Color(0xFF424940),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE2E3DD),
    inverseOnSurface = Color(0xFF2F312D),
    inversePrimary = Color(0xFF006E1C)
)

// Red Color Schemes
private val LightRedScheme = lightColorScheme(
    primary = Color(0xFFBF0031),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF40000A),
    secondary = Color(0xFF775656),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDAD9),
    onSecondaryContainer = Color(0xFF2C1516),
    tertiary = Color(0xFF755A2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDAF),
    onTertiaryContainer = Color(0xFF281800),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF201A1A),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF201A1A),
    surfaceVariant = Color(0xFFF4DDDD),
    onSurfaceVariant = Color(0xFF524343),
    outline = Color(0xFF857373),
    outlineVariant = Color(0xFFD7C1C1),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF362F2F),
    inverseOnSurface = Color(0xFFFBEEED),
    inversePrimary = Color(0xFFFFB3B4)
)

private val DarkRedScheme = darkColorScheme(
    primary = Color(0xFFFFB3B4),
    onPrimary = Color(0xFF680016),
    primaryContainer = Color(0xFF920023),
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = Color(0xFFE6BDBC),
    onSecondary = Color(0xFF44292A),
    secondaryContainer = Color(0xFF5D3F3F),
    onSecondaryContainer = Color(0xFFFFDAD9),
    tertiary = Color(0xFFE5C18D),
    onTertiary = Color(0xFF422C05),
    tertiaryContainer = Color(0xFF5B421A),
    onTertiaryContainer = Color(0xFFFFDDAF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF201A1A),
    onBackground = Color(0xFFECE0DF),
    surface = Color(0xFF201A1A),
    onSurface = Color(0xFFECE0DF),
    surfaceVariant = Color(0xFF524343),
    onSurfaceVariant = Color(0xFFD7C1C1),
    outline = Color(0xFF9F8C8C),
    outlineVariant = Color(0xFF524343),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFECE0DF),
    inverseOnSurface = Color(0xFF362F2F),
    inversePrimary = Color(0xFFBF0031)
)

// Purple Color Schemes
private val LightPurpleScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF313033),
    inverseOnSurface = Color(0xFFF4EFF4),
    inversePrimary = Color(0xFFD0BCFF)
)

private val DarkPurpleScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE6E1E5),
    inverseOnSurface = Color(0xFF313033),
    inversePrimary = Color(0xFF6750A4)
)

// Pink Color Schemes (soft pink / rose tones)
private val LightPinkScheme = lightColorScheme(
    primary = Color(0xFFD8628E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9E8),
    onPrimaryContainer = Color(0xFF3D0023),
    secondary = Color(0xFF9C6B7C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E8),
    onSecondaryContainer = Color(0xFF3D1D2A),
    tertiary = Color(0xFF7D6B5C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE0CF),
    onTertiaryContainer = Color(0xFF2E1B0F),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF22191C),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF22191C),
    surfaceVariant = Color(0xFFF6DEE5),
    onSurfaceVariant = Color(0xFF544349),
    outline = Color(0xFF867379),
    outlineVariant = Color(0xFFD9C2C9),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF382E31),
    inverseOnSurface = Color(0xFFFCEEF0),
    inversePrimary = Color(0xFFFFB0CB)
)

private val DarkPinkScheme = darkColorScheme(
    primary = Color(0xFFFFB0CB),
    onPrimary = Color(0xFF5D1039),
    primaryContainer = Color(0xFF7B2950),
    onPrimaryContainer = Color(0xFFFFD9E8),
    secondary = Color(0xFFEBB8C9),
    onSecondary = Color(0xFF4A2535),
    secondaryContainer = Color(0xFF643B4B),
    onSecondaryContainer = Color(0xFFFFD9E8),
    tertiary = Color(0xFFE8C5B4),
    onTertiary = Color(0xFF453426),
    tertiaryContainer = Color(0xFF5D4A3C),
    onTertiaryContainer = Color(0xFFFFE0CF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1114),
    onBackground = Color(0xFFF0DEE2),
    surface = Color(0xFF1A1114),
    onSurface = Color(0xFFF0DEE2),
    surfaceVariant = Color(0xFF544349),
    onSurfaceVariant = Color(0xFFD9C2C9),
    outline = Color(0xFFA18C93),
    outlineVariant = Color(0xFF544349),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFF0DEE2),
    inverseOnSurface = Color(0xFF382E31),
    inversePrimary = Color(0xFFD8628E)
)

/**
 * Selects the appropriate static color scheme based on type and theme mode
 * 
 * @param type The color scheme type to use
 * @param isDark Whether to use dark theme variant
 * @return The corresponding ColorScheme
 */
fun getStaticColorScheme(type: ColorSchemeType, isDark: Boolean): ColorScheme {
    val scheme = when (type) {
        ColorSchemeType.BLUE -> if (isDark) DarkBlueScheme else LightBlueScheme
        ColorSchemeType.GREEN -> if (isDark) DarkGreenScheme else LightGreenScheme
        ColorSchemeType.RED -> if (isDark) DarkRedScheme else LightRedScheme
        ColorSchemeType.PURPLE -> if (isDark) DarkPurpleScheme else LightPurpleScheme
        ColorSchemeType.PINK -> if (isDark) DarkPinkScheme else LightPinkScheme
        ColorSchemeType.MONET -> if (isDark) darkColorScheme() else lightColorScheme()
    }
    return scheme.enrichWithSurfaceContainers(isDark)
}

/**
 * App theme with Inter font family and Material Design 3 colors
 * Supports both dynamic colors (Material You/Monet on Android 12+) and static color schemes
 * Requirement 10.2: Smooth transitions for theme and color changes
 * 
 * @param appTheme The complete theme configuration including mode and color scheme
 * @param content The composable content
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DaysInLoveTheme(
    appTheme: AppTheme,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    
    // Determine if dark theme should be used
    val isDarkTheme = when (appTheme.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.PITCH_BLACK -> true
    }
    
    // Select color scheme based on configuration
    var targetColorScheme = when {
        appTheme.colorScheme == ColorSchemeType.MONET -> {
            // minSdk is 34, so dynamic colors are always available
            if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            // Use static color schemes
            getStaticColorScheme(appTheme.colorScheme, isDarkTheme)
        }
    }
    
    // Apply Pitch Black adjustments if needed
    if (appTheme.themeMode == ThemeMode.PITCH_BLACK) {
        targetColorScheme = targetColorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF121212),
            surfaceContainer = Color(0xFF1E1E1E),
            surfaceContainerHigh = Color(0xFF2C2C2C),
            surfaceContainerHighest = Color(0xFF333333)
        )
    }

    // Requirement 10.2: Animate color transitions smoothly
    val animatedColorScheme = animateColorScheme(targetColorScheme)

    // Activities own edge-to-edge configuration. Keeping it out of the theme
    // makes nested theme previews (settings / widget config) side-effect free.
    MaterialExpressiveTheme(
        colorScheme = animatedColorScheme,
        motionScheme = AppMotionScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}


/**
 * Animates color scheme transitions for smooth theme and color changes
 * Requirement 10.2: Smooth transitions for theme and color changes
 * 
 * @param targetScheme The target color scheme to animate to
 * @return An animated ColorScheme with smooth color transitions
 */
@Composable
private fun animateColorScheme(targetScheme: ColorScheme): ColorScheme {
    val transition = updateTransition(targetScheme, label = "colorScheme")
    
    val animationSpec = AppMotion.colorSpring
    
    val primary by transition.animateColor(transitionSpec = { animationSpec }, label = "primary") { it.primary }
    val onPrimary by transition.animateColor(transitionSpec = { animationSpec }, label = "onPrimary") { it.onPrimary }
    val primaryContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "primaryContainer") { it.primaryContainer }
    val onPrimaryContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "onPrimaryContainer") { it.onPrimaryContainer }
    val secondary by transition.animateColor(transitionSpec = { animationSpec }, label = "secondary") { it.secondary }
    val onSecondary by transition.animateColor(transitionSpec = { animationSpec }, label = "onSecondary") { it.onSecondary }
    val secondaryContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "secondaryContainer") { it.secondaryContainer }
    val onSecondaryContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "onSecondaryContainer") { it.onSecondaryContainer }
    val tertiary by transition.animateColor(transitionSpec = { animationSpec }, label = "tertiary") { it.tertiary }
    val onTertiary by transition.animateColor(transitionSpec = { animationSpec }, label = "onTertiary") { it.onTertiary }
    val tertiaryContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "tertiaryContainer") { it.tertiaryContainer }
    val onTertiaryContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "onTertiaryContainer") { it.onTertiaryContainer }
    val error by transition.animateColor(transitionSpec = { animationSpec }, label = "error") { it.error }
    val onError by transition.animateColor(transitionSpec = { animationSpec }, label = "onError") { it.onError }
    val errorContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "errorContainer") { it.errorContainer }
    val onErrorContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "onErrorContainer") { it.onErrorContainer }
    val background by transition.animateColor(transitionSpec = { animationSpec }, label = "background") { it.background }
    val onBackground by transition.animateColor(transitionSpec = { animationSpec }, label = "onBackground") { it.onBackground }
    val surface by transition.animateColor(transitionSpec = { animationSpec }, label = "surface") { it.surface }
    val onSurface by transition.animateColor(transitionSpec = { animationSpec }, label = "onSurface") { it.onSurface }
    val surfaceVariant by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceVariant") { it.surfaceVariant }
    val onSurfaceVariant by transition.animateColor(transitionSpec = { animationSpec }, label = "onSurfaceVariant") { it.onSurfaceVariant }
    val outline by transition.animateColor(transitionSpec = { animationSpec }, label = "outline") { it.outline }
    val outlineVariant by transition.animateColor(transitionSpec = { animationSpec }, label = "outlineVariant") { it.outlineVariant }
    val scrim by transition.animateColor(transitionSpec = { animationSpec }, label = "scrim") { it.scrim }
    val inverseSurface by transition.animateColor(transitionSpec = { animationSpec }, label = "inverseSurface") { it.inverseSurface }
    val inverseOnSurface by transition.animateColor(transitionSpec = { animationSpec }, label = "inverseOnSurface") { it.inverseOnSurface }
    val inversePrimary by transition.animateColor(transitionSpec = { animationSpec }, label = "inversePrimary") { it.inversePrimary }
    val surfaceTint by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceTint") { it.surfaceTint }
    val surfaceBright by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceBright") { it.surfaceBright }
    val surfaceDim by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceDim") { it.surfaceDim }
    val surfaceContainer by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceContainer") { it.surfaceContainer }
    val surfaceContainerHigh by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceContainerHigh") { it.surfaceContainerHigh }
    val surfaceContainerHighest by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceContainerHighest") { it.surfaceContainerHighest }
    val surfaceContainerLow by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceContainerLow") { it.surfaceContainerLow }
    val surfaceContainerLowest by transition.animateColor(transitionSpec = { animationSpec }, label = "surfaceContainerLowest") { it.surfaceContainerLowest }
    
    return ColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
        primaryFixed = targetScheme.primaryFixed,
        primaryFixedDim = targetScheme.primaryFixedDim,
        onPrimaryFixed = targetScheme.onPrimaryFixed,
        onPrimaryFixedVariant = targetScheme.onPrimaryFixedVariant,
        secondaryFixed = targetScheme.secondaryFixed,
        secondaryFixedDim = targetScheme.secondaryFixedDim,
        onSecondaryFixed = targetScheme.onSecondaryFixed,
        onSecondaryFixedVariant = targetScheme.onSecondaryFixedVariant,
        tertiaryFixed = targetScheme.tertiaryFixed,
        tertiaryFixedDim = targetScheme.tertiaryFixedDim,
        onTertiaryFixed = targetScheme.onTertiaryFixed,
        onTertiaryFixedVariant = targetScheme.onTertiaryFixedVariant,
    )
}

/**
 * Legacy overload for backward compatibility
 * 
 * @param darkTheme Whether to use dark theme
 * @param dynamicColor Whether to use dynamic colors (Android 12+)
 * @param content The composable content
 */
@Composable
fun DaysInLoveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val appTheme = AppTheme(
        themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
        colorScheme = if (dynamicColor) ColorSchemeType.MONET else ColorSchemeType.RED
    )
    
    DaysInLoveTheme(appTheme = appTheme, content = content)
}
