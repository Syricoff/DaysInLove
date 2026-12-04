package com.syricoff.daysinlove.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.Milestone
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.util.DateUtils
import com.syricoff.daysinlove.util.MilestoneCalculator

/**
 * Milestone progress header plus a vertical timeline. Past is muted, the next
 * milestone is highlighted, and future milestones stay quiet.
 */
@Composable
fun MilestoneTimeline(
    widget: WidgetInfo,
    modifier: Modifier = Modifier
) {
    val milestones = remember(widget.startDateMillis) {
        MilestoneCalculator.getRelevantMilestones(widget.startDateMillis)
    }
    val lastPast = milestones.lastPast
    val next = milestones.upcoming.firstOrNull()
    val now = System.currentTimeMillis()

    val progressStart = lastPast?.dateMillis ?: widget.startDateMillis
    val progressEnd = next?.dateMillis ?: now
    val rawFraction = if (progressEnd > progressStart) {
        (now - progressStart).toFloat() / (progressEnd - progressStart).toFloat()
    } else {
        0f
    }
    val progress by animateFloatAsState(
        targetValue = rawFraction.coerceIn(0f, 1f),
        label = "milestoneProgress"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.milestones_title),
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.onSurface
        )

        MilestoneProgressHeader(
            lastPast = lastPast,
            next = next,
            progress = progress
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            if (lastPast != null) {
                MilestoneTimelineRow(
                    milestone = lastPast,
                    state = MilestoneState.Past,
                    currentTimeMillis = now,
                    showLineAbove = false,
                    showLineBelow = milestones.upcoming.isNotEmpty()
                )
            }
            milestones.upcoming.forEachIndexed { index, milestone ->
                MilestoneTimelineRow(
                    milestone = milestone,
                    state = if (index == 0) MilestoneState.Next else MilestoneState.Future,
                    currentTimeMillis = now,
                    showLineAbove = index > 0 || lastPast != null,
                    showLineBelow = index < milestones.upcoming.lastIndex
                )
            }

            if (lastPast == null && milestones.upcoming.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_milestones),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun MilestoneProgressHeader(
    lastPast: Milestone?,
    next: Milestone?,
    progress: Float
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lastPast?.let { milestoneDisplayName(it) }
                            ?: stringResource(R.string.story_start),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lastPast?.let { DateUtils.formatDate(it.dateMillis) }
                            ?: stringResource(R.string.start_date_placeholder),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (next != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = milestoneDisplayName(next),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = DateUtils.formatDate(next.dateMillis),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (maxWidth - 18.dp) * progress)
                        .size(18.dp)
                )
            }
        }
    }
}

private enum class MilestoneState { Past, Next, Future }

@Composable
private fun MilestoneTimelineRow(
    milestone: Milestone,
    state: MilestoneState,
    currentTimeMillis: Long,
    showLineAbove: Boolean,
    showLineBelow: Boolean
) {
    val isNext = state == MilestoneState.Next
    val isPast = state == MilestoneState.Past
    val days = DateUtils.daysBetween(currentTimeMillis, milestone.dateMillis).toInt()

    val containerColor = when (state) {
        MilestoneState.Past -> MaterialTheme.colorScheme.surfaceContainerLow
        MilestoneState.Next -> MaterialTheme.colorScheme.secondaryContainer
        MilestoneState.Future -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = when (state) {
        MilestoneState.Past, MilestoneState.Future -> MaterialTheme.colorScheme.onSurface
        MilestoneState.Next -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val subtleColor = when (state) {
        MilestoneState.Past, MilestoneState.Future -> MaterialTheme.colorScheme.onSurfaceVariant
        MilestoneState.Next -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight()
        ) {
            if (showLineAbove) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(2.dp)
                        .fillMaxHeight(0.34f)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
            if (showLineBelow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(2.dp)
                        .fillMaxHeight(0.66f)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 22.dp)
                    .size(if (isNext) 16.dp else 12.dp),
                shape = CircleShape,
                color = if (isNext) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            ) {}
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = if (state == MilestoneState.Future) {
                androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                )
            } else {
                null
            },
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = milestoneDisplayName(milestone),
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isNext) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Text(
                                    text = stringResource(R.string.milestone_next_tag),
                                    style = MaterialTheme.typography.labelSmallEmphasized,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = DateUtils.formatDate(milestone.dateMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = subtleColor
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End) {
                    val displayCount = if (isPast) -days else days
                    Text(
                        text = displayCount.toString(),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = contentColor
                    )
                    Text(
                        text = if (isPast) {
                            pluralStringResource(R.plurals.days_ago_suffix, displayCount, displayCount)
                        } else {
                            pluralStringResource(R.plurals.days_suffix, displayCount, displayCount)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = subtleColor
                    )
                }
            }
        }
    }
}
