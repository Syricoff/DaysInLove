package com.syricoff.daysinlove

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.data.AppTheme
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
            val themeState by appPreferences.themeFlow.collectAsState(initial = AppTheme.default())

            // Apply theme with reactive updates
            DaysInLoveTheme(appTheme = themeState) {
                val widgetId = intent?.getIntExtra("widget_id", -1)?.takeIf { it != -1 }
                MainNavigation(appPreferences = appPreferences, initialWidgetId = widgetId)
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
                item(
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected =
                                currentDestination?.hierarchy?.any { it.route == "home" } == true,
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

                // Settings navigation item
                item(
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        selected =
                                currentDestination?.hierarchy?.any { it.route == "settings" } ==
                                        true,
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
                    // Fade in with slide from right
                    fadeIn(
                        animationSpec = tween(300, easing = EaseIn)
                    ) + slideIntoContainer(
                        animationSpec = tween(300, easing = EaseIn),
                        towards = AnimatedContentTransitionScope.SlideDirection.Start
                    )
                },
                exitTransition = {
                    // Fade out with slide to left
                    fadeOut(
                        animationSpec = tween(300, easing = EaseOut)
                    ) + slideOutOfContainer(
                        animationSpec = tween(300, easing = EaseOut),
                        towards = AnimatedContentTransitionScope.SlideDirection.Start
                    )
                },
                popEnterTransition = {
                    // Fade in with slide from left (back navigation)
                    fadeIn(
                        animationSpec = tween(300, easing = EaseIn)
                    ) + slideIntoContainer(
                        animationSpec = tween(300, easing = EaseIn),
                        towards = AnimatedContentTransitionScope.SlideDirection.End
                    )
                },
                popExitTransition = {
                    // Fade out with slide to right (back navigation)
                    fadeOut(
                        animationSpec = tween(300, easing = EaseOut)
                    ) + slideOutOfContainer(
                        animationSpec = tween(300, easing = EaseOut),
                        towards = AnimatedContentTransitionScope.SlideDirection.End
                    )
                }
        ) {
            composable("home") {
                // HomeScreen - Requirements 2.1, 2.2, 2.3, 2.4, 2.5
                HomeScreen(initialWidgetId = initialWidgetId)
            }
            composable("settings") {
                // SettingsScreen - Requirements 5.1, 6.1, 8.1
                SettingsScreen(appPreferences = appPreferences)
            }
        }
    }
}


