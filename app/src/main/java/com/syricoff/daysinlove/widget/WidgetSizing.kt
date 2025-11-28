package com.syricoff.daysinlove.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * Shared sizing logic for widget layout.
 * Used by both actual widget and configuration preview to ensure consistency.
 * Implements adaptive sizing based on widget dimensions and content length.
 */
object WidgetSizing {
    
    /**
     * Size breakpoints for responsive layout
     */
    private const val SMALL_WIDTH_THRESHOLD = 100f
    private const val MEDIUM_WIDTH_THRESHOLD = 250f

    /**
     * Calculates icon size based on day count font size
     * Icon size is proportional to the font size to maintain visual balance
     * 
     * @param dayCountFontSize The font size of the day counter
     * @return Icon size proportional to font size (approximately 80-100% of font size)
     */
    fun getIconSize(dayCountFontSize: TextUnit): Dp {
        val iconSizeDp = dayCountFontSize.value * 1.2f
        
        return iconSizeDp.dp
    }
    
    /**
     * Calculates day count font size based on widget width and number length
     * Automatically scales down for longer numbers to fit in available space
     */
    fun getDayCountFontSize(
        widgetWidthDp: Float,
        dayCount: Long,
    ): TextUnit {
        // Базовый размер в зависимости от ширины виджета
        val baseSize = when {
            widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 42f
            widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 56f
            else -> 64f
        }
        
        // Количество цифр в числе
        val digitCount = dayCount.toString().length
        
        // Коэффициент масштабирования на основе количества цифр
        // Используем логарифмическую шкалу для плавного уменьшения
        val digitScaleFactor = when {
            digitCount <= 2 -> 1.1f      // 1-99: 115%
            digitCount == 3 -> 1f     // 100-999: полный размер
            digitCount == 4 -> 0.8f     // 1000-9999: 70%
            digitCount == 5 -> 0.6f     // 10000-99999: 60%
            else -> max(0.4f, 1.0f / ln(digitCount.toFloat())) // 100000+: динамическое уменьшение
        }
        
        // Финальный размер с учетом всех факторов
        val finalSize = baseSize * digitScaleFactor
        
        // Ограничиваем минимальный и максимальный размер
        return min(max(finalSize, 24f), 150f).sp
    }
    
    /**
     * Calculates title font size based on widget width and title length
     */
    fun getTitleFontSize(widgetWidthDp: Float, titleLength: Int = 0): TextUnit {
        val baseSize = when {
            widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 12f
            widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 14f
            else -> 16f
        }
        
        // Если заголовок длинный, уменьшаем размер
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
    
    /**
     * Calculates outer padding based on widget width
     */
    fun getOuterPadding(widgetWidthDp: Float): Dp = when {
        widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 6.dp
        widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 8.dp
        else -> 10.dp
    }
    
    /**
     * Calculates compact spacing based on font size to compensate for built-in font metrics.
     * Uses a percentage of the font size to maintain proportional spacing regardless of text size.
     * 
     * @param fontSize The font size in sp
     * @return Negative padding proportional to font size (approximately 25% of font size)
     */
    fun getCompactSpacingForFontSize(fontSize: TextUnit): Dp {
        // Convert sp to dp (approximately 1:1 on most devices)
        val fontSizeDp = fontSize.value
        // Use 25% of font size as negative padding to compensate for font metrics
        return (fontSizeDp * -0.25f).dp
    }
    
    /**
     * Calculates adaptive spacer height between title and day count
     * Scales based on widget width and title font size
     */
    fun getTitleToCountSpacerHeight(widgetWidthDp: Float, titleFontSize: TextUnit): Dp {
        val baseSpacing = when {
            widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 2.dp
            widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 4.dp
            else -> 6.dp
        }
        // Adjust based on title font size - smaller fonts need less spacing
        val fontAdjustment = (titleFontSize.value * 0.1f).dp
        return baseSpacing + fontAdjustment
    }
    
    /**
     * Calculates adaptive spacer height between day count and icon
     * Scales based on widget width and day count font size
     */
    fun getCountToIconSpacerHeight(widgetWidthDp: Float, dayCountFontSize: TextUnit): Dp {
        val baseSpacing = when {
            widgetWidthDp < SMALL_WIDTH_THRESHOLD -> 4.dp
            widgetWidthDp < MEDIUM_WIDTH_THRESHOLD -> 6.dp
            else -> 12.dp
        }
        // Adjust based on day count font size - larger numbers need more spacing
        val fontAdjustment = (dayCountFontSize.value * 0.05f).dp
        return baseSpacing + fontAdjustment
    }
}
