package com.syricoff.daysinlove.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppContainer
import com.syricoff.daysinlove.ui.components.ConfettiEffect
import com.syricoff.daysinlove.ui.components.EmptyWidgetState
import com.syricoff.daysinlove.ui.components.MilestoneTimeline
import com.syricoff.daysinlove.ui.components.WidgetSummaryCard
import com.syricoff.daysinlove.ui.components.common.AppErrorState
import com.syricoff.daysinlove.ui.components.common.AppLoadingIndicator
import com.syricoff.daysinlove.ui.components.common.ExpressiveTopAppBar
import com.syricoff.daysinlove.ui.components.toolbar.WidgetPagerState
import com.syricoff.daysinlove.ui.navigation.WidgetLaunchRequest
import com.syricoff.daysinlove.ui.theme.FloatingToolbarBottomPadding
import com.syricoff.daysinlove.ui.viewmodel.HomeUiState
import com.syricoff.daysinlove.ui.viewmodel.HomeViewModel
import com.syricoff.daysinlove.ui.viewmodel.ViewModelFactory
import com.syricoff.daysinlove.util.DateUtils
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * Home: a swipeable postcard stack for each widget followed by a vertical
 * milestone timeline for the selected widget.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    widgetLaunchRequest: WidgetLaunchRequest? = null
) {
    val viewModel: HomeViewModel = viewModel(factory = ViewModelFactory(container))

    LaunchedEffect(widgetLaunchRequest?.requestId) {
        widgetLaunchRequest?.let { viewModel.selectWidgetById(it.widgetId) }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedWidget by viewModel.selectedWidget.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExpressiveTopAppBar(
                title = stringResource(R.string.home_title),
                isLarge = true,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                AppLoadingIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            is HomeUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    EmptyWidgetState()
                }
            }

            is HomeUiState.Success -> {
                val widgets = state.widgets
                val initialPage = remember(widgets, selectedWidget) {
                    selectedWidget?.let { selected ->
                        widgets.indexOfFirst { it.widgetId == selected.widgetId }
                            .takeIf { it >= 0 }
                    } ?: 0
                }
                val pagerState = rememberPagerState(initialPage = initialPage) { widgets.size }
                val scope = rememberCoroutineScope()

                LaunchedEffect(widgetLaunchRequest?.requestId, widgets, pagerState) {
                    val requestedId = widgetLaunchRequest?.widgetId ?: return@LaunchedEffect
                    val targetPage = widgets.indexOfFirst { it.widgetId == requestedId }
                    if (targetPage >= 0 && pagerState.currentPage != targetPage) {
                        pagerState.scrollToPage(targetPage)
                    }
                }

                LaunchedEffect(pagerState.currentPage, widgets) {
                    if (widgets.isNotEmpty()) {
                        val page = pagerState.currentPage
                        viewModel.selectWidget(widgets[page])
                        WidgetPagerState.currentIndex = page
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    item {
                        Column {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                pageSpacing = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val widget = widgets[page]
                                val pageOffset =
                                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                val absOffset = pageOffset.absoluteValue

                                WidgetSummaryCard(
                                    widget = widget,
                                    modifier = Modifier.graphicsLayer {
                                        val fraction = 1f - absOffset.coerceIn(0f, 1f)
                                        val scale = lerp(start = 0.92f, stop = 1f, fraction = fraction)
                                        scaleX = scale
                                        scaleY = scale
                                        alpha = lerp(start = 0.6f, stop = 1f, fraction = fraction)
                                    }
                                )
                            }

                            if (widgets.size > 1) {
                                Spacer(modifier = Modifier.height(16.dp))
                                PagerIndicator(
                                    pageCount = widgets.size,
                                    currentPage = pagerState.currentPage,
                                    onPageSelected = { target ->
                                        scope.launch { pagerState.animateScrollToPage(target) }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp)
                                )
                            }
                        }
                    }

                    selectedWidget?.let { widget ->
                        item {
                            MilestoneTimeline(
                                widget = widget,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(FloatingToolbarBottomPadding))
                    }
                }

                val showCelebration = remember(selectedWidget) {
                    selectedWidget?.let { widget ->
                        val dayCount = DateUtils.daysBetween(widget.startDateMillis)
                        dayCount > 0 && (dayCount % 100 == 0L || dayCount % 365 == 0L)
                    } ?: false
                }

                ConfettiEffect(
                    isVisible = showCelebration,
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                        MaterialTheme.colorScheme.tertiary,
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer
                    )
                )
            }

            is HomeUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    AppErrorState(
                        message = state.message,
                        onRetry = { viewModel.refresh() }
                    )
                }
            }
        }
    }
}

@Composable
private fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val pageDescription = stringResource(R.string.page_x_of_y, index + 1, pageCount)
            val width by animateDpAsState(
                targetValue = if (selected) 28.dp else 8.dp,
                label = "pageIndicatorWidth"
            )
            val color by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                label = "pageIndicatorColor"
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(width = width, height = 8.dp)
                    .clip(CircleShape)
                    .background(color)
                    .clickable { onPageSelected(index) }
                    .semantics {
                        contentDescription = pageDescription
                    }
            )
        }
    }
}
