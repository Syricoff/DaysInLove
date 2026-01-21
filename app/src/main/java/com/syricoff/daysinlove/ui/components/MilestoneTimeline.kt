package com.syricoff.daysinlove.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.util.MilestoneCalculator

@Composable
fun MilestoneTimeline(widget: WidgetInfo) {
    val milestones = remember(widget.startDateMillis) {
        MilestoneCalculator.getRelevantMilestones(widget.startDateMillis)
    }
    
    val currentTimeMillis = remember { System.currentTimeMillis() }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(R.string.milestones_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            milestones.lastPast?.let { milestone ->
                MilestoneCard(
                    milestone = milestone,
                    isPast = true,
                    currentTimeMillis = currentTimeMillis
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            milestones.upcoming.forEachIndexed { index, milestone ->
                MilestoneCard(
                    milestone = milestone,
                    isPast = false,
                    currentTimeMillis = currentTimeMillis
                )
                
                if (index < milestones.upcoming.size - 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            if (milestones.lastPast == null && milestones.upcoming.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_milestones),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
