package com.syricoff.daysinlove.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * Layout bucket the widget is rendered in.
 *
 * Launchers can resize widgets freely, so the widget uses both dimensions
 * instead of only the width. This enables dedicated compact, square, wide and
 * tall layouts.
 */
enum class WidgetLayoutMode {
    COMPACT,
    SQUARE,
    WIDE,
    TALL
}

/**
 * Shared sizing logic for widget layout.
 * Used by both actual widget and configuration preview to ensure consistency.
 * Implements adaptive sizing based on widget dimensions and content length.
 */
object WidgetSizing {

    /**
     * Size breakpoints for responsive layout
     */
    private const val COMPACT_THRESHOLD = 110f
    private const val SMALL_WIDTH_THRESHOLD = 100f
    private const val MEDIUM_WIDTH_THRESHOLD = 250f
    private const val WIDE_THRESHOLD = 180f
    private const val ASPECT_RATIO_THRESHOLD = 1.15f

    /**
     * Resolves the layout bucket for the current widget size.
     */
    fun resolveLayoutMode(widgetWidth: Dp, widgetHeight: Dp): WidgetLayoutMode =
        resolveLayoutMode(widgetWidth.value, widgetHeight.value)

    fun resolveLayoutMode(widgetWidthDp: Float, widgetHeightDp: Float): WidgetLayoutMode {
        val shortSide = min(widgetWidthDp, widgetHeightDp)
        val isWide = widgetWidthDp > widgetHeightDp * ASPECT_RATIO_THRESHOLD
        val isTall = widgetHeightDp > widgetWidthDp * ASPECT_RATIO_THRESHOLD

        return when {
            // Very short but wide widgets (for example 5x1) are horizontal.
            widgetHeightDp < COMPACT_THRESHOLD && isWide -> WidgetLayoutMode.WIDE
            // Very narrow but tall widgets (for example 1x5) are vertical.
            widgetWidthDp < COMPACT_THRESHOLD && isTall -> WidgetLayoutMode.TALL
            shortSide < COMPACT_THRESHOLD -> WidgetLayoutMode.COMPACT
            isWide && widgetWidthDp >= WIDE_THRESHOLD -> WidgetLayoutMode.WIDE
            isTall && widgetHeightDp >= WIDE_THRESHOLD -> WidgetLayoutMode.TALL
            else -> WidgetLayoutMode.SQUARE
        }
    }

    /**
     * Calculates icon size based on day count font size.
     * Icon size is proportional to the font size to maintain visual balance.
     */
    fun getIconSize(dayCountFontSize: TextUnit): Dp {
        val iconSizeDp = dayCountFontSize.value * 1.2f
        return iconSizeDp.dp
    }

    /**
     * Calculates day count font size based on widget dimensions and number length.
     * Automatically scales down for longer numbers to fit in available space.
     */
    fun getDayCountFontSize(
        widgetWidthDp: Float,
        widgetHeightDp: Float,
        dayCount: Long
    ): TextUnit {
        val shortSide = min(widgetWidthDp, widgetHeightDp)
        val baseSize = when {
            shortSide < 80f -> 28f
            shortSide < COMPACT_THRESHOLD -> 32f
            widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 34f
            widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 56f
            else -> 64f
        }

        // Количество цифр в числе
        val digitCount = dayCount.toString().length

        // Коэффициент масштабирования на основе количества цифр
        // Используем логарифмическую шкалу для плавного уменьшения
        val digitScaleFactor = when {
            digitCount <= 2 -> 1.1f
            digitCount == 3 -> 1f
            digitCount == 4 -> 0.8f
            digitCount == 5 -> 0.6f
            else -> max(0.4f, 1.0f / ln(digitCount.toFloat()))
        }

        val finalSize = baseSize * digitScaleFactor
        return min(max(finalSize, 20f), 150f).sp
    }

    /**
     * Backwards-compatible overload used by square previews.
     */
    fun getDayCountFontSize(widgetWidthDp: Float, dayCount: Long): TextUnit =
        getDayCountFontSize(widgetWidthDp, widgetWidthDp, dayCount)

    /**
     * Calculates title font size based on widget dimensions and title length.
     */
    fun getTitleFontSize(
        widgetWidthDp: Float,
        widgetHeightDp: Float,
        titleLength: Int = 0
    ): TextUnit {
        val shortSide = min(widgetWidthDp, widgetHeightDp)
        val baseSize = when {
            shortSide < 80f -> 9f
            shortSide < COMPACT_THRESHOLD -> 11f
            widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 12f
            widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 14f
            else -> 16f
        }

        val lengthFactor = if (titleLength > 0) {
            when {
                titleLength <= 15 -> 1.0f
                titleLength <= 25 -> 0.9f
                titleLength <= 35 -> 0.8f
                else -> 0.75f
            }
        } else {
            1.0f
        }

        return (baseSize * lengthFactor).sp
    }

    fun getTitleFontSize(widgetWidthDp: Float, titleLength: Int = 0): TextUnit =
        getTitleFontSize(widgetWidthDp, widgetWidthDp, titleLength)

    /**
     * Calculates outer padding based on widget width and layout mode.
     */
    fun getOuterPadding(widgetWidthDp: Float, widgetHeightDp: Float): Dp {
        val mode = resolveLayoutMode(widgetWidthDp, widgetHeightDp)
        return when (mode) {
            WidgetLayoutMode.COMPACT -> 5.dp
            WidgetLayoutMode.WIDE -> 8.dp
            WidgetLayoutMode.TALL -> 10.dp
            WidgetLayoutMode.SQUARE -> if (widgetWidthDp >= MEDIUM_WIDTH_THRESHOLD) 12.dp else 10.dp
        }
    }

    fun getOuterPadding(widgetWidthDp: Float): Dp =
        getOuterPadding(widgetWidthDp, widgetWidthDp)

    /**
     * Corner radius adapts to tiny 1x1 widgets so the shape stays readable.
     */
    fun getCornerRadius(widgetWidthDp: Float, widgetHeightDp: Float): Dp {
        val shortSide = min(widgetWidthDp, widgetHeightDp)
        return min(36f, max(16f, shortSide * 0.24f)).dp
    }

    /**
     * Calculates compact spacing based on font size to compensate for built-in font metrics.
     */
    fun getCompactSpacingForFontSize(fontSize: TextUnit): Dp {
        val fontSizeDp = fontSize.value
        val factor = if (fontSizeDp < 36f) -0.1f else -0.25f
        return (fontSizeDp * factor).dp
    }

    /**
     * Calculates adaptive spacer height between title and day count.
     */
    fun getTitleToCountSpacerHeight(
        widgetWidthDp: Float,
        widgetHeightDp: Float,
        titleFontSize: TextUnit
    ): Dp {
        val mode = resolveLayoutMode(widgetWidthDp, widgetHeightDp)
        val baseSpacing = when (mode) {
            WidgetLayoutMode.COMPACT -> 1.dp
            WidgetLayoutMode.WIDE -> 2.dp
            WidgetLayoutMode.TALL -> 8.dp
            WidgetLayoutMode.SQUARE -> 4.dp
        }
        val fontAdjustment = (titleFontSize.value * 0.1f).dp
        return baseSpacing + fontAdjustment
    }

    fun getTitleToCountSpacerHeight(widgetWidthDp: Float, titleFontSize: TextUnit): Dp =
        getTitleToCountSpacerHeight(widgetWidthDp, widgetWidthDp, titleFontSize)

    /**
     * Calculates adaptive spacer height between day count and icon.
     */
    fun getCountToIconSpacerHeight(
        widgetWidthDp: Float,
        widgetHeightDp: Float,
        dayCountFontSize: TextUnit
    ): Dp {
        val mode = resolveLayoutMode(widgetWidthDp, widgetHeightDp)
        val baseSpacing = when (mode) {
            WidgetLayoutMode.COMPACT -> 2.dp
            WidgetLayoutMode.WIDE -> 4.dp
            WidgetLayoutMode.TALL -> 10.dp
            WidgetLayoutMode.SQUARE -> 6.dp
        }
        val fontAdjustment = (dayCountFontSize.value * 0.05f).dp
        return baseSpacing + fontAdjustment
    }

    fun getCountToIconSpacerHeight(widgetWidthDp: Float, dayCountFontSize: TextUnit): Dp =
        getCountToIconSpacerHeight(widgetWidthDp, widgetWidthDp, dayCountFontSize)

    /**
     * Thickness of the contrast frame around the Classic and Split cards.
     * Kept thinner than the raw content padding, but thick enough to read as a
     * deliberate outline instead of a hairline.
     */
    fun getCardFramePadding(outerPadding: Dp): Dp =
        (outerPadding.value * 0.7f).coerceIn(5f, 8f).dp

    /**
     * Counter font size for the Split design. The counter only gets half of the
     * widget width, so it is fitted continuously to that column instead of
     * reusing the width thresholds of the full-widget layout (which caused
     * abrupt size jumps while resizing).
     */
    fun getSplitCountFontSize(
        columnWidthDp: Float,
        maxFontDp: Float,
        dayCount: Long
    ): TextUnit {
        val digits = dayCount.toString().length.coerceAtLeast(1)
        // Inter digits are roughly 0.66 em wide at bold weights; keep a small
        // safety margin so the number never gets clipped by the divider.
        val fitted = columnWidthDp / (digits * 0.66f)
        return min(fitted, maxFontDp).coerceIn(14f, 96f).sp
    }

    /**
     * Width for the Minimal design accent line. Glance cannot measure text, so
     * the width is estimated from the digit count and font size and then capped
     * to the available widget width.
     */
    fun getUnderlineWidth(
        widgetWidthDp: Float,
        fontSize: TextUnit,
        dayCount: Long
    ): Dp {
        val digits = dayCount.toString().length.coerceAtLeast(1)
        val estimated = digits * fontSize.value * 0.62f + 2f
        val maxWidth = (widgetWidthDp - 24f).coerceAtLeast(12f)
        return min(estimated, maxWidth).dp
    }

    /**
     * Height of the vertical divider in the Split design.
     */
    fun getDividerHeight(widgetHeightDp: Float): Dp =
        min(72f, max(24f, widgetHeightDp * 0.5f)).dp

    /**
     * Width of the horizontal divider used by tall Split widgets.
     */
    fun getDividerWidth(widgetWidthDp: Float): Dp =
        min(48f, max(20f, widgetWidthDp * 0.28f)).dp
}
