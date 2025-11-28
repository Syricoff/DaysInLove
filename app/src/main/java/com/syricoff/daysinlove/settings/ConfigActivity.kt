package com.syricoff.daysinlove.settings

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.data.WidgetPreferences
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.widget.DayCounterWidget
import com.syricoff.daysinlove.widget.WidgetSizing
import kotlinx.coroutines.launch

// Inter font family for consistent typography
private val interFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_italic, FontWeight.Normal, androidx.compose.ui.text.font.FontStyle.Italic)
)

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
            DaysInLoveTheme {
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

    // State for loading existing configuration
    var isLoading by remember { mutableStateOf(true) }

    // Load existing configuration on open - Requirement 5.3
    LaunchedEffect(appWidgetId) {
        val config = WidgetPreferences.getConfig(context, appWidgetId)
        title = config.title
        selectedDateMillis = config.startDateMillis
        selectedIcon = config.icon
        isLoading = false
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Configure Widget") }) }) { paddingValues ->
        Surface(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(
                    modifier =
                            Modifier.fillMaxSize()
                                    .padding(16.dp)
                                    .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Widget Preview with auto-update
                WidgetPreview(
                        title = title.ifBlank { WidgetPreferences.DEFAULT_TITLE },
                        selectedDateMillis = selectedDateMillis,
                        selectedIcon = selectedIcon
                )

                // Title input field with validation - Requirement 2.1
                OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = it.isBlank()
                        },
                        label = { Text("Title") },
                        placeholder = { Text("Enter widget title") },
                        isError = titleError,
                        supportingText =
                                if (titleError) {
                                    { Text("Title cannot be empty") }
                                } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                )

                // Date picker button with current date display - Requirement 3.1
                Column {
                    Text(
                            text = "Start Date",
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
                            text = "Icon",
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

                Spacer(modifier = Modifier.height(24.dp))

                // Save and Cancel buttons
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onCancel) { Text("Cancel") }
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
                                                    icon = selectedIcon
                                            )
                                    updateWidget(context, appWidgetId, config)
                                    onSave(appWidgetId)
                                }
                            },
                            enabled = !isLoading
                    ) { Text("Save") }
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
                    ) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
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
                    contentDescription = icon.displayName,
                    modifier = Modifier.size(32.dp),
                    tint =
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Widget preview component that mirrors the actual widget appearance. Uses shared layout parameters
 * to minimize duplication.
 */
@Composable
private fun WidgetPreview(title: String, selectedDateMillis: Long, selectedIcon: WidgetIcon) {
    val dayCount = DateUtils.daysBetween(selectedDateMillis)

    Column {
        Text(
                text = "Preview",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Preview container with simulated home screen background
        Box(
                modifier =
                        Modifier.fillMaxWidth(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(24.dp),
                contentAlignment = Alignment.Center
        ) {
            // Widget preview using shared layout logic
            WidgetPreviewContent(title = title, dayCount = dayCount, iconResId = selectedIcon.resId)
        }
    }
}

/**
 * Preview content that mirrors the actual widget layout. Uses WidgetSizing for adaptive sizing
 * based on content.
 */
@Composable
private fun WidgetPreviewContent(title: String, dayCount: Long, iconResId: Int) {
    // Use medium widget size for preview (matches actual widget medium size)
    val widgetWidth = 180.dp
    val widthValue = widgetWidth.value

    // Calculate sizes using adaptive sizing logic from WidgetSizing
    val fontSize = WidgetSizing.getDayCountFontSize(widthValue, dayCount)
    val titleFontSize = WidgetSizing.getTitleFontSize(widthValue, title.length)
    val outerPadding = WidgetSizing.getOuterPadding(widthValue)

    // Icon size is now proportional to day count font size
    val iconSize = WidgetSizing.getIconSize(fontSize)

    // Widget preview - mimics actual widget layout with 1:2 aspect ratio
    Box(
            modifier =
                    Modifier.fillMaxWidth(0.45f)
                            .aspectRatio(1f / 1.5f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(outerPadding),
            contentAlignment = Alignment.Center
    ) {
        // Inner overlay container
        Box(
                modifier =
                        Modifier.fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.inversePrimary),
                contentAlignment = Alignment.Center
        ) {
            Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
            ) {
                // Title with adaptive font size and Inter font
                Text(
                        text = title,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        fontFamily = interFontFamily,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Day count with adaptive font size based on number length and Inter font
                Text(
                        text = dayCount.toString(),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        fontFamily = interFontFamily,
                        textAlign = TextAlign.Center,
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                // Icon with adaptive size
                Icon(
                        painter = painterResource(id = iconResId),
                        contentDescription = null,
                        modifier = Modifier.size(iconSize),
                        tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Updates the widget state and triggers refresh. Uses WidgetPreferences for clean state management.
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
