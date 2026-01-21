package com.syricoff.daysinlove.ui.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ThemeMode

@Composable
fun ThemeComponent(
    currentTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.weight(1f)) {
            ThemeItem(
                onClick = { onThemeSelected(ThemeMode.SYSTEM) },
                label = stringResource(R.string.theme_system),
                icon = Icons.Rounded.Android,
                isActive = currentTheme == ThemeMode.SYSTEM
            )
        }
        
        Box(Modifier.weight(1f)) {
            ThemeItem(
                onClick = { onThemeSelected(ThemeMode.LIGHT) },
                label = stringResource(R.string.theme_light),
                icon = Icons.Rounded.LightMode,
                isActive = currentTheme == ThemeMode.LIGHT
            )
        }
        
        Box(Modifier.weight(1f)) {
            ThemeItem(
                onClick = { onThemeSelected(ThemeMode.DARK) },
                label = stringResource(R.string.theme_dark),
                icon = Icons.Rounded.DarkMode,
                isActive = currentTheme == ThemeMode.DARK
            )
        }
    }
}
