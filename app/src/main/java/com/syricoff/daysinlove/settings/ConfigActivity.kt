package com.syricoff.daysinlove.settings

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.syricoff.daysinlove.DaysInLoveApp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.WidgetDesign
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.data.WidgetPreferences
import com.syricoff.daysinlove.ui.components.WidgetPreview
import com.syricoff.daysinlove.ui.components.common.AppLoadingIndicator
import com.syricoff.daysinlove.ui.components.common.ExpressiveTopAppBar
import com.syricoff.daysinlove.ui.components.common.SectionCard
import com.syricoff.daysinlove.ui.components.settings.ColorSchemePicker
import com.syricoff.daysinlove.ui.theme.AppShapes
import com.syricoff.daysinlove.ui.theme.AppTypography
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme
import com.syricoff.daysinlove.ui.theme.getStaticColorScheme
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.util.HapticUtil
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

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        setResult(
            RESULT_CANCELED,
            Intent().apply { putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId) }
        )

        enableEdgeToEdge()

        setContent {
            val appPreferences = (application as DaysInLoveApp).container.appPreferences
            val themeState by appPreferences.themeFlow.collectAsStateWithLifecycle(initialValue = null)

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

    var title by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableLongStateOf(DateUtils.startOfTodayMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedIcon by remember { mutableStateOf(WidgetIcon.HEART) }
    var selectedTheme by remember { mutableStateOf(ColorSchemeType.MONET) }
    var selectedDesign by remember { mutableStateOf(WidgetDesign.CLASSIC) }
    var isLoading by remember { mutableStateOf(true) }

    val isDark = isSystemInDarkTheme()
    val previewScheme = when (selectedTheme) {
        ColorSchemeType.MONET -> if (isDark) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context)
        }
        else -> getStaticColorScheme(selectedTheme, isDark)
    }

    LaunchedEffect(appWidgetId) {
        val config = WidgetPreferences.getConfig(context, appWidgetId)
        title = config.title
        selectedDateMillis = config.startDateMillis
        selectedIcon = config.icon
        selectedTheme = config.theme
        selectedDesign = config.design
        isLoading = false
    }

    val saveConfig: () -> Unit = {
        if (title.isBlank()) {
            titleError = true
        } else {
            scope.launch {
                val config = WidgetPreferences.WidgetConfig(
                    title = title.trim(),
                    startDateMillis = DateUtils.localDateToEpochMillis(
                        DateUtils.epochMillisToLocalDate(selectedDateMillis)
                    ),
                    icon = selectedIcon,
                    theme = selectedTheme,
                    design = selectedDesign
                )
                updateWidget(context, appWidgetId, config)
                onSave(appWidgetId)
            }
        }
    }

    Scaffold(
        topBar = {
            ExpressiveTopAppBar(
                title = stringResource(R.string.configure_widget_title),
                isLarge = false,
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cancel)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!isLoading) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onCancel) {
                            Text(stringResource(R.string.cancel))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.material3.Button(onClick = saveConfig) {
                            Text(stringResource(R.string.save))
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            AppLoadingIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            AnimatedVisibility(
                visible = !isLoading,
                enter = fadeIn() + slideInVertically { it / 10 }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionCard(
                        title = stringResource(R.string.config_preview),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        MaterialTheme(
                            colorScheme = previewScheme,
                            typography = AppTypography,
                            shapes = AppShapes
                        ) {
                            WidgetPreview(
                                title = title.ifBlank {
                                    stringResource(R.string.widget_default_title_text)
                                },
                                startDateMillis = selectedDateMillis,
                                icon = selectedIcon,
                                design = selectedDesign,
                                showLabel = false
                            )
                        }
                    }

                    SectionCard(
                        title = stringResource(R.string.widget_details),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                titleError = it.isBlank()
                            },
                            label = { Text(stringResource(R.string.config_title_label)) },
                            placeholder = { Text(stringResource(R.string.config_title_placeholder)) },
                            isError = titleError,
                            supportingText = if (titleError) {
                                { Text(stringResource(R.string.config_title_error)) }
                            } else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Surface(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.config_start_date),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = DateUtils.formatDate(selectedDateMillis),
                                        style = MaterialTheme.typography.bodyLargeEmphasized,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.config_date_row_content_desc),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    SectionCard(
                        title = stringResource(R.string.appearance),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.config_icon),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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

                        Text(
                            text = stringResource(R.string.config_design),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            WidgetDesign.entries.forEach { design ->
                                DesignOptionTile(
                                    design = design,
                                    isSelected = selectedDesign == design,
                                    onClick = { selectedDesign = design },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.config_theme),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ColorSchemePicker(
                            currentScheme = selectedTheme,
                            onSchemeSelected = { selectedTheme = it },
                            columns = 3,
                            isDark = isDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localDateToDatePickerMillis(
                DateUtils.epochMillisToLocalDate(selectedDateMillis)
            )
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            selectedDateMillis = DateUtils.localDateToEpochMillis(
                                DateUtils.datePickerMillisToLocalDate(utcMillis)
                            )
                        }
                        showDatePicker = false
                    }
                ) { Text(stringResource(R.string.ok_button)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun IconSelectionCard(icon: WidgetIcon, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(60.dp),
        shape = MaterialTheme.shapes.large,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        contentColor = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = icon.resId),
                contentDescription = stringResource(
                    when (icon) {
                        WidgetIcon.HEART -> R.string.icon_heart
                        WidgetIcon.RING -> R.string.icon_ring
                        WidgetIcon.INFINITY -> R.string.icon_infinity
                        WidgetIcon.STAR -> R.string.icon_star
                        WidgetIcon.CAKE -> R.string.icon_cake
                    }
                ),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun DesignOptionTile(
    design: WidgetDesign,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current

    Surface(
        modifier = modifier.selectable(
            selected = isSelected,
            role = Role.RadioButton,
            onClick = {
                HapticUtil.performLightHaptic(view)
                onClick()
            }
        ),
        shape = MaterialTheme.shapes.large,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DesignGlyph(design = design, isSelected = isSelected)
            Text(
                text = stringResource(design.labelResId),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DesignGlyph(design: WidgetDesign, isSelected: Boolean) {
    val accent = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        when (design) {
            WidgetDesign.CLASSIC ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "00",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

            WidgetDesign.MINIMAL ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "00",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(accent)
                    )
                }

            WidgetDesign.SPLIT ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "00",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(14.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                }
        }
    }
}

private suspend fun updateWidget(
    context: android.content.Context,
    appWidgetId: Int,
    config: WidgetPreferences.WidgetConfig
) {
    WidgetPreferences.saveConfig(context, appWidgetId, config)
    val glanceManager = GlanceAppWidgetManager(context)
    val glanceId = glanceManager.getGlanceIdBy(appWidgetId)
    DayCounterWidget().update(context, glanceId)
}
