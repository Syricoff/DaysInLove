package com.syricoff.daysinlove.ui.components.settings

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ColorSchemeType

@Composable
fun ColorSchemeComponent(
    currentScheme: ColorSchemeType,
    onSchemeSelected: (ColorSchemeType) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme()
) {
    ColorSchemePicker(
        currentScheme = currentScheme,
        onSchemeSelected = onSchemeSelected,
        modifier = modifier.padding(top = 4.dp),
        isDark = isDark
    )
}

@Composable
fun ColorSchemePicker(
    currentScheme: ColorSchemeType,
    onSchemeSelected: (ColorSchemeType) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 3,
    isDark: Boolean = isSystemInDarkTheme()
) {
    val dynamicScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        settingsColorSchemeTypes.chunked(columns).forEach { rowTypes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowTypes.forEach { type ->
                    val label = colorSchemeLabel(type)
                    val preview = previewColorsFor(
                        type = type,
                        dynamicScheme = if (type == ColorSchemeType.MONET) dynamicScheme else null,
                        isDark = isDark
                    )

                    ColorSchemeSwatch(
                        type = type,
                        label = label,
                        preview = preview,
                        isSelected = currentScheme == type,
                        onClick = { onSchemeSelected(type) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowTypes.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun colorSchemeLabel(type: ColorSchemeType): String = when (type) {
    ColorSchemeType.MONET -> stringResource(R.string.color_monet)
    ColorSchemeType.BLUE -> stringResource(R.string.color_blue)
    ColorSchemeType.GREEN -> stringResource(R.string.color_green)
    ColorSchemeType.RED -> stringResource(R.string.color_red)
    ColorSchemeType.PURPLE -> stringResource(R.string.color_purple)
    ColorSchemeType.PINK -> stringResource(R.string.color_pink)
}
