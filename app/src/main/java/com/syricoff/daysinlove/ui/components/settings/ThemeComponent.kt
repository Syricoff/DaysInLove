package com.syricoff.daysinlove.ui.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ThemeMode
import com.syricoff.daysinlove.ui.components.common.SelectableTile

private data class ThemeModeOption(
    val mode: ThemeMode,
    val icon: ImageVector
)

/** 2×2 theme mode picker with expressive selectable tiles. */
@Composable
fun ThemeComponent(
    currentTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        ThemeModeOption(ThemeMode.SYSTEM, Icons.Rounded.AutoMode),
        ThemeModeOption(ThemeMode.LIGHT, Icons.Rounded.LightMode),
        ThemeModeOption(ThemeMode.DARK, Icons.Rounded.Brightness4),
        ThemeModeOption(ThemeMode.PITCH_BLACK, Icons.Rounded.Contrast)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowOptions.forEach { option ->
                    SelectableTile(
                        label = themeModeLabel(option.mode),
                        selected = currentTheme == option.mode,
                        onClick = { onThemeSelected(option.mode) },
                        modifier = Modifier.weight(1f),
                        leadingContent = {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = if (currentTheme == option.mode) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    )
                }
                repeat(2 - rowOptions.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun themeModeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
    ThemeMode.DARK -> stringResource(R.string.theme_dark)
    ThemeMode.PITCH_BLACK -> stringResource(R.string.theme_amoled)
}
