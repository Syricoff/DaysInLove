package com.syricoff.daysinlove.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.AppContainer
import com.syricoff.daysinlove.domain.models.CalendarEvent
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventType
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.ui.components.calendar.AddEventSheet
import com.syricoff.daysinlove.ui.components.calendar.AgendaDateHeader
import com.syricoff.daysinlove.ui.components.calendar.AgendaRow
import com.syricoff.daysinlove.ui.components.calendar.CalendarGrid
import com.syricoff.daysinlove.ui.components.calendar.CalendarHeader
import com.syricoff.daysinlove.ui.components.calendar.EventDetailSheet
import com.syricoff.daysinlove.ui.components.common.AppEmptyState
import com.syricoff.daysinlove.ui.components.common.AppLoadingIndicator
import com.syricoff.daysinlove.ui.components.common.SectionCard
import com.syricoff.daysinlove.ui.theme.FloatingToolbarBottomPadding
import com.syricoff.daysinlove.ui.theme.FloatingToolbarFabPadding
import com.syricoff.daysinlove.ui.viewmodel.CalendarUiState
import com.syricoff.daysinlove.ui.viewmodel.CalendarViewModel
import com.syricoff.daysinlove.ui.viewmodel.ViewModelFactory
import com.syricoff.daysinlove.util.DateUtils
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private enum class CalendarViewMode { DAY, UPCOMING }

/**
 * Calendar with an always-visible month grid and a Day / Upcoming agenda below.
 * The grid remains the at-a-glance anchor; the agenda is the primary content.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CalendarScreen(container: AppContainer) {
    val viewModel: CalendarViewModel = viewModel(factory = ViewModelFactory(container))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showEventDetailSheet by remember { mutableStateOf(false) }
    var showAddEventSheet by remember { mutableStateOf(false) }
    var selectedEventForDetail by remember { mutableStateOf<CalendarEvent?>(null) }
    var dateForNewEvent by remember { mutableStateOf<LocalDate?>(null) }
    var showWidgetSelector by remember { mutableStateOf(false) }
    var viewMode by rememberSaveable { mutableStateOf(CalendarViewMode.DAY) }

    val baseMonth = remember { YearMonth.now() }
    val initialPage = 500
    val pagerState = rememberPagerState(initialPage = initialPage) { 1000 }

    LaunchedEffect(pagerState.currentPage) {
        val monthOffset = pagerState.currentPage - initialPage
        val targetMonth = baseMonth.plusMonths(monthOffset.toLong())
        if (targetMonth != uiState.currentMonth) {
            viewModel.navigateToMonth(targetMonth)
        }
    }

    val startDates = remember(uiState.widgets, uiState.selectedWidget, uiState.showAllWidgets) {
        val relevantWidgets = if (uiState.showAllWidgets) {
            uiState.widgets
        } else {
            listOfNotNull(uiState.selectedWidget)
        }
        relevantWidgets.map { widget ->
            DateUtils.epochMillisToLocalDate(widget.startDateMillis)
        }
    }

    val upcomingGroups = remember(uiState.eventsForMonth, uiState.selectedDate) {
        val today = LocalDate.now()
        uiState.eventsForMonth
            .filter { DateUtils.epochMillisToLocalDate(it.dateMillis) >= today }
            .sortedBy { it.dateMillis }
            .groupBy { DateUtils.epochMillisToLocalDate(it.dateMillis) }
            .toSortedMap()
            .toList()
    }

    Scaffold(
        topBar = {
            CalendarTopBar(
                uiState = uiState,
                showWidgetSelector = showWidgetSelector,
                onShowWidgetSelector = { showWidgetSelector = true },
                onDismissWidgetSelector = { showWidgetSelector = false },
                onSelectAllWidgets = {
                    viewModel.selectAllWidgets()
                    showWidgetSelector = false
                },
                onSelectWidget = { widget ->
                    viewModel.selectWidget(widget)
                    showWidgetSelector = false
                },
                onRefresh = { viewModel.refresh() }
            )
        },
        floatingActionButton = {
            if (uiState.hasWidgets) {
                ExtendedFloatingActionButton(
                    onClick = {
                        dateForNewEvent = uiState.selectedDate ?: LocalDate.now()
                        showAddEventSheet = true
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.add_event)) },
                    modifier = Modifier.padding(bottom = FloatingToolbarFabPadding),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                AppLoadingIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            !uiState.hasWidgets -> {
                AppEmptyState(
                    icon = Icons.Default.CalendarMonth,
                    title = stringResource(R.string.no_widgets_title),
                    message = stringResource(R.string.no_widgets_message),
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
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = FloatingToolbarBottomPadding + 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                            showToday = uiState.currentMonth != YearMonth.now(),
                            onToday = {
                                val monthOffset = ChronoUnit.MONTHS.between(
                                    baseMonth,
                                    YearMonth.now()
                                ).toInt()
                                scope.launch {
                                    pagerState.animateScrollToPage(initialPage + monthOffset)
                                }
                                viewModel.goToToday()
                            }
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.large
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val displayMonth = baseMonth.plusMonths((page - initialPage).toLong())
                                CalendarGrid(
                                    yearMonth = displayMonth,
                                    selectedDate = if (displayMonth == uiState.currentMonth) {
                                        uiState.selectedDate
                                    } else {
                                        null
                                    },
                                    events = if (displayMonth == uiState.currentMonth) {
                                        uiState.eventsForMonth
                                    } else {
                                        emptyList()
                                    },
                                    startDates = startDates,
                                    onDateSelected = viewModel::selectDate,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        CalendarViewToggle(
                            selected = viewMode,
                            onSelect = { viewMode = it }
                        )
                    }

                    when (viewMode) {
                        CalendarViewMode.DAY -> {
                            val date = uiState.selectedDate
                            if (date == null) {
                                item {
                                    SectionCard(modifier = Modifier.padding(top = 8.dp)) {
                                        Text(
                                            text = stringResource(R.string.select_day_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else if (uiState.selectedDateEvents.isEmpty()) {
                                item {
                                    SectionCard(modifier = Modifier.padding(top = 8.dp)) {
                                        Text(
                                            text = stringResource(R.string.no_events_on_day),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                item {
                                    AgendaDateHeader(
                                        date = date,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                                items(
                                    items = uiState.selectedDateEvents,
                                    key = { "day_${it.id}" }
                                ) { event ->
                                    AgendaRow(
                                        event = event,
                                        onClick = {
                                            selectedEventForDetail = event
                                            showEventDetailSheet = true
                                        }
                                    )
                                }
                            }
                        }

                        CalendarViewMode.UPCOMING -> {
                            if (upcomingGroups.isEmpty()) {
                                item {
                                    SectionCard(modifier = Modifier.padding(top = 8.dp)) {
                                        Text(
                                            text = stringResource(R.string.upcoming_empty),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                upcomingGroups.forEach { (date, events) ->
                                    stickyHeader(key = "header_$date") {
                                        AgendaDateHeader(date = date)
                                    }
                                    items(
                                        items = events,
                                        key = { "upcoming_${date}_${it.id}" }
                                    ) { event ->
                                        AgendaRow(
                                            event = event,
                                            onClick = {
                                                selectedEventForDetail = event
                                                showEventDetailSheet = true
                                            },
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEventDetailSheet && selectedEventForDetail != null) {
        EventDetailSheet(
            event = selectedEventForDetail!!,
            onDismiss = {
                showEventDetailSheet = false
                selectedEventForDetail = null
            },
            onSave = { customTitle, note ->
                val event = selectedEventForDetail!!
                if (event.type == EventType.CUSTOM) {
                    viewModel.updateCustomEvent(
                        CustomEvent(
                            id = event.id,
                            widgetId = event.widgetId,
                            dateMillis = event.dateMillis,
                            title = customTitle ?: event.originalTitle,
                            note = note,
                            googleCalendarEventId = event.googleCalendarEventId,
                            exportedAt = event.exportedAt
                        )
                    )
                } else {
                    viewModel.saveEventCustomization(
                        event = event,
                        customTitle = customTitle,
                        note = note
                    )
                }
                showEventDetailSheet = false
                selectedEventForDetail = null
            },
            onExportToCalendar = {
                selectedEventForDetail?.let { event ->
                    val exported = viewModel.exportToGoogleCalendar(event)
                    if (exported) {
                        selectedEventForDetail = event.copy(
                            exportedAt = System.currentTimeMillis()
                        )
                    }
                }
            },
            onDelete = {
                selectedEventForDetail?.let { event ->
                    if (event.type == EventType.CUSTOM) {
                        viewModel.deleteCustomEvent(event.id)
                    }
                }
                showEventDetailSheet = false
                selectedEventForDetail = null
            }
        )
    }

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
private fun CalendarViewToggle(
    selected: CalendarViewMode,
    onSelect: (CalendarViewMode) -> Unit
) {
    val modes = listOf(CalendarViewMode.DAY, CalendarViewMode.UPCOMING)

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                label = {
                    Text(
                        stringResource(
                            if (mode == CalendarViewMode.DAY) {
                                R.string.view_day
                            } else {
                                R.string.view_upcoming
                            }
                        ),
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }
            )
        }
    }
}

@Composable
private fun CalendarTopBar(
    uiState: CalendarUiState,
    showWidgetSelector: Boolean,
    onShowWidgetSelector: () -> Unit,
    onDismissWidgetSelector: () -> Unit,
    onSelectAllWidgets: () -> Unit,
    onSelectWidget: (WidgetInfo) -> Unit,
    onRefresh: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.calendar_title),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh)
                    )
                }
            }

            if (uiState.widgets.size > 1) {
                Box {
                    AssistChip(
                        onClick = onShowWidgetSelector,
                        label = {
                            Text(
                                text = if (uiState.showAllWidgets) {
                                    stringResource(R.string.tab_all_events)
                                } else {
                                    uiState.selectedWidget?.title
                                        ?: stringResource(R.string.tab_calendar)
                                }
                            )
                        },
                        leadingIcon = {
                            val selected = uiState.selectedWidget
                            if (!uiState.showAllWidgets && selected != null) {
                                Icon(
                                    painter = painterResource(selected.icon.resId),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.SelectAll,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = stringResource(R.string.select_widget)
                            )
                        }
                    )

                    DropdownMenu(
                        expanded = showWidgetSelector,
                        onDismissRequest = onDismissWidgetSelector
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.tab_all_events)) },
                            onClick = onSelectAllWidgets,
                            leadingIcon = {
                                Icon(Icons.Default.SelectAll, contentDescription = null)
                            },
                            trailingIcon = if (uiState.showAllWidgets) {
                                { Icon(Icons.Default.Check, null) }
                            } else null
                        )

                        HorizontalDivider()

                        uiState.widgets.forEach { widget ->
                            DropdownMenuItem(
                                text = { Text(widget.title) },
                                onClick = { onSelectWidget(widget) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(widget.icon.resId),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                trailingIcon = if (
                                    !uiState.showAllWidgets && widget == uiState.selectedWidget
                                ) {
                                    { Icon(Icons.Default.Check, null) }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }
}
