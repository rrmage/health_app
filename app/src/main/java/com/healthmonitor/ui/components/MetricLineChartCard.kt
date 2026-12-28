package com.healthmonitor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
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
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.stats_normal_percent, normalPercent),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (normalPercent >= 70) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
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
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            if (chartData.size >= 2) {
                val lineColor = MaterialTheme.colorScheme.primary
                val guideColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.25f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                ) {
                    val padding = (maxValRaw - minValRaw).coerceAtLeast(1.0) * 0.15
                    val minBound = (minValRaw - padding).coerceAtLeast(0.0)
                    val maxBound = maxValRaw + padding
                    val range = (maxBound - minBound).coerceAtLeast(0.1).toFloat()
                    val stepX = size.width / (chartData.size - 1).coerceAtLeast(1)

                    if (normalMax in minBound..maxBound) {
                        val yGuide = size.height - ((normalMax - minBound) / range).toFloat() * size.height
                        drawLine(
                            color = guideColor,
                            start = Offset(0f, yGuide),
                            end = Offset(size.width, yGuide),
                            strokeWidth = 2f
                        )
                    }

                    val path = Path()
                    chartData.forEachIndexed { index, pt ->
                        val x = index * stepX
                        val y = size.height - ((pt.value - minBound) / range).toFloat() * size.height
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color = lineColor, radius = 4f, center = Offset(x, y))
                    }
                    drawPath(path = path, color = lineColor, style = Stroke(width = 4f))
                }
            }
        }
    }
}
