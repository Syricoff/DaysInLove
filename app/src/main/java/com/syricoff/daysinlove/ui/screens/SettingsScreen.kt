package com.syricoff.daysinlove.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppContainer
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.ThemeMode
import com.syricoff.daysinlove.ui.components.AboutSection
import com.syricoff.daysinlove.ui.components.common.ExpressiveTopAppBar
import com.syricoff.daysinlove.ui.components.common.SectionCard
import com.syricoff.daysinlove.ui.components.settings.ColorSchemeComponent
import com.syricoff.daysinlove.ui.components.settings.ThemeComponent
import com.syricoff.daysinlove.ui.components.settings.ThemePreviewCard
import com.syricoff.daysinlove.ui.theme.FloatingToolbarBottomPadding
import com.syricoff.daysinlove.ui.theme.getStaticColorScheme
import com.syricoff.daysinlove.ui.viewmodel.SettingsViewModel
import com.syricoff.daysinlove.ui.viewmodel.ViewModelFactory

/**
 * Settings: a compact theme studio with a live preview, a 2×2 mode grid and a
 * palette picker, followed by an editorial About card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(container: AppContainer) {
    val viewModel: SettingsViewModel = viewModel(factory = ViewModelFactory(container))
    val themeState by viewModel.themeState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    val isDark = when (themeState.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.PITCH_BLACK -> true
    }

    val previewScheme = when (themeState.colorScheme) {
        ColorSchemeType.MONET -> MaterialTheme.colorScheme
        else -> {
            val scheme = getStaticColorScheme(themeState.colorScheme, isDark)
            if (themeState.themeMode == ThemeMode.PITCH_BLACK) {
                scheme.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF121212),
                    surfaceContainer = Color(0xFF1E1E1E),
                    surfaceContainerHigh = Color(0xFF2C2C2C),
                    surfaceContainerHighest = Color(0xFF333333)
                )
            } else {
                scheme
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExpressiveTopAppBar(
                title = stringResource(R.string.settings_title),
                isLarge = true,
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = FloatingToolbarBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                SectionHeader(
                    title = stringResource(R.string.theme_studio),
                    subtitle = stringResource(R.string.theme_studio_subtitle)
                )
            }

            item {
                SectionCard(contentPadding = PaddingValues(16.dp)) {
                    ThemePreviewCard(scheme = previewScheme)

                    Text(
                        text = stringResource(R.string.theme_mode),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.theme_mode_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ThemeComponent(
                        currentTheme = themeState.themeMode,
                        onThemeSelected = { viewModel.setThemeMode(it) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    Text(
                        text = stringResource(R.string.palette_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.palette_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ColorSchemeComponent(
                        currentScheme = themeState.colorScheme,
                        onSchemeSelected = { viewModel.setColorScheme(it) },
                        isDark = isDark
                    )
                }
            }

            item {
                SectionHeader(title = stringResource(R.string.section_about))
            }

            item {
                SectionCard(contentPadding = PaddingValues(16.dp)) {
                    AboutSection()
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
