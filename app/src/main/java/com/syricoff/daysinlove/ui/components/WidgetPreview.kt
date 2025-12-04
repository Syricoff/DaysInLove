package com.syricoff.daysinlove.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.ui.theme.InterFontFamily
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.widget.WidgetSizing

/**
 * Widget preview component for configuration screen
 */
@Composable
fun WidgetPreview(
    title: String,
    startDateMillis: Long,
    icon: WidgetIcon
) {
    val dayCount = remember(startDateMillis) {
        DateUtils.daysBetween(startDateMillis)
    }

    Column {
        Text(
            text = "Preview",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            WidgetPreviewContent(
                title = title,
                dayCount = dayCount,
                iconResId = icon.resId
            )
        }
    }
}

@Composable
private fun WidgetPreviewContent(
    title: String,
    dayCount: Long,
    iconResId: Int
) {
    val widgetWidth = 180.dp
    val widthValue = widgetWidth.value

    val fontSize = WidgetSizing.getDayCountFontSize(widthValue, dayCount)
    val titleFontSize = WidgetSizing.getTitleFontSize(widthValue, title.length)
    val outerPadding = WidgetSizing.getOuterPadding(widthValue)
    val iconSize = WidgetSizing.getIconSize(fontSize)

    val widgetColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth(0.45f)
            .aspectRatio(1f / 1.5f)
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(outerPadding),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.inversePrimary),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    color = widgetColor,
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = InterFontFamily,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = dayCount.toString(),
                    color = widgetColor,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = InterFontFamily,
                    textAlign = TextAlign.Center,
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = widgetColor
                )
            }
        }
    }
}
