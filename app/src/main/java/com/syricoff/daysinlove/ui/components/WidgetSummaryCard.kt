package com.syricoff.daysinlove.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.TextAutoSize
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.util.MilestoneCalculator

/**
 * Hero postcard for one widget: auto-sized day count, since date and the next
 * milestone. Designed to be swiped as a stack of postcards.
 */
@Composable
fun WidgetSummaryCard(
    widget: WidgetInfo,
    modifier: Modifier = Modifier
) {
    val dayCount = remember(widget.startDateMillis) {
        DateUtils.daysBetween(widget.startDateMillis)
    }
    val milestones = remember(widget.startDateMillis) {
        MilestoneCalculator.getRelevantMilestones(widget.startDateMillis)
    }
    val nextMilestone = milestones.upcoming.firstOrNull()
    val daysUntilNext = nextMilestone?.let {
        DateUtils.daysBetween(System.currentTimeMillis(), it.dateMillis).toInt()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 48.dp, y = (-36).dp)
                    .size(220.dp)
                    .alpha(0.07f)
                    .graphicsLayer(rotationZ = -16f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = widget.icon.resId),
                                contentDescription = stringResource(widget.icon.labelResId),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = widget.title,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayCount.toString(),
                        style = MaterialTheme.typography.displayLargeEmphasized.copy(
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-3).sp
                        ),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 64.sp,
                            maxFontSize = 116.sp,
                            stepSize = 4.sp
                        ),
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = pluralStringResource(
                            R.plurals.days_in_love,
                            dayCount.toInt(),
                            dayCount.toInt()
                        ).uppercase(),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        letterSpacing = 3.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroPill {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = stringResource(
                                R.string.since_date,
                                DateUtils.formatDate(widget.startDateMillis)
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (nextMilestone != null && daysUntilNext != null) {
                        HeroPill(emphasized = true) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = pluralStringResource(
                                    R.plurals.next_milestone_chip,
                                    daysUntilNext.coerceAtLeast(0),
                                    milestoneDisplayName(nextMilestone),
                                    daysUntilNext.coerceAtLeast(0)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPill(
    emphasized: Boolean = false,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(
            alpha = if (emphasized) 0.32f else 0.2f
        ),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
