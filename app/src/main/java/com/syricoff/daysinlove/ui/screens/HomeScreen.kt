package com.syricoff.daysinlove.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.ui.components.*
import com.syricoff.daysinlove.ui.viewmodel.HomeUiState
import com.syricoff.daysinlove.ui.viewmodel.HomeViewModel
import com.syricoff.daysinlove.ui.viewmodel.ViewModelFactory
import com.syricoff.daysinlove.util.DateUtils
import kotlin.math.absoluteValue

/**
 * Home screen with Material Design 3 components
 * Displays widget list and summary with proper state management
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    appPreferences: AppPreferences,
    initialWidgetId: Int? = null
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(factory = ViewModelFactory(context, appPreferences))
    
    LaunchedEffect(initialWidgetId) {
        if (initialWidgetId != null) {
            viewModel.selectWidgetById(initialWidgetId)
        }
    }
    
    val uiState by viewModel.uiState.collectAsState()
    val selectedWidget by viewModel.selectedWidget.collectAsState()
    
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is HomeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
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
                val widgets = (uiState as HomeUiState.Success).widgets
                
                // Determine initial page based on selectedWidget
                val initialPage = remember(widgets, selectedWidget) {
                    selectedWidget?.let { selected ->
                        val index = widgets.indexOfFirst { it.widgetId == selected.widgetId }
                        if (index != -1) index else 0
                    } ?: 0
                }
                
                val pagerState = rememberPagerState(initialPage = initialPage) { widgets.size }
                
                // Sync pager selection with ViewModel
                LaunchedEffect(pagerState.currentPage) {
                    if (widgets.isNotEmpty()) {
                        viewModel.selectWidget(widgets[pagerState.currentPage])
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    item {
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 48.dp),
                            pageSpacing = 16.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) { page ->
                            val widget = widgets[page]
                            
                            // Calculate animation values
                            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val absOffset = pageOffset.absoluteValue
                            
                            WidgetSummaryCard(
                                widget = widget,
                                modifier = Modifier.graphicsLayer {
                                    val scale = lerp(
                                        start = 0.85f,
                                        stop = 1f,
                                        fraction = 1f - absOffset.coerceIn(0f, 1f)
                                    )
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = lerp(
                                        start = 0.5f,
                                        stop = 1f,
                                        fraction = 1f - absOffset.coerceIn(0f, 1f)
                                    )
                                }
                            )
                        }
                    }
                    
                    selectedWidget?.let { widget ->
                        item {
                            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                MilestoneTimeline(widget = widget)
                            }
                        }
                    }
                }

                // Celebration Effect
                val showCelebration = remember(selectedWidget) {
                    selectedWidget?.let { widget ->
                        val dayCount = DateUtils.daysBetween(widget.startDateMillis)
                        dayCount > 0 && (dayCount % 100 == 0L || dayCount % 365 == 0L)
                    } ?: false
                }
                
                ConfettiEffect(
                    isVisible = showCelebration
                )
            }
            is HomeUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorState(
                        message = (uiState as HomeUiState.Error).message,
                        onRetry = { viewModel.refresh() }
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.error_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}
