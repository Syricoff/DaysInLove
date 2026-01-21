package com.syricoff.daysinlove.settings

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.compose.runtime.collectAsState
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppTheme
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.ThemeMode
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.data.WidgetPreferences
import com.syricoff.daysinlove.ui.components.AppHeader
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme
import com.syricoff.daysinlove.ui.components.WidgetPreview
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.widget.DayCounterWidget
import kotlinx.coroutines.launch

class ConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId =
                intent?.extras?.getInt(
                        AppWidgetManager.EXTRA_APPWIDGET_ID,
                        AppWidgetManager.INVALID_APPWIDGET_ID
                )
                        ?: AppWidgetManager.INVALID_APPWIDGET_ID

        // Handle invalid widget ID - Requirement 5.1
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        // Set default result to CANCELED in case user backs out
        setResult(
                RESULT_CANCELED,
                Intent().apply { putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId) }
        )

        enableEdgeToEdge()

        setContent {
            // Use app theme from preferences
            val appPreferences = remember { AppPreferences(this) }
            val themeState by appPreferences.themeFlow.collectAsState(initial = null)
            
            themeState?.let { theme ->
                DaysInLoveTheme(appTheme = theme) {
                    ConfigScreen(
                        appWidgetId = appWidgetId,
                        onSave = { widgetId ->
                            setResult(
                                    RESULT_OK,
                                    Intent().apply {
                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                                    }
                            )
                            finish()
                        },
                        onCancel = {
                            setResult(RESULT_CANCELED)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(appWidgetId: Int, onSave: (Int) -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // State for title input
    var title by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }

    // State for date selection (epoch millis)
    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // State for date picker dialog visibility
    var showDatePicker by remember { mutableStateOf(false) }

    // State for icon selection
    var selectedIcon by remember { mutableStateOf(WidgetIcon.HEART) }

    // State for theme selection
    var selectedTheme by remember { mutableStateOf(ColorSchemeType.MONET) }

    // State for loading existing configuration
    var isLoading by remember { mutableStateOf(true) }

    // Load existing configuration on open - Requirement 5.3
    LaunchedEffect(appWidgetId) {
        val config = WidgetPreferences.getConfig(context, appWidgetId)
        title = config.title
        selectedDateMillis = config.startDateMillis
        selectedIcon = config.icon
        selectedTheme = config.theme
        isLoading = false
    }

    Scaffold(topBar = { AppHeader(title = stringResource(R.string.configure_widget_title)) }) { paddingValues ->
        Surface(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            AnimatedVisibility(
                visible = !isLoading,
                enter = fadeIn() + slideInVertically { it / 10 }
            ) {
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .padding(16.dp)
                                        .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                // Widget Preview
                DaysInLoveTheme(
                    appTheme = AppTheme(
                        themeMode = ThemeMode.SYSTEM,
                        colorScheme = selectedTheme
                    )
                ) {
                    WidgetPreview(
                        title = title.ifBlank { WidgetPreferences.DEFAULT_TITLE },
                        startDateMillis = selectedDateMillis,
                        icon = selectedIcon
                    )
                }

                // Title input field with validation - Requirement 2.1
                OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = it.isBlank()
                        },
                        label = { Text(stringResource(R.string.config_title_label)) },
                        placeholder = { Text(stringResource(R.string.config_title_placeholder)) },
                        isError = titleError,
                        supportingText =
                                if (titleError) {
                                    { Text(stringResource(R.string.config_title_error)) }
                                } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                )

                // Date picker button with current date display - Requirement 3.1
                Column {
                    Text(
                            text = stringResource(R.string.config_start_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                    ) { Text(DateUtils.formatDate(selectedDateMillis)) }
                }

                // Icon selector
                Column {
                    Text(
                            text = stringResource(R.string.config_icon),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                    ) {
                        items(WidgetIcon.entries) { icon ->
                            IconSelectionCard(
                                    icon = icon,
                                    isSelected = selectedIcon == icon,
                                    onClick = { selectedIcon = icon }
                            )
                        }
                    }
                }

                // Theme selector
                Column {
                    Text(
                        text = stringResource(R.string.config_theme),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ColorSchemeType.entries) { theme ->
                            SmallColorSchemeItem(
                                theme = theme,
                                isSelected = selectedTheme == theme,
                                onClick = { selectedTheme = theme }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Save and Cancel buttons
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                            onClick = {
                                // Validate inputs
                                if (title.isBlank()) {
                                    titleError = true
                                    return@Button
                                }

                                // Save configuration and update widget
                                scope.launch {
                                    val config =
                                            WidgetPreferences.WidgetConfig(
                                                    title = title.trim(),
                                                    startDateMillis = selectedDateMillis,
                                                    icon = selectedIcon,
                                                    theme = selectedTheme
                                            )
                                    updateWidget(context, appWidgetId, config)
                                    onSave(appWidgetId)
                                }
                            },
                            enabled = !isLoading
                    ) { Text(stringResource(R.string.save)) }
                }
            }
            }
        }
    }

    // Date picker dialog - Requirement 3.1, 3.2
    if (showDatePicker) {
        val datePickerState =
                rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)

        DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                                showDatePicker = false
                            }
                    ) { Text(stringResource(R.string.ok_button)) }
                },
                dismissButton = {
                    TextButton(
                        onClick = { 
                            showDatePicker = false 
                            }
                    ) { Text(stringResource(R.string.cancel)) }
                }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun IconSelectionCard(icon: WidgetIcon, isSelected: Boolean, onClick: () -> Unit) {
    Card(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            colors =
                    CardDefaults.cardColors(
                            containerColor =
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                    ),
            border =
                    if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
        ) {
            Icon(
                    painter = painterResource(id = icon.resId),
                    contentDescription = stringResource(when(icon) {
                        WidgetIcon.HEART -> R.string.icon_heart
                        WidgetIcon.RING -> R.string.icon_ring
                        WidgetIcon.INFINITY -> R.string.icon_infinity
                        WidgetIcon.STAR -> R.string.icon_star
                        WidgetIcon.CAKE -> R.string.icon_cake
                    }),
                    modifier = Modifier.size(32.dp),
                    tint =
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SmallColorSchemeItem(
    theme: ColorSchemeType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val (c1, c2, c3) = when (theme) {
        ColorSchemeType.MONET -> Triple(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary
        )
        ColorSchemeType.BLUE -> Triple(Color(0xFF0061A4), Color(0xFF535F70), Color(0xFF6B5778))
        ColorSchemeType.GREEN -> Triple(Color(0xFF006E1C), Color(0xFF526350), Color(0xFF39656B))
        ColorSchemeType.RED -> Triple(Color(0xFFBF0031), Color(0xFF775656), Color(0xFF755A2F))
        ColorSchemeType.PURPLE -> Triple(Color(0xFF6750A4), Color(0xFF625B71), Color(0xFF7D5260))
        ColorSchemeType.PINK -> Triple(Color(0xFFD8628E), Color(0xFF9C6B7C), Color(0xFF7D6B5C))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)
    ) {
        Card(
            onClick = onClick,
            modifier = Modifier
                .size(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Color circle
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(c1)
                    )
                    Box(
                        Modifier
                            .size(18.dp)
                            .background(c2)
                            .align(Alignment.BottomStart)
                    )
                    Box(
                        Modifier
                            .size(18.dp)
                            .background(c3)
                            .align(Alignment.BottomEnd)
                    )
                }
                
                // Checkmark
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(24.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .padding(4.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = stringResource(when(theme) {
                ColorSchemeType.MONET -> R.string.color_monet
                ColorSchemeType.BLUE -> R.string.color_blue
                ColorSchemeType.GREEN -> R.string.color_green
                ColorSchemeType.RED -> R.string.color_red
                ColorSchemeType.PURPLE -> R.string.color_purple
                ColorSchemeType.PINK -> R.string.color_pink
            }),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Updates the widget state and triggers refresh
 */
private suspend fun updateWidget(
        context: android.content.Context,
        appWidgetId: Int,
        config: WidgetPreferences.WidgetConfig
) {
    // Save configuration using WidgetPreferences
    WidgetPreferences.saveConfig(context, appWidgetId, config)

    // Trigger widget update to reflect new state
    val glanceManager = GlanceAppWidgetManager(context)
    val glanceId = glanceManager.getGlanceIdBy(appWidgetId)
    DayCounterWidget().update(context, glanceId)
}
