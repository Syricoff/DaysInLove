package com.syricoff.daysinlove.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.ui.components.*
import com.syricoff.daysinlove.ui.components.settings.ColorSchemeComponent
import com.syricoff.daysinlove.ui.components.settings.ThemeComponent
import com.syricoff.daysinlove.ui.viewmodel.SettingsViewModel
import com.syricoff.daysinlove.ui.viewmodel.ViewModelFactory

/**
 * Settings screen with Material Design 3 components
 * Manages theme, color scheme, and app information
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(appPreferences: AppPreferences) {
    val context = LocalContext.current
    val viewModel: SettingsViewModel = viewModel(factory = ViewModelFactory(context, appPreferences))
    
    val themeState by viewModel.themeState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            
            SettingsSection(title = stringResource(R.string.section_appearance)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.theme_mode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        
                        ThemeComponent(
                            currentTheme = themeState.themeMode,
                            onThemeSelected = { viewModel.setThemeMode(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        
                        Text(
                            text = stringResource(R.string.color_scheme),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        
                        ColorSchemeComponent(
                            currentScheme = themeState.colorScheme,
                            onSchemeSelected = { viewModel.setColorScheme(it) }
                        )
                    }
                }
            }
            
            SettingsSection(title = stringResource(R.string.section_about)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        AboutSection()
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
