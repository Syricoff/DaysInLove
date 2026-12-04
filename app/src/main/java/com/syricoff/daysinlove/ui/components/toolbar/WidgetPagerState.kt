package com.syricoff.daysinlove.ui.components.toolbar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Home screen widget pager index — separate from bottom navigation selection.
 */
object WidgetPagerState {
    var currentIndex by mutableIntStateOf(0)
}
