package com.syricoff.daysinlove

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.data.AppTheme
import com.syricoff.daysinlove.ui.screens.CalendarScreen
import com.syricoff.daysinlove.ui.screens.HomeScreen
import com.syricoff.daysinlove.ui.screens.SettingsScreen
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme

/** Main activity with navigation system Requirements: 1.1, 1.2, 1.3, 1.4, 1.5 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display - Requirement 1.3
        enableEdgeToEdge()

        setContent {
            // Initialize AppPreferences for theme state management
            val appPreferences = remember { AppPreferences(this) }
            // Use null as initial to prevent theme flash - wait for actual preferences to load
            val themeState by appPreferences.themeFlow.collectAsState(initial = null)

            // Only show content after theme is loaded to prevent flash
            themeState?.let { theme ->
                // Apply theme with reactive updates
                DaysInLoveTheme(appTheme = theme) {
                    val widgetId = intent?.getIntExtra("widget_id", -1)?.takeIf { it != -1 }
                    MainNavigation(appPreferences = appPreferences, initialWidgetId = widgetId)
                }
            }
        }
    }
}

/**
 * Main navigation composable with adaptive navigation suite Requirements: 1.1, 1.2, 1.4, 1.5
 * Uses NavigationSuiteScaffold for adaptive navigation (NavigationBar/Rail/Drawer)
 */
@Composable
fun MainNavigation(
    appPreferences: AppPreferences,
    initialWidgetId: Int? = null
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationSuiteScaffold(
            modifier = Modifier.fillMaxSize(),
            navigationSuiteItems = {
                // Home navigation item
                val isHomeSelected = currentDestination?.hierarchy?.any { it.route == "home" } == true
                item(
                        icon = { 
                            Icon(
                                if (isHomeSelected) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = stringResource(R.string.nav_home)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_home)) },
                        selected = isHomeSelected,
                        onClick = {
                            // Navigate to home with proper back stack management - Requirement 1.2
                            navController.navigate("home") {
                                // Pop up to the start destination to avoid building up a large
                                // back stack
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item -
                                // Requirement 1.4
                                restoreState = true
                            }
                        }
                )

                // Calendar navigation item
                val isCalendarSelected = currentDestination?.hierarchy?.any { it.route == "calendar" } == true
                item(
                        icon = {
                            Icon(
                                if (isCalendarSelected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
                                contentDescription = stringResource(R.string.nav_calendar)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_calendar)) },
                        selected = isCalendarSelected,
                        onClick = {
                            navController.navigate("calendar") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                )

                // Settings navigation item
                val isSettingsSelected = currentDestination?.hierarchy?.any { it.route == "settings" } == true
                item(
                        icon = {
                            Icon(
                                if (isSettingsSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.nav_settings)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_settings)) },
                        selected = isSettingsSelected,
                        onClick = {
                            // Navigate to settings with proper back stack management -
                            // Requirement 1.2
                            navController.navigate("settings") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                )
            }
    ) {
        // Navigation host with routes - Requirement 1.2
        // Requirement 10.1: Material Design 3 motion patterns for navigation transitions
        NavHost(
                navController = navController,
                startDestination = "home",
                enterTransition = {
                    // MD3 emphasized decelerate: fade + subtle scale
                    fadeIn(
                        animationSpec = tween(400, easing = FastOutSlowInEasing)
                    ) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = tween(400, easing = FastOutSlowInEasing)
                    )
                },
                exitTransition = {
                    // MD3 emphasized accelerate: fade out + slight scale down
                    fadeOut(
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    )
                },
                popEnterTransition = {
                    // Same as enter for back navigation
                    fadeIn(
                        animationSpec = tween(400, easing = FastOutSlowInEasing)
                    ) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = tween(400, easing = FastOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    // Same as exit for back navigation
                    fadeOut(
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    )
                }
        ) {
            composable("home") {
                // HomeScreen - Requirements 2.1, 2.2, 2.3, 2.4, 2.5
                HomeScreen(appPreferences = appPreferences, initialWidgetId = initialWidgetId)
            }
            composable("calendar") {
                // CalendarScreen - Important dates and notes
                CalendarScreen(appPreferences = appPreferences)
            }
            composable("settings") {
                // SettingsScreen - Requirements 5.1, 6.1, 8.1
                SettingsScreen(appPreferences = appPreferences)
            }
        }
    }
}


