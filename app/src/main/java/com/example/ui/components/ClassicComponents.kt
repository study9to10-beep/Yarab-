package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DailyBarPoint
import com.example.data.RoastIntensity
import com.example.data.RoastMessage
import com.example.data.ScriptMode
import com.example.data.TopicAccent
import com.example.ui.theme.AccentPlum
import com.example.ui.theme.AccentSlate
import com.example.ui.theme.AssamTeaGreen
import com.example.ui.theme.AssameseFontFamily
import com.example.ui.theme.GamosaCrimson
import com.example.ui.theme.MugaBrass
import kotlin.math.max

/**
 * Silky iOS-inspired spring press scale modifier for tactile feedback.
 */
fun Modifier.iosPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ios_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * iOS-style smooth clickable surface modifier with soft spring scale and subtle haptic click.
 */
fun Modifier.iosSmoothClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    this
        .iosPressScale(interactionSource)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
}

@Composable
fun topicAccentColor(accent: TopicAccent): Color {
    return when (accent) {
        TopicAccent.CRIMSON -> MaterialTheme.colorScheme.primary
        TopicAccent.BRASS -> MaterialTheme.colorScheme.secondary
        TopicAccent.FOREST -> MaterialTheme.colorScheme.tertiary
        TopicAccent.SLATE -> AccentSlate
        TopicAccent.PLUM -> AccentPlum
    }
}

fun rawAccentColor(accent: TopicAccent): Color = when (accent) {
    TopicAccent.CRIMSON -> GamosaCrimson
    TopicAccent.BRASS -> MugaBrass
    TopicAccent.FOREST -> AssamTeaGreen
    TopicAccent.SLATE -> AccentSlate
    TopicAccent.PLUM -> AccentPlum
}

/**
 * Subtle classic woven Assamese Gamosa diamond-motif horizontal divider.
 */
@Composable
fun GamosaRule(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    lineColor: Color = MaterialTheme.colorScheme.outline
) {
    Canvas(
        modifier = modifier
            .height(10.dp)
            .fillMaxWidth()
    ) {
        val midY = size.height / 2f
        val centerX = size.width / 2f
        val diamondHalf = 4.dp.toPx()
        val gap = 16.dp.toPx()

        drawLine(
            color = lineColor,
            start = Offset(0f, midY),
            end = Offset((centerX - gap).coerceAtLeast(0f), midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = lineColor,
            start = Offset((centerX + gap).coerceAtMost(size.width), midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )
        val path = Path().apply {
            moveTo(centerX, midY - diamondHalf)
            lineTo(centerX + diamondHalf * 1.4f, midY)
            lineTo(centerX, midY + diamondHalf)
            lineTo(centerX - diamondHalf * 1.4f, midY)
            close()
        }
        drawPath(path = path, color = color)
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(centerX - 10.dp.toPx(), midY))
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(centerX + 10.dp.toPx(), midY))
    }
}

@Composable
fun LedgerCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = BorderStroke(0.75.dp, borderColor),
        tonalElevation = 1.dp,
        shadowElevation = 0.5.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun RoastQuoteCard(
    roast: RoastMessage,
    scriptMode: ScriptMode,
    onNextRoast: () -> Unit,
    onNotifyNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val nextInteraction = remember { MutableInteractionSource() }
    val notifyInteraction = remember { MutableInteractionSource() }

    val badgeBg = when (roast.intensity) {
        RoastIntensity.MILD -> MaterialTheme.colorScheme.tertiaryContainer
        RoastIntensity.SPICY -> MaterialTheme.colorScheme.secondaryContainer
        RoastIntensity.SAVAGE -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeFg = when (roast.intensity) {
        RoastIntensity.MILD -> MaterialTheme.colorScheme.onTertiaryContainer
        RoastIntensity.SPICY -> MaterialTheme.colorScheme.onSecondaryContainer
        RoastIntensity.SAVAGE -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    LedgerCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = roast.intensity.labelAs,
                        fontFamily = AssameseFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = badgeFg
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = roast.comparisonBadge,
                    fontFamily = AssameseFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNextRoast()
                },
                modifier = Modifier.testTag("next_roast_icon_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh_roast),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedContent(
            targetState = roast,
            transitionSpec = {
                (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it / 6 } +
                    fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(150)) { -it / 8 } + fadeOut(tween(150)))
            },
            label = "roast_transition"
        ) { current ->
            Column {
                if (scriptMode == ScriptMode.ASSAMESE || scriptMode == ScriptMode.BOTH) {
                    Text(
                        text = "“${current.assameseText}”",
                        fontFamily = AssameseFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (scriptMode == ScriptMode.BOTH && current.romanText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = current.romanText,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (scriptMode == ScriptMode.ROMAN) {
                    Text(
                        text = "“${current.romanText.ifBlank { current.assameseText }}”",
                        style = MaterialTheme.typography.titleMedium,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onNotifyNow()
                },
                interactionSource = notifyInteraction,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .iosPressScale(notifyInteraction)
                    .testTag("send_roast_notification_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Alert Me",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNextRoast()
                },
                interactionSource = nextInteraction,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .iosPressScale(nextInteraction)
                    .testTag("next_roast_button")
            ) {
                Text(
                    text = stringResource(R.string.new_roast),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun ClassicProgressRing(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessLow
        ),
        label = "ring_progress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyStudyBarChart(
    days: List<DailyBarPoint>,
    goalMinutes: Int,
    modifier: Modifier = Modifier
) {
    if (days.isEmpty()) return
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val revealFactor by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessLow
        ),
        label = "bar_reveal"
    )

    val maxVal = max(goalMinutes, days.maxOfOrNull { it.minutes } ?: 60).coerceAtLeast(30)
    val goalColor = MaterialTheme.colorScheme.secondary
    val barMetColor = MaterialTheme.colorScheme.tertiary
    val barActiveColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val ruleColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val count = days.size
            val barSpacing = size.width / count
            val barWidth = (barSpacing * 0.48f).coerceAtMost(28.dp.toPx())
            val chartBottom = size.height - 6.dp.toPx()
            val chartTop = 10.dp.toPx()
            val chartHeight = chartBottom - chartTop

            drawLine(
                color = ruleColor,
                start = Offset(0f, chartBottom),
                end = Offset(size.width, chartBottom),
                strokeWidth = 1.dp.toPx()
            )

            val goalY = chartBottom - (goalMinutes.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * chartHeight
            drawLine(
                color = goalColor.copy(alpha = 0.7f),
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            days.forEachIndexed { index, point ->
                val centerX = barSpacing * index + barSpacing / 2f
                val left = centerX - barWidth / 2f

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, chartTop),
                    size = Size(barWidth, chartHeight),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )

                if (point.minutes > 0) {
                    val ratio = (point.minutes.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f) * revealFactor
                    val h = ratio * chartHeight
                    val color = if (point.minutes >= goalMinutes) barMetColor else barActiveColor
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, chartBottom - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { point ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = point.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (point.minutes > 0) "${point.minutes}m" else "—",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (point.minutes > 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (point.minutes >= goalMinutes) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun ColorDot(color: Color, size: Dp = 10.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
    )
}
