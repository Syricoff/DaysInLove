package com.syricoff.daysinlove.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.WidgetDesign
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.ui.theme.InterFontFamily
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.widget.WidgetSizing

/**
 * Widget preview component for configuration screen.
 *
 * The preview mirrors the three widget designs and uses the same sizing logic
 * as the real Glance widget.
 */
@Composable
fun WidgetPreview(
    title: String,
    startDateMillis: Long,
    icon: WidgetIcon,
    design: WidgetDesign = WidgetDesign.CLASSIC,
    showLabel: Boolean = true
) {
    val dayCount = remember(startDateMillis) {
        DateUtils.daysBetween(startDateMillis)
    }
    val sinceLabel = stringResource(
        R.string.since_date,
        DateUtils.formatDate(startDateMillis)
    )

    Column {
        if (showLabel) {
            Text(
                text = stringResource(R.string.widget_preview_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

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
                iconResId = icon.resId,
                design = design,
                sinceLabel = sinceLabel
            )
        }
    }
}

@Composable
private fun WidgetPreviewContent(
    title: String,
    dayCount: Long,
    iconResId: Int,
    design: WidgetDesign,
    sinceLabel: String
) {
    val widgetWidth = 180.dp
    val widgetHeight = 180.dp
    val widthValue = widgetWidth.value
    val heightValue = widgetHeight.value

    val fontSize = WidgetSizing.getDayCountFontSize(widthValue, heightValue, dayCount)
    val titleFontSize = WidgetSizing.getTitleFontSize(widthValue, heightValue, title.length)
    val outerPadding = WidgetSizing.getOuterPadding(widthValue, heightValue)
    val contentPadding = if (
        design == WidgetDesign.CLASSIC || design == WidgetDesign.SPLIT
    ) {
        WidgetSizing.getCardFramePadding(outerPadding)
    } else {
        outerPadding
    }
    val cornerRadius = WidgetSizing.getCornerRadius(widthValue, heightValue)
    val innerCornerRadius =
        (cornerRadius.value - (contentPadding.value * 0.5f)).coerceAtLeast(10f).dp
    val iconSize = WidgetSizing.getIconSize(fontSize)
    val underlineWidth = WidgetSizing.getUnderlineWidth(widthValue, fontSize, dayCount)

    val splitFontSize = WidgetSizing.getSplitCountFontSize(
        columnWidthDp = (widthValue - contentPadding.value * 2f - 10f) / 2f,
        maxFontDp = fontSize.value,
        dayCount = dayCount
    )
    val splitIconSize = WidgetSizing.getIconSize(splitFontSize)
    val dividerHeight = WidgetSizing.getDividerHeight(heightValue)

    val classicColor = MaterialTheme.colorScheme.primary
    val neutralColor = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth(0.58f)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        when (design) {
            WidgetDesign.CLASSIC -> ClassicPreview(
                title = title,
                dayCount = dayCount,
                iconResId = iconResId,
                fontSize = fontSize,
                titleFontSize = titleFontSize,
                iconSize = iconSize,
                innerCornerRadius = innerCornerRadius,
                contentColor = classicColor
            )

            WidgetDesign.MINIMAL -> MinimalPreview(
                title = title,
                dayCount = dayCount,
                iconResId = iconResId,
                fontSize = fontSize,
                titleFontSize = titleFontSize,
                iconSize = iconSize,
                underlineWidth = underlineWidth,
                contentColor = neutralColor
            )

            WidgetDesign.SPLIT -> SplitPreview(
                title = title,
                dayCount = dayCount,
                iconResId = iconResId,
                countFontSize = splitFontSize,
                titleFontSize = titleFontSize,
                iconSize = splitIconSize,
                sinceLabel = sinceLabel,
                dividerHeight = dividerHeight,
                innerCornerRadius = innerCornerRadius,
                contentColor = classicColor
            )
        }
    }
}

@Composable
private fun ClassicPreview(
    title: String,
    dayCount: Long,
    iconResId: Int,
    fontSize: TextUnit,
    titleFontSize: TextUnit,
    iconSize: Dp,
    innerCornerRadius: Dp,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(innerCornerRadius))
            .background(MaterialTheme.colorScheme.inversePrimary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PreviewTitle(title = title, fontSize = titleFontSize, color = contentColor)
            Spacer(modifier = Modifier.height(4.dp))
            PreviewDayCount(dayCount = dayCount, fontSize = fontSize, color = contentColor)
            Spacer(modifier = Modifier.height(8.dp))
            PreviewIcon(iconResId = iconResId, iconSize = iconSize, tint = contentColor)
        }
    }
}

@Composable
private fun MinimalPreview(
    title: String,
    dayCount: Long,
    iconResId: Int,
    fontSize: TextUnit,
    titleFontSize: TextUnit,
    iconSize: Dp,
    underlineWidth: Dp,
    contentColor: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PreviewTitle(title = title, fontSize = titleFontSize, color = contentColor)
        Spacer(modifier = Modifier.height(4.dp))
        PreviewDayCount(dayCount = dayCount, fontSize = fontSize, color = contentColor)
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(underlineWidth)
                .height(3.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.height(8.dp))
        PreviewIcon(
            iconResId = iconResId,
            iconSize = iconSize,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SplitPreview(
    title: String,
    dayCount: Long,
    iconResId: Int,
    countFontSize: TextUnit,
    titleFontSize: TextUnit,
    iconSize: Dp,
    sinceLabel: String,
    dividerHeight: Dp,
    innerCornerRadius: Dp,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(innerCornerRadius))
            .background(MaterialTheme.colorScheme.inversePrimary),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                PreviewDayCount(
                    dayCount = dayCount,
                    fontSize = countFontSize,
                    color = contentColor
                )
            }

            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(dividerHeight)
                    .background(MaterialTheme.colorScheme.primary)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    PreviewTitle(
                        title = title,
                        fontSize = titleFontSize,
                        color = contentColor,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    PreviewIcon(
                        iconResId = iconResId,
                        iconSize = iconSize,
                        tint = contentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = sinceLabel,
                        color = contentColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = InterFontFamily,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewTitle(
    title: String,
    fontSize: TextUnit,
    color: Color,
    maxLines: Int = 1
) {
    Text(
        text = title,
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        fontFamily = InterFontFamily,
        textAlign = TextAlign.Center,
        maxLines = maxLines
    )
}

@Composable
private fun PreviewDayCount(
    dayCount: Long,
    fontSize: TextUnit,
    color: Color
) {
    Text(
        text = dayCount.toString(),
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        fontFamily = InterFontFamily,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

@Composable
private fun PreviewIcon(iconResId: Int, iconSize: Dp, tint: Color) {
    Icon(
        painter = painterResource(id = iconResId),
        contentDescription = null,
        modifier = Modifier.size(iconSize),
        tint = tint
    )
}
