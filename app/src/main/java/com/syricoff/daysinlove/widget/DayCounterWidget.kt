package com.syricoff.daysinlove.widget

import android.content.Context
import android.content.Intent
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProviders
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders as Material3ColorProviders
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.syricoff.daysinlove.MainActivity
import com.syricoff.daysinlove.R
import com.syricoff.daysinlove.data.ColorSchemeType
import com.syricoff.daysinlove.data.WidgetDesign
import com.syricoff.daysinlove.data.WidgetPreferences
import com.syricoff.daysinlove.ui.navigation.EXTRA_WIDGET_ID
import com.syricoff.daysinlove.ui.theme.getStaticColorScheme
import com.syricoff.daysinlove.util.DateUtils
import kotlin.math.min

/**
 * Day Counter Widget implementation using Jetpack Glance. Displays the number of days since a
 * configured start date with Material Design 3 styling.
 *
 * Supports:
 * - Dynamic colors on Android 12+ (uses system wallpaper colors)
 * - Static color schemes (Blue, Green, Red, Purple)
 * - Light and dark theme adaptation
 * - Responsive layouts for compact, square, wide and tall widget sizes
 * - Three visual designs: Classic, Minimal and Split
 */
class DayCounterWidget : GlanceAppWidget() {

    companion object {
        // MD3 Expressive corner radius (aligned with app extraLarge shape scale)
        val WIDGET_CORNER_RADIUS = 36.dp
    }

    // Exact size mode keeps the widget visually consistent while still allowing
    // launchers to freely resize it in both directions.
    override val sizeMode: SizeMode = SizeMode.Exact

    // Use PreferencesGlanceStateDefinition for proper state management
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Resolve the AppWidget id without touching Glance's restricted API.
        val appWidgetId = try {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        } catch (e: Exception) {
            -1
        }
        // Build an Intent that opens MainActivity and passes the widget id
        val intent = Intent(context, MainActivity::class.java).apply {
            // Only add widget_id extra if we have a valid ID
            if (appWidgetId > 0) {
                putExtra(EXTRA_WIDGET_ID, appWidgetId)
            }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        provideContent {
            val prefs = currentState<Preferences>()
            val context = LocalContext.current
            val defaultTitle = context.getString(R.string.widget_default_title_text)
            val config = WidgetPreferences.getConfig(prefs, defaultTitle)

            // Dynamic colors are re-read on every update so a wallpaper change
            // (Material You palette) is reflected as soon as the widget refreshes.
            GlanceTheme(colors = getGlanceColorProviders(config.theme)) {
                WidgetContent(openIntent = intent)
            }
        }
    }
}

@Composable
private fun getGlanceColorProviders(type: ColorSchemeType): ColorProviders {
    val context = LocalContext.current
    return if (type == ColorSchemeType.MONET) {
        Material3ColorProviders(
            light = dynamicLightColorScheme(context),
            dark = dynamicDarkColorScheme(context)
        )
    } else {
        Material3ColorProviders(
            light = getStaticColorScheme(type, false),
            dark = getStaticColorScheme(type, true)
        )
    }
}

/**
 * Main widget content composable with Material Design 3 styling. Adapts layout based on available
 * widget size and the selected design. Reads state from Glance preferences.
 */
@Composable
private fun WidgetContent(openIntent: Intent) {
    val size = LocalSize.current
    val prefs = currentState<Preferences>()
    val context = LocalContext.current

    // Read widget configuration using WidgetPreferences
    val config = WidgetPreferences.getConfig(
        prefs,
        context.getString(R.string.widget_default_title_text)
    )

    // Calculate day count
    val dayCount = DateUtils.daysBetween(config.startDateMillis)

    val action = actionStartActivity(openIntent)

    WidgetLayout(
        title = config.title,
        dayCount = dayCount,
        startDateMillis = config.startDateMillis,
        iconResId = config.icon.resId,
        widgetWidth = size.width,
        widgetHeight = size.height,
        design = config.design,
        modifier = GlanceModifier.clickable(action)
    )
}

/**
 * Shared widget layout composable that can be used both in actual widget and preview.
 * Uses [WidgetSizing] for adaptive sizing based on content and dimensions.
 */
@Composable
fun WidgetLayout(
    title: String,
    dayCount: Long,
    startDateMillis: Long,
    iconResId: Int,
    widgetWidth: Dp,
    widgetHeight: Dp,
    design: WidgetDesign = WidgetDesign.CLASSIC,
    modifier: GlanceModifier = GlanceModifier
) {
    val widthValue = widgetWidth.value
    val heightValue = widgetHeight.value
    val mode = WidgetSizing.resolveLayoutMode(widthValue, heightValue)
    val isCompact = mode == WidgetLayoutMode.COMPACT

    val fontSize = WidgetSizing.getDayCountFontSize(widthValue, heightValue, dayCount)
    val titleFontSize = WidgetSizing.getTitleFontSize(widthValue, heightValue, title.length)
    val outerPadding = WidgetSizing.getOuterPadding(widthValue, heightValue)
    // Classic and Split draw a contrast frame around an inner card. The frame
    // is deliberately thinner than full content padding but not a hairline.
    val contentPadding = if (
        design == WidgetDesign.CLASSIC || design == WidgetDesign.SPLIT
    ) {
        WidgetSizing.getCardFramePadding(outerPadding)
    } else {
        outerPadding
    }
    val cornerRadius = WidgetSizing.getCornerRadius(widthValue, heightValue)
    val innerCornerRadius =
        (cornerRadius.value - (contentPadding.value * 0.5f)).coerceAtLeast(10f).dp

    val iconSize = WidgetSizing.getIconSize(fontSize)
    val titleToCountSpacing = WidgetSizing.getTitleToCountSpacerHeight(
        widthValue,
        heightValue,
        titleFontSize
    )
    val countToIconSpacing = WidgetSizing.getCountToIconSpacerHeight(
        widthValue,
        heightValue,
        fontSize
    )
    val dayCountSpacing = WidgetSizing.getCompactSpacingForFontSize(fontSize)
    val underlineWidth = WidgetSizing.getUnderlineWidth(widthValue, fontSize, dayCount)
    val dividerHeight = WidgetSizing.getDividerHeight(heightValue)
    val dividerWidth = WidgetSizing.getDividerWidth(widthValue)
    val splitFontSize = when (mode) {
        WidgetLayoutMode.COMPACT,
        WidgetLayoutMode.TALL -> fontSize
        WidgetLayoutMode.WIDE,
        WidgetLayoutMode.SQUARE -> WidgetSizing.getSplitCountFontSize(
            columnWidthDp = (widthValue - contentPadding.value * 2f - 10f) / 2f,
            maxFontDp = fontSize.value,
            dayCount = dayCount
        )
    }
    val splitSinceFontSize = if (mode == WidgetLayoutMode.SQUARE) 8.sp else 10.sp
    val showIcon = min(widthValue, heightValue) >= 96f
    val showSince = heightValue >= 240f && widthValue >= 110f
    val showSplitSince = widthValue >= 110f && heightValue >= 110f

    val context = LocalContext.current
    val sinceLabel = context.getString(
        R.string.since_date,
        DateUtils.formatDate(startDateMillis)
    )
    val contentColor = when (design) {
        WidgetDesign.CLASSIC,
        WidgetDesign.SPLIT -> GlanceTheme.colors.primary
        WidgetDesign.MINIMAL -> GlanceTheme.colors.onBackground
    }

    // Outer box with surface background
    Box(
        modifier = modifier
            .fillMaxSize()
            .cornerRadius(cornerRadius)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        when (design) {
            WidgetDesign.CLASSIC -> ClassicDesign(
                mode = mode,
                title = title,
                dayCount = dayCount,
                iconResId = iconResId,
                fontSize = fontSize,
                titleFontSize = titleFontSize,
                iconSize = iconSize,
                titleToCountSpacing = titleToCountSpacing,
                countToIconSpacing = countToIconSpacing,
                dayCountSpacing = dayCountSpacing,
                showIcon = showIcon,
                showSince = showSince,
                sinceLabel = sinceLabel,
                contentColor = contentColor,
                innerCornerRadius = innerCornerRadius
            )

            WidgetDesign.MINIMAL -> MinimalDesign(
                title = title,
                dayCount = dayCount,
                iconResId = iconResId,
                fontSize = fontSize,
                titleFontSize = titleFontSize,
                iconSize = iconSize,
                titleToCountSpacing = titleToCountSpacing,
                countToIconSpacing = countToIconSpacing,
                dayCountSpacing = dayCountSpacing,
                underlineWidth = underlineWidth,
                showTitle = !isCompact,
                showUnderline = !isCompact,
                showIcon = showIcon,
                contentColor = contentColor
            )

            WidgetDesign.SPLIT -> SplitDesign(
                mode = mode,
                title = title,
                dayCount = dayCount,
                iconResId = iconResId,
                countFontSize = splitFontSize,
                titleFontSize = titleFontSize,
                iconSize = WidgetSizing.getIconSize(splitFontSize),
                titleToCountSpacing = titleToCountSpacing,
                countToIconSpacing = countToIconSpacing,
                dayCountSpacing = dayCountSpacing,
                showTitle = !isCompact,
                showIcon = showIcon,
                showSince = showSplitSince,
                sinceLabel = sinceLabel,
                sinceFontSize = splitSinceFontSize,
                dividerHeight = dividerHeight,
                dividerWidth = dividerWidth,
                contentColor = contentColor,
                innerCornerRadius = innerCornerRadius
            )
        }
    }
}

@Composable
private fun ClassicDesign(
    mode: WidgetLayoutMode,
    title: String,
    dayCount: Long,
    iconResId: Int,
    fontSize: androidx.compose.ui.unit.TextUnit,
    titleFontSize: androidx.compose.ui.unit.TextUnit,
    iconSize: Dp,
    titleToCountSpacing: Dp,
    countToIconSpacing: Dp,
    dayCountSpacing: Dp,
    showIcon: Boolean,
    showSince: Boolean,
    sinceLabel: String,
    contentColor: ColorProvider,
    innerCornerRadius: Dp
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(innerCornerRadius)
            .background(GlanceTheme.colors.inversePrimary),
        contentAlignment = Alignment.Center
    ) {
        when (mode) {
            WidgetLayoutMode.WIDE -> Row(
                modifier = GlanceModifier.fillMaxSize().padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center
                ) {
                    DayCountText(
                        dayCount = dayCount,
                        fontSize = fontSize,
                        color = contentColor,
                        dayCountSpacing = dayCountSpacing
                    )
                }
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TitleText(title = title, fontSize = titleFontSize, color = contentColor)
                        if (showIcon) {
                            Spacer(modifier = GlanceModifier.height(countToIconSpacing))
                            WidgetIconImage(
                                iconResId = iconResId,
                                iconSize = iconSize,
                                tint = contentColor
                            )
                        }
                    }
                }
            }

            WidgetLayoutMode.COMPACT -> DayCountText(
                dayCount = dayCount,
                fontSize = fontSize,
                color = contentColor,
                dayCountSpacing = dayCountSpacing
            )

            WidgetLayoutMode.SQUARE,
            WidgetLayoutMode.TALL -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TitleText(title = title, fontSize = titleFontSize, color = contentColor)
                Spacer(modifier = GlanceModifier.height(titleToCountSpacing))
                DayCountText(
                    dayCount = dayCount,
                    fontSize = fontSize,
                    color = contentColor,
                    dayCountSpacing = dayCountSpacing
                )
                if (showIcon) {
                    Spacer(modifier = GlanceModifier.height(countToIconSpacing))
                    WidgetIconImage(
                        iconResId = iconResId,
                        iconSize = iconSize,
                        tint = contentColor
                    )
                }
                if (showSince) {
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    SinceText(label = sinceLabel, color = contentColor)
                }
            }
        }
    }
}

@Composable
private fun MinimalDesign(
    title: String,
    dayCount: Long,
    iconResId: Int,
    fontSize: androidx.compose.ui.unit.TextUnit,
    titleFontSize: androidx.compose.ui.unit.TextUnit,
    iconSize: Dp,
    titleToCountSpacing: Dp,
    countToIconSpacing: Dp,
    dayCountSpacing: Dp,
    underlineWidth: Dp,
    showTitle: Boolean,
    showUnderline: Boolean,
    showIcon: Boolean,
    contentColor: ColorProvider
) {
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showTitle) {
            TitleText(title = title, fontSize = titleFontSize, color = contentColor)
            Spacer(modifier = GlanceModifier.height(titleToCountSpacing))
        }
        DayCountText(
            dayCount = dayCount,
            fontSize = fontSize,
            color = contentColor,
            dayCountSpacing = dayCountSpacing
        )
        if (showUnderline) {
            Spacer(modifier = GlanceModifier.height(3.dp))
            Box(
                modifier = GlanceModifier
                    .width(underlineWidth)
                    .height(3.dp)
                    .cornerRadius(1.5.dp)
                    .background(GlanceTheme.colors.primary)
            ) {}
        }
        if (showIcon) {
            Spacer(modifier = GlanceModifier.height(countToIconSpacing))
            WidgetIconImage(
                iconResId = iconResId,
                iconSize = iconSize,
                tint = GlanceTheme.colors.primary
            )
        }
    }
}

@Composable
private fun SplitDesign(
    mode: WidgetLayoutMode,
    title: String,
    dayCount: Long,
    iconResId: Int,
    countFontSize: androidx.compose.ui.unit.TextUnit,
    titleFontSize: androidx.compose.ui.unit.TextUnit,
    iconSize: Dp,
    titleToCountSpacing: Dp,
    countToIconSpacing: Dp,
    dayCountSpacing: Dp,
    showTitle: Boolean,
    showIcon: Boolean,
    showSince: Boolean,
    sinceLabel: String,
    sinceFontSize: androidx.compose.ui.unit.TextUnit,
    dividerHeight: Dp,
    dividerWidth: Dp,
    contentColor: ColorProvider,
    innerCornerRadius: Dp
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(innerCornerRadius)
            .background(GlanceTheme.colors.inversePrimary),
        contentAlignment = Alignment.Center
    ) {
        if (mode == WidgetLayoutMode.WIDE || mode == WidgetLayoutMode.SQUARE) {
            Row(
                modifier = GlanceModifier.fillMaxSize().padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center
                ) {
                    DayCountText(
                        dayCount = dayCount,
                        fontSize = countFontSize,
                        color = contentColor,
                        dayCountSpacing = dayCountSpacing
                    )
                }

                // Vertical separator makes the two halves read as a split layout.
                Box(
                    modifier = GlanceModifier
                        .width(1.5.dp)
                        .height(dividerHeight)
                        .background(GlanceTheme.colors.primary)
                ) {}

                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TitleText(
                            title = title,
                            fontSize = titleFontSize,
                            color = contentColor,
                            maxLines = 2
                        )
                        if (showIcon) {
                            Spacer(modifier = GlanceModifier.height(countToIconSpacing))
                            WidgetIconImage(
                                iconResId = iconResId,
                                iconSize = iconSize,
                                tint = contentColor
                            )
                        }
                        if (showSince) {
                            Spacer(modifier = GlanceModifier.height(4.dp))
                            SinceText(
                                label = sinceLabel,
                                color = contentColor,
                                fontSize = sinceFontSize
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DayCountText(
                    dayCount = dayCount,
                    fontSize = countFontSize,
                    color = contentColor,
                    dayCountSpacing = dayCountSpacing
                )
                if (showTitle) {
                    Spacer(modifier = GlanceModifier.height(titleToCountSpacing))
                    Box(
                        modifier = GlanceModifier
                            .width(dividerWidth)
                            .height(1.5.dp)
                            .background(GlanceTheme.colors.primary)
                    ) {}
                    Spacer(modifier = GlanceModifier.height(titleToCountSpacing))
                    TitleText(
                        title = title,
                        fontSize = titleFontSize,
                        color = contentColor,
                        maxLines = 2
                    )
                    if (showIcon) {
                        Spacer(modifier = GlanceModifier.height(countToIconSpacing))
                        WidgetIconImage(
                            iconResId = iconResId,
                            iconSize = iconSize,
                            tint = contentColor
                        )
                    }
                }
                if (showSince) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    SinceText(
                        label = sinceLabel,
                        color = contentColor,
                        fontSize = sinceFontSize
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleText(
    title: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: ColorProvider,
    maxLines: Int = 1
) {
    Text(
        text = title,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily("inter"),
            textAlign = TextAlign.Center
        ),
        maxLines = maxLines
    )
}

@Composable
private fun DayCountText(
    dayCount: Long,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: ColorProvider,
    dayCountSpacing: Dp
) {
    Text(
        text = dayCount.toString(),
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily("inter"),
            textAlign = TextAlign.Center
        ),
        maxLines = 1,
        modifier = GlanceModifier.padding(top = dayCountSpacing, bottom = dayCountSpacing)
    )
}

@Composable
private fun SinceText(
    label: String,
    color: ColorProvider,
    fontSize: androidx.compose.ui.unit.TextUnit = 10.sp
) {
    Text(
        text = label,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily("inter"),
            textAlign = TextAlign.Center
        ),
        maxLines = 1
    )
}

@Composable
private fun WidgetIconImage(
    iconResId: Int,
    iconSize: Dp,
    tint: ColorProvider
) {
    Image(
        provider = ImageProvider(iconResId),
        contentDescription = LocalContext.current.getString(R.string.content_description_icon),
        modifier = GlanceModifier.size(iconSize),
        colorFilter = ColorFilter.tint(tint),
        contentScale = ContentScale.Fit
    )
}
