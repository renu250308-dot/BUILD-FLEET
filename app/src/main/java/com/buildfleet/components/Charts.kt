package com.buildfleet.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextSecondary

@Composable
fun BfBarChart(
    labels: List<String>,
    values: List<Float>,
    barColor: Color = ConstructionYellow,
    highlightIndex: Int = -1,
    modifier: Modifier = Modifier
) {
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = values.size.coerceAtLeast(1)
            val gap = size.width / (count * 3.2f)
            val barWidth = (size.width - gap * (count + 1)) / count
            val chartHeight = size.height - 12f

            // Subtle baseline
            drawLine(
                color = SoftBorder,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 2f
            )

            values.forEachIndexed { i, v ->
                val ratio = (v / maxVal).coerceIn(0.05f, 1f)
                val h = chartHeight * ratio
                val x = gap + i * (barWidth + gap)
                val y = chartHeight - h
                drawRoundRect(
                    color = if (i == highlightIndex) DeepCharcoal else barColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            labels.forEachIndexed { i, lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (i == highlightIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (i == highlightIndex) DeepCharcoal else TextSecondary
                )
            }
        }
    }
}

@Composable
fun BfLineTrendChart(
    labels: List<String>,
    values: List<Float>,
    lineColor: Color = DeepCharcoal,
    pointColor: Color = ConstructionYellow,
    modifier: Modifier = Modifier
) {
    val maxVal = (values.maxOrNull() ?: 100f).coerceAtLeast(1f)
    val minVal = (values.minOrNull() ?: 0f).coerceAtMost(maxVal - 1f)
    val range = (maxVal - minVal).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            if (values.size < 2) return@Canvas
            val padH = 18f
            val padV = 18f
            val usableW = size.width - padH * 2
            val usableH = size.height - padV * 2

            val points = values.mapIndexed { i, v ->
                val x = padH + (usableW * i / (values.size - 1))
                val y = padV + usableH * (1f - (v - minVal) / range)
                Offset(x, y)
            }

            // Grid lines
            for (g in 0..2) {
                val y = padV + usableH * (g / 2f)
                drawLine(SoftBorder, Offset(padH, y), Offset(size.width - padH, y), strokeWidth = 1.5f)
            }

            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            drawPath(path, color = lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))

            points.forEach { p ->
                drawCircle(color = lineColor, radius = 9f, center = p)
                drawCircle(color = pointColor, radius = 5f, center = p)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { lbl ->
                Text(lbl, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}
