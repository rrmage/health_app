package com.healthmonitor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.ui.theme.SuccessColor
import com.healthmonitor.ui.utils.DateUtils
import java.util.Locale

data class MetricPoint(
    val timestamp: Long,
    val value: Double
)

@Composable
fun MetricLineChartCard(
    points: List<MetricPoint>,
    unit: String,
    normalMin: Double,
    normalMax: Double,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val avg = points.map { it.value }.average()
    val minValRaw = points.minOf { it.value }
    val maxValRaw = points.maxOf { it.value }
    val normalCount = points.count { it.value in normalMin..normalMax }
    val normalPercent = (normalCount * 100) / points.size
    val chartData = points.sortedBy { it.timestamp }.takeLast(14)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        R.string.stats_avg_value,
                        String.format(Locale.US, "%.1f", avg),
                        unit
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.stats_normal_percent, normalPercent),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (normalPercent >= 70) SuccessColor else MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = stringResource(
                    R.string.stats_min_max_value,
                    String.format(Locale.US, "%.1f", minValRaw),
                    String.format(Locale.US, "%.1f", maxValRaw),
                    unit
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
            )

            if (chartData.size >= 2) {
                val lineColor = MaterialTheme.colorScheme.primary
                val normalBandColor = SuccessColor.copy(alpha = 0.14f)
                val guideColor = SuccessColor.copy(alpha = 0.45f)
                val gridColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f)

                val padding = (maxValRaw - minValRaw).coerceAtLeast(1.0) * 0.2
                val minBound = (minValRaw - padding).coerceAtLeast(0.0)
                val maxBound = maxValRaw + padding
                val range = (maxBound - minBound).coerceAtLeast(0.1)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.height(88.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f", maxValRaw),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", minValRaw),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(88.dp)
                    ) {
                        val stepX = size.width / (chartData.size - 1).coerceAtLeast(1)

                        // Top and bottom subtle baseline guides
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1f
                        )

                        // Shaded normal-range band
                        val clampedBandMax = normalMax.coerceIn(minBound, maxBound)
                        val clampedBandMin = normalMin.coerceIn(minBound, maxBound)
                        if (clampedBandMax > clampedBandMin) {
                            val yTop = size.height - ((clampedBandMax - minBound) / range).toFloat() * size.height
                            val yBottom = size.height - ((clampedBandMin - minBound) / range).toFloat() * size.height
                            drawRect(
                                color = normalBandColor,
                                topLeft = Offset(0f, yTop),
                                size = Size(size.width, (yBottom - yTop).coerceAtLeast(1f))
                            )
                            drawLine(
                                color = guideColor,
                                start = Offset(0f, yTop),
                                end = Offset(size.width, yTop),
                                strokeWidth = 1.5f
                            )
                        }

                        val path = Path()
                        chartData.forEachIndexed { index, pt ->
                            val x = index * stepX
                            val y = size.height - ((pt.value - minBound) / range).toFloat() * size.height
                            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path = path, color = lineColor, style = Stroke(width = 4f))

                        chartData.forEachIndexed { index, pt ->
                            val x = index * stepX
                            val y = size.height - ((pt.value - minBound) / range).toFloat() * size.height
                            val dotColor = if (pt.value in normalMin..normalMax) lineColor else Color(0xFFD9383A)
                            drawCircle(color = dotColor, radius = 5f, center = Offset(x, y))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 36.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = DateUtils.formatShortDate(chartData.first().timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = DateUtils.formatShortDate(chartData.last().timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
