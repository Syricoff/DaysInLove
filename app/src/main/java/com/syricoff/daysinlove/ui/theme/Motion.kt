package com.syricoff.daysinlove.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** App-wide motion tokens aligned with Material 3 Expressive emphasized motion. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val AppMotionScheme: MotionScheme = MotionScheme.expressive()

val LocalAppMotion = staticCompositionLocalOf { AppMotionScheme }

object AppMotion {
    val colorSpring = spring<androidx.compose.ui.graphics.Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    val toolbarSpring = spring<androidx.compose.ui.unit.Dp>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    val toolbarTween = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)

    const val navEnterDurationMs = 400
    const val navExitDurationMs = 200
    const val navScale = 0.92f
}

fun appNavEnterTransition() = fadeIn(
    animationSpec = tween(AppMotion.navEnterDurationMs, easing = FastOutSlowInEasing)
) + scaleIn(
    initialScale = AppMotion.navScale,
    animationSpec = tween(AppMotion.navEnterDurationMs, easing = FastOutSlowInEasing)
)

fun appNavExitTransition() = fadeOut(
    animationSpec = tween(AppMotion.navExitDurationMs, easing = FastOutSlowInEasing)
) + scaleOut(
    targetScale = AppMotion.navScale,
    animationSpec = tween(AppMotion.navExitDurationMs, easing = FastOutSlowInEasing)
)

/** Bottom padding for content above the floating toolbar. */
val FloatingToolbarBottomPadding = 112.dp

/** FAB offset above the floating toolbar on calendar. */
val FloatingToolbarFabPadding = 80.dp
