package com.syricoff.daysinlove.ui.components.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.util.HapticUtil

/**
 * Palette-style scheme swatch: three overlapping accent circles on the
 * scheme's own container color, with a selection ring and check badge.
 */
@Composable
fun ColorSchemeSwatch(
    type: ColorSchemeType,
    label: String,
    preview: ColorSchemePreview,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val shape = MaterialTheme.shapes.large

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "swatchScale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "swatchBorder"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .semantics {
                role = Role.RadioButton
                contentDescription = label
            }
            .selectable(
                selected = isSelected,
                onClick = {
                    HapticUtil.performLightHaptic(view)
                    onClick()
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            shape = shape,
            color = preview.container,
            border = BorderStroke(
                width = if (isSelected) 3.dp else 1.dp,
                color = borderColor
            ),
            tonalElevation = if (isSelected) 2.dp else 0.dp,
            shadowElevation = if (isSelected) 4.dp else 0.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(preview.container)
            ) {
                PaletteSwatchContent(
                    preview = preview,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 4.dp)
                )

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PaletteSwatchContent(
    preview: ColorSchemePreview,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width = 86.dp, height = 40.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        listOf(preview.primary, preview.secondary, preview.tertiary).forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .offset(x = (index * 22).dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(2.dp, preview.container, CircleShape)
            )
        }
    }
}
