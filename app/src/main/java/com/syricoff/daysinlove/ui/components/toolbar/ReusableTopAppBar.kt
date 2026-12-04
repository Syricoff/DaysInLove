package com.syricoff.daysinlove.ui.components.toolbar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Reusable top app bar that can switch between CenterAlignedTopAppBar and LargeTopAppBar
 * depending on needs, with adaptive blur support when scrolling.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReusableTopAppBar(
    title: String = "",
    subtitle: String? = null,
    titleContent: @Composable (() -> Unit)? = null,
    hasBack: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    hasUpdateAvailable: Boolean = false,
    onUpdateClick: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    isLarge: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {}
) {
    // Determine target container color based on scroll ratio
    val fraction = scrollBehavior?.state?.overlappedFraction ?: 0f
    val containerColor by animateColorAsState(
        targetValue = if (fraction > 0.01f) {
            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "TopBarContainerColor"
    )

    val resolvedTitle: @Composable () -> Unit = titleContent ?: {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = if (isLarge) {
                    MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
                } else {
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                }
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Build combined actions with optional update badge
    val combinedActions: @Composable RowScope.() -> Unit = {
        actions()

        if (hasUpdateAvailable) {
            IconButton(onClick = { onUpdateClick?.invoke() }) {
                BadgedBox(
                    badge = {
                        Badge()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDownward,
                        contentDescription = "Update"
                    )
                }
            }
        }
    }

    val navigationIcon: @Composable (() -> Unit)? = if (hasBack) {
        {
            IconButton(onClick = { onBackClick?.invoke() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    } else null

    val topAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        scrolledContainerColor = containerColor,
        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (isLarge) {
        LargeTopAppBar(
            title = resolvedTitle,
            actions = combinedActions,
            navigationIcon = navigationIcon ?: {},
            scrollBehavior = scrollBehavior,
            colors = topAppBarColors
        )
    } else {
        if (navigationIcon != null) {
            CenterAlignedTopAppBar(
                title = resolvedTitle,
                actions = combinedActions,
                navigationIcon = navigationIcon,
                scrollBehavior = scrollBehavior,
                colors = topAppBarColors
            )
        } else {
            CenterAlignedTopAppBar(
                title = resolvedTitle,
                actions = combinedActions,
                scrollBehavior = scrollBehavior,
                colors = topAppBarColors
            )
        }
    }
}