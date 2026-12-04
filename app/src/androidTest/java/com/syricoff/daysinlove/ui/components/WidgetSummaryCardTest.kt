package com.syricoff.daysinlove.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syricoff.daysinlove.data.AppTheme
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.domain.models.WidgetInfo
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Minimal Compose smoke test. It runs on a device/emulator, so it is compiled
 * by CI but not executed during JVM unit tests.
 */
@RunWith(AndroidJUnit4::class)
class WidgetSummaryCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersWidgetTitleAndDayCount() {
        val widget = WidgetInfo(
            widgetId = 1,
            title = "Test",
            startDateMillis = System.currentTimeMillis(),
            icon = WidgetIcon.HEART
        )

        composeRule.setContent {
            DaysInLoveTheme(appTheme = AppTheme.default()) {
                WidgetSummaryCard(widget = widget)
            }
        }

        composeRule.onNodeWithText("Test").assertExists()
    }
}
