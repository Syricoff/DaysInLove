package com.syricoff.daysinlove.widget

import androidx.compose.ui.unit.dp
import com.syricoff.daysinlove.data.WidgetDesign
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class WidgetSizingTest : StringSpec({

    "square widgets use the square layout" {
        WidgetSizing.resolveLayoutMode(146.dp, 146.dp) shouldBe WidgetLayoutMode.SQUARE
    }

    "wide widgets use the wide layout" {
        WidgetSizing.resolveLayoutMode(292.dp, 146.dp) shouldBe WidgetLayoutMode.WIDE
    }

    "tall widgets use the tall layout" {
        WidgetSizing.resolveLayoutMode(146.dp, 292.dp) shouldBe WidgetLayoutMode.TALL
    }

    "tiny widgets use the compact layout" {
        WidgetSizing.resolveLayoutMode(73.dp, 73.dp) shouldBe WidgetLayoutMode.COMPACT
    }

    "very short wide widgets stay horizontal" {
        WidgetSizing.resolveLayoutMode(530.dp, 73.dp) shouldBe WidgetLayoutMode.WIDE
    }

    "very narrow tall widgets stay vertical" {
        WidgetSizing.resolveLayoutMode(73.dp, 530.dp) shouldBe WidgetLayoutMode.TALL
    }

    "smaller widgets get smaller outer padding" {
        (WidgetSizing.getOuterPadding(73f, 73f).value <
            WidgetSizing.getOuterPadding(292f, 292f).value) shouldBe true
    }

    "unknown design names fall back to classic" {
        WidgetDesign.fromName("SOMETHING_NEW") shouldBe WidgetDesign.CLASSIC
        WidgetDesign.fromName(null) shouldBe WidgetDesign.CLASSIC
    }

    "design names round-trip" {
        WidgetDesign.entries.forEach { design ->
            WidgetDesign.fromName(design.name) shouldBe design
        }
    }

    "split counter scales continuously with the column width" {
        val narrow = WidgetSizing.getSplitCountFontSize(60f, 70f, 923)
        val medium = WidgetSizing.getSplitCountFontSize(100f, 70f, 923)
        val wide = WidgetSizing.getSplitCountFontSize(160f, 70f, 923)

        (narrow.value < medium.value) shouldBe true
        (medium.value < wide.value) shouldBe true
    }

    "split counter fits into its half of the widget" {
        val digits = 923L.toString().length
        val columnWidth = 61f
        val font = WidgetSizing.getSplitCountFontSize(columnWidth, 70f, 923)

        (font.value * digits * 0.66f <= columnWidth + 0.01f) shouldBe true
    }
})
