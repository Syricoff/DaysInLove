package com.syricoff.daysinlove.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppPreferences
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.ui.components.calendar.AddEventSheet
import com.syricoff.daysinlove.ui.components.calendar.CalendarGrid
import com.syricoff.daysinlove.ui.components.calendar.CalendarHeader
import com.syricoff.daysinlove.ui.components.calendar.EventCard
import com.syricoff.daysinlove.ui.components.calendar.EventDetailSheet
import com.syricoff.daysinlove.ui.viewmodel.CalendarViewModel
import com.syricoff.daysinlove.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * Calendar screen showing important dates and allowing notes
 * Uses Material Design 3 components following existing app patterns
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(appPreferences: AppPreferences) {
    val context = LocalContext.current
    val viewModel: CalendarViewModel = viewModel(
        factory = ViewModelFactory(context, appPreferences)
    )
    
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val scope = rememberCoroutineScope()
    
    // Sheet states
    var showEventDetailSheet by remember { mutableStateOf(false) }
    var showAddEventSheet by remember { mutableStateOf(false) }
    var selectedEventForDetail by remember { mutableStateOf<CalendarEvent?>(null) }
    var dateForNewEvent by remember { mutableStateOf<LocalDate?>(null) }
    
    // Widget selector dropdown
    var showWidgetSelector by remember { mutableStateOf(false) }
    
    // Pager state for month navigation
    val initialPage = 500 // Start in the middle to allow going back
    val pagerState = rememberPagerState(initialPage = initialPage) { 1000 }
    
    // Sync pager with viewModel
    LaunchedEffect(pagerState.currentPage) {
        val monthOffset = pagerState.currentPage - initialPage
        val targetMonth = YearMonth.now().plusMonths(monthOffset.toLong())
        if (targetMonth != uiState.currentMonth) {
            viewModel.navigateToMonth(targetMonth)
        }
    }
    
    // Get start dates for highlighting
    val startDates = remember(uiState.widgets) {
        uiState.widgets.map { widget ->
            java.time.Instant.ofEpochMilli(widget.startDateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        }
    }
    
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    if (uiState.widgets.size > 1) {
                        // Show widget selector if multiple widgets
                        TextButton(
                            onClick = { showWidgetSelector = true }
                        ) {
                            Text(
                                text = if (uiState.showAllWidgets) 
                                    stringResource(R.string.tab_all_events) 
                                else 
                                    uiState.selectedWidget?.title ?: stringResource(R.string.tab_calendar),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = stringResource(R.string.select_widget),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        DropdownMenu(
                            expanded = showWidgetSelector,
                            onDismissRequest = { showWidgetSelector = false }
                        ) {
                            // "All events" option
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.tab_all_events)) },
                                onClick = {
                                    viewModel.selectAllWidgets()
                                    showWidgetSelector = false
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.SelectAll,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = if (uiState.showAllWidgets) {
                                    { Icon(Icons.Default.Check, null) }
                                } else null
                            )
                            
                            HorizontalDivider()
                            
                            uiState.widgets.forEach { widget ->
                                DropdownMenuItem(
                                    text = { Text(widget.title) },
                                    onClick = {
                                        viewModel.selectWidget(widget)
                                        showWidgetSelector = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(widget.icon.resId),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    },
                                    trailingIcon = if (!uiState.showAllWidgets && widget == uiState.selectedWidget) {
                                        { Icon(Icons.Default.Check, null) }
                                    } else null
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.calendar_title),
                            fontWeight = FontWeight.Bold
                        )
                    }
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
        },
        floatingActionButton = {
            if (uiState.hasWidgets && uiState.selectedDate != null) {
                FloatingActionButton(
                    onClick = {
                        dateForNewEvent = uiState.selectedDate
                        showAddEventSheet = true
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_event))
                }
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            !uiState.hasWidgets -> {
                EmptyCalendarState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    // Calendar header with month navigation
                    item {
                        CalendarHeader(
                            currentMonth = uiState.currentMonth,
                            onPreviousMonth = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            onNextMonth = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    
                    // Calendar grid with pager for swiping
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.large
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val monthOffset = page - initialPage
                                val displayMonth = YearMonth.now().plusMonths(monthOffset.toLong())
                                
                                CalendarGrid(
                                    yearMonth = displayMonth,
                                    selectedDate = if (displayMonth == uiState.currentMonth) uiState.selectedDate else null,
                                    events = if (displayMonth == uiState.currentMonth) uiState.eventsForMonth else emptyList(),
                                    startDates = startDates,
                                    onDateSelected = { date ->
                                        viewModel.selectDate(date)
                                    },
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    
                    // Selected date events
                    if (uiState.selectedDate != null && uiState.selectedDateEvents.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Text(
                                text = stringResource(R.string.events_on_day),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        
                        items(
                            items = uiState.selectedDateEvents,
                            key = { it.id }
                        ) { event ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically { it / 2 }
                            ) {
                                EventCard(
                                    event = event,
                                    onClick = {
                                        selectedEventForDetail = event
                                        showEventDetailSheet = true
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    
                    // Upcoming events section
                    if (uiState.upcomingEvents.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Text(
                                text = stringResource(R.string.upcoming_events),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        
                        items(
                            items = uiState.upcomingEvents,
                            key = { "upcoming_${it.id}" }
                        ) { event ->
                            EventCard(
                                event = event,
                                onClick = {
                                    selectedEventForDetail = event
                                    showEventDetailSheet = true
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Event detail bottom sheet
    if (showEventDetailSheet && selectedEventForDetail != null) {
        EventDetailSheet(
            event = selectedEventForDetail!!,
            onDismiss = {
                showEventDetailSheet = false
                selectedEventForDetail = null
            },
            onSave = { customTitle, note ->
                viewModel.saveEventCustomization(
                    event = selectedEventForDetail!!,
                    customTitle = customTitle,
                    note = note
                )
                showEventDetailSheet = false
                selectedEventForDetail = null
            },
            onExportToCalendar = {
                viewModel.exportToGoogleCalendar(selectedEventForDetail!!)
            }
        )
    }
    
    // Add event bottom sheet
    if (showAddEventSheet && dateForNewEvent != null) {
        AddEventSheet(
            date = dateForNewEvent!!,
            onDismiss = {
                showAddEventSheet = false
                dateForNewEvent = null
            },
            onSave = { title, note ->
                viewModel.addCustomEvent(
                    date = dateForNewEvent!!,
                    title = title,
                    note = note
                )
                showAddEventSheet = false
                dateForNewEvent = null
            }
        )
    }
}

@Composable
private fun EmptyCalendarState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.no_widgets_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.no_widgets_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
