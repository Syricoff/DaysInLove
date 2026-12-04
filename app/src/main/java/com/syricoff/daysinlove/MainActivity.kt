package com.syricoff.daysinlove

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.syricoff.daysinlove.data.AppContainer
import com.syricoff.daysinlove.ui.components.toolbar.FloatingBottomToolbar
import com.syricoff.daysinlove.ui.components.toolbar.ToolbarItem
import com.syricoff.daysinlove.ui.navigation.CalendarBadgeState
import com.syricoff.daysinlove.ui.navigation.EXTRA_WIDGET_ID
import com.syricoff.daysinlove.ui.navigation.WidgetLaunchRequest
import com.syricoff.daysinlove.ui.screens.CalendarScreen
import com.syricoff.daysinlove.ui.screens.HomeScreen
import com.syricoff.daysinlove.ui.screens.SettingsScreen
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme
import com.syricoff.daysinlove.ui.theme.appNavEnterTransition
import com.syricoff.daysinlove.ui.theme.appNavExitTransition
import com.syricoff.daysinlove.widget.WidgetUpdater

/** Main activity with navigation system. Requirements: 1.1, 1.2, 1.3, 1.4, 1.5 */
class MainActivity : ComponentActivity() {

    private val widgetLaunchRequest = mutableStateOf<WidgetLaunchRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        widgetLaunchRequest.value = intent.toWidgetLaunchRequest()

        enableEdgeToEdge()

        setContent {
            val container = (application as DaysInLoveApp).container
            val themeState by container.appPreferences.themeFlow
                .collectAsStateWithLifecycle(initialValue = null)

            themeState?.let { theme ->
                DaysInLoveTheme(appTheme = theme) {
                    MainNavigation(
                        container = container,
                        widgetLaunchRequest = widgetLaunchRequest.value
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.toWidgetLaunchRequest()?.let { widgetLaunchRequest.value = it }
    }

    override fun onStart() {
        super.onStart()
        // Covers wallpaper changes that happened while the process was not
        // running: re-rendering re-resolves the Material You palette.
        WidgetUpdater.requestUpdate(this)
    }
}

private fun Intent.toWidgetLaunchRequest(): WidgetLaunchRequest? {
    val widgetId = getIntExtra(EXTRA_WIDGET_ID, -1)
    return widgetId.takeIf { it > 0 }?.let(::WidgetLaunchRequest)
}

/**
 * Main navigation composable with floating bottom toolbar.
 */
@Composable
fun MainNavigation(
    container: AppContainer,
    widgetLaunchRequest: WidgetLaunchRequest? = null
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val hasCalendarBadge by CalendarBadgeState.hasTodayEvents.collectAsStateWithLifecycle()

    val navItems = listOf(
        ToolbarItem(
            "home",
            Icons.Filled.Home,
            Icons.Outlined.Home,
            stringResource(R.string.nav_home)
        ),
        ToolbarItem(
            "calendar",
            Icons.Filled.CalendarMonth,
            Icons.Outlined.CalendarMonth,
            stringResource(R.string.nav_calendar),
            hasBadge = hasCalendarBadge
        ),
        ToolbarItem(
            "settings",
            Icons.Filled.Settings,
            Icons.Outlined.Settings,
            stringResource(R.string.nav_settings)
        )
    )

    // A widget tap must bring the user to the widget page even when the
    // activity is already open on another tab.
    LaunchedEffect(widgetLaunchRequest?.requestId) {
        if (widgetLaunchRequest != null && currentRoute != null && currentRoute != "home") {
            navController.navigate("home") {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.fillMaxSize(),
                enterTransition = { appNavEnterTransition() },
                exitTransition = { appNavExitTransition() },
                popEnterTransition = { appNavEnterTransition() },
                popExitTransition = { appNavExitTransition() }
            ) {
                composable("home") {
                    HomeScreen(
                        container = container,
                        widgetLaunchRequest = widgetLaunchRequest
                    )
                }
                composable("calendar") {
                    CalendarScreen(container = container)
                }
                composable("settings") {
                    SettingsScreen(container = container)
                }
            }

            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                FloatingBottomToolbar(
                    items = navItems,
                    currentRoute = currentRoute,
                    onItemClick = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
