package com.syricoff.daysinlove.ui.components.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ColorSchemeType

@Composable
fun ColorSchemeComponent(
    currentScheme: ColorSchemeType,
    onSchemeSelected: (ColorSchemeType) -> Unit
) {
    val isAndroid12Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ColorSchemeItem(
                isActive = currentScheme == ColorSchemeType.MONET,
                label = stringResource(R.string.color_monet),
                onClick = { onSchemeSelected(ColorSchemeType.MONET) },
                colorOne = MaterialTheme.colorScheme.primary,
                colorTwo = MaterialTheme.colorScheme.secondary,
                colorThree = MaterialTheme.colorScheme.tertiary,
                isAvailable = isAndroid12Plus,
                modifier = Modifier.width(100.dp)
            )
        }
        
        item {
            ColorSchemeItem(
                isActive = currentScheme == ColorSchemeType.BLUE,
                label = stringResource(R.string.color_blue),
                onClick = { onSchemeSelected(ColorSchemeType.BLUE) },
                colorOne = Color(0xFF0061A4),
                colorTwo = Color(0xFF535F70),
                colorThree = Color(0xFF6B5778),
                modifier = Modifier.width(100.dp)
            )
        }
        
        item {
            ColorSchemeItem(
                isActive = currentScheme == ColorSchemeType.GREEN,
                label = stringResource(R.string.color_green),
                onClick = { onSchemeSelected(ColorSchemeType.GREEN) },
                colorOne = Color(0xFF006E1C),
                colorTwo = Color(0xFF526350),
                colorThree = Color(0xFF39656B),
                modifier = Modifier.width(100.dp)
            )
        }
        
        item {
            ColorSchemeItem(
                isActive = currentScheme == ColorSchemeType.RED,
                label = stringResource(R.string.color_red),
                onClick = { onSchemeSelected(ColorSchemeType.RED) },
                colorOne = Color(0xFFBF0031),
                colorTwo = Color(0xFF775656),
                colorThree = Color(0xFF755A2F),
                modifier = Modifier.width(100.dp)
            )
        }
        
        item {
            ColorSchemeItem(
                isActive = currentScheme == ColorSchemeType.PURPLE,
                label = stringResource(R.string.color_purple),
                onClick = { onSchemeSelected(ColorSchemeType.PURPLE) },
                colorOne = Color(0xFF6750A4),
                colorTwo = Color(0xFF625B71),
                colorThree = Color(0xFF7D5260),
                modifier = Modifier.width(100.dp)
            )
        }
        
        item {
            ColorSchemeItem(
                isActive = currentScheme == ColorSchemeType.PINK,
                label = stringResource(R.string.color_pink),
                onClick = { onSchemeSelected(ColorSchemeType.PINK) },
                colorOne = Color(0xFFB90063),
                colorTwo = Color(0xFF74565F),
                colorThree = Color(0xFF7C5635),
                modifier = Modifier.width(100.dp)
            )
        }
    }
}
