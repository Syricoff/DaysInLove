package com.syricoff.daysinlove.ui.components.toolbar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.ui.theme.AppMotion
import com.syricoff.daysinlove.ui.theme.FloatingBarShape
import com.syricoff.daysinlove.util.HapticUtil

data class ToolbarItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val hasBadge: Boolean = false
)

/**
 * Premium floating bottom toolbar with an expressive sliding selection pill.
 */
@Composable
fun FloatingBottomToolbar(
    items: List<ToolbarItem>,
    currentRoute: String?,
    onItemClick: (ToolbarItem) -> Unit,
    expanded: Boolean = true,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = FloatingBarShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .heightIn(min = 64.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val shouldHideLabel = fontScale > 1.25f ||
                    (configuration.screenWidthDp < 400 && items.size > 3)
                val textMeasurer = rememberTextMeasurer()

                items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val measured = textMeasurer.measure(
                        AnnotatedString(item.label),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                    val measuredLabelDp: Dp =
                        with(LocalDensity.current) { measured.size.width.toDp() }
                    val targetLabelDp = (measuredLabelDp + 18.dp).coerceAtMost(160.dp)

                    val indicatorWidth by animateDpAsState(
                        targetValue = if (expanded || isSelected) 64.dp else 48.dp,
                        animationSpec = AppMotion.toolbarSpring,
                        label = "indicatorWidth"
                    )

                    val labelWidth by animateDpAsState(
                        targetValue = if (isSelected && !shouldHideLabel) targetLabelDp else 0.dp,
                        animationSpec = AppMotion.toolbarSpring,
                        label = "labelWidth"
                    )

                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1f,
                        animationSpec = AppMotion.toolbarTween,
                        label = "iconScale"
                    )

                    val indicatorColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                        label = "indicatorColor"
                    )

                    val contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .width(indicatorWidth + labelWidth)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(indicatorColor)
                            .clickable {
                                HapticUtil.performUIHaptic(view)
                                onItemClick(item)
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconModifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }

                            if (item.hasBadge) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = MaterialTheme.colorScheme.onError
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                        tint = contentColor,
                                        modifier = iconModifier
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = contentColor,
                                    modifier = iconModifier
                                )
                            }
                        }

                        Box(
                            modifier = Modifier.width(labelWidth),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (labelWidth > 16.dp) {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = contentColor,
                                    modifier = Modifier
                                        .padding(start = 6.dp)
                                        .fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
