package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderLine
import com.example.ui.theme.ChartGrid
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.OnSkyButton
import com.example.ui.theme.PanelSurfaceBottom
import com.example.ui.theme.PanelSurfaceTop
import com.example.ui.theme.SecondaryButtonSurface
import com.example.ui.theme.SkyButton
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSubtle

@Composable
fun MedicoreWordmark(
    modifier: Modifier = Modifier,
    showTagline: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SkyPrimary.copy(alpha = 0.14f))
                .border(1.dp, SkyLight.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MonitorHeart,
                contentDescription = "MEDICORE logo",
                tint = SkyLight,
                modifier = Modifier.size(22.dp)
            )
        }
        Column {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append("MEDI")
                    }
                    withStyle(SpanStyle(color = SkyPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append("CORE")
                    }
                },
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.6.sp)
            )
            if (showTagline) {
                Text(
                    text = "LEARN SMARTER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp),
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun PanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderLine,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PanelSurfaceTop, PanelSurfaceBottom)
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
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
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = SkyLight
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun KpiCard(
    label: String,
    value: String,
    sublabel: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = SkyLight,
    subColor: Color = EmeraldSuccess
) {
    PanelCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp, lineHeight = 30.sp),
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = sublabel,
                style = MaterialTheme.typography.bodySmall,
                color = subColor
            )
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SkyButton,
            contentColor = OnSkyButton,
            disabledContainerColor = SkyButton.copy(alpha = 0.35f),
            disabledContentColor = OnSkyButton.copy(alpha = 0.55f)
        ),
        modifier = modifier.height(48.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, FieldBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SecondaryButtonSurface,
            contentColor = TextSecondary
        ),
        modifier = modifier.height(48.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun GradientHeadline(
    prefix: String,
    highlight: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = TextPrimary)) { append(prefix) }
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(listOf(SkyLight, IndigoSecondary))
                )
            ) { append(highlight) }
        },
        style = MaterialTheme.typography.displaySmall,
        modifier = modifier
    )
}

@Composable
fun AreaLineChart(
    labels: List<String>,
    values: List<Float>,
    maxValue: Float = 100f,
    lineColor: Color = SkyPrimary,
    modifier: Modifier = Modifier
) {
    val safeMax = if (maxValue <= 0f) 100f else maxValue
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            val w = size.width
            val h = size.height
            val horizontalPadding = 12.dp.toPx()
            val chartW = (w - horizontalPadding * 2).coerceAtLeast(1f)
            val chartH = (h - 14.dp.toPx()).coerceAtLeast(1f)
            val topPad = 6.dp.toPx()

            // Horizontal dashed gridlines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            for (i in 0..3) {
                val y = topPad + chartH * (i / 3f)
                drawLine(
                    color = ChartGrid,
                    start = Offset(horizontalPadding, y),
                    end = Offset(w - horizontalPadding, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (i < 3) dashEffect else null
                )
            }

            if (values.isEmpty()) return@Canvas

            val points = values.mapIndexed { idx, v ->
                val x = if (values.size == 1) {
                    w / 2f
                } else {
                    horizontalPadding + (idx.toFloat() / (values.size - 1)) * chartW
                }
                val norm = (v / safeMax).coerceIn(0f, 1f)
                val y = topPad + chartH * (1f - norm)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, topPad + chartH)
                    lineTo(points.first().x, topPad + chartH)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.32f), Color.Transparent),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            points.forEach { p ->
                drawCircle(color = PanelSurfaceBottom, radius = 5.dp.toPx(), center = p)
                drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = p)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSubtle
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    PanelCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SkyPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SkyLight,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(6.dp))
                PrimaryActionButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun TagPill(
    text: String,
    color: Color,
    backgroundColor: Color = color.copy(alpha = 0.14f)
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
