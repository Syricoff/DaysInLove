package com.syricoff.daysinlove.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syricoff.daysinlove.data.AppTheme
import com.syricoff.daysinlove.data.WidgetDesign
import com.syricoff.daysinlove.data.WidgetIcon
import com.syricoff.daysinlove.ui.theme.DaysInLoveTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetPreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersEveryWidgetDesign() {
        val startDateMillis = System.currentTimeMillis()

        composeRule.setContent {
            DaysInLoveTheme(appTheme = AppTheme.default()) {
                Column {
                    WidgetDesign.entries.forEach { design ->
                        WidgetPreview(
                            title = "Test",
                            startDateMillis = startDateMillis,
                            icon = WidgetIcon.HEART,
                            design = design
                        )
                    }
                }
            }
        }

        composeRule.onAllNodesWithText("Test").assertCountEquals(WidgetDesign.entries.size)
    }
}
