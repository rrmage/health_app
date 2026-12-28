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
import com.healthmonitor.data.export.HealthReportGenerator
import com.healthmonitor.data.model.BloodPressureMeasurement

@Composable
fun BloodPressureStatsCard(
    measurements: List<BloodPressureMeasurement>,
    modifier: Modifier = Modifier
) {
    val stats = HealthReportGenerator.calculateBloodPressureStats(measurements) ?: return
    val chartData = measurements.sortedBy { it.timestamp }.takeLast(14)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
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
                    text = stringResource(R.string.stats_bp_avg, stats.avgSystolic.toInt(), stats.avgDiastolic.toInt()),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.stats_normal_percent, stats.normalPercent),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (stats.normalPercent >= 70) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.stats_bp_min_max_sys, stats.minSystolic, stats.maxSystolic),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.stats_bp_pulse_am_pm, stats.avgPulse.toInt(), stats.morningCount, stats.eveningCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (chartData.size >= 2) {
                val sysColor = MaterialTheme.colorScheme.error
                val diaColor = MaterialTheme.colorScheme.primary
                val guideColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.25f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                ) {
                    val minVal = (chartData.minOf { minOf(it.systolic, it.diastolic) } - 10).coerceAtLeast(40)
                    val maxVal = (chartData.maxOf { maxOf(it.systolic, it.diastolic) } + 10).coerceAtLeast(minVal + 20)
                    val range = (maxVal - minVal).toFloat()
                    val stepX = size.width / (chartData.size - 1).coerceAtLeast(1)

                    // Normal threshold line at 120 mmHg
                    if (120 in minVal..maxVal) {
                        val y120 = size.height - ((120 - minVal) / range) * size.height
                        drawLine(
                            color = guideColor,
                            start = Offset(0f, y120),
                            end = Offset(size.width, y120),
                            strokeWidth = 2f
                        )
                    }

                    val sysPath = Path()
                    val diaPath = Path()

                    chartData.forEachIndexed { index, m ->
                        val x = index * stepX
                        val ySys = size.height - ((m.systolic - minVal) / range) * size.height
                        val yDia = size.height - ((m.diastolic - minVal) / range) * size.height

                        if (index == 0) {
                            sysPath.moveTo(x, ySys)
                            diaPath.moveTo(x, yDia)
                        } else {
                            sysPath.lineTo(x, ySys)
                            diaPath.lineTo(x, yDia)
                        }

                        drawCircle(color = sysColor, radius = 4f, center = Offset(x, ySys))
                        drawCircle(color = diaColor, radius = 4f, center = Offset(x, yDia))
                    }

                    drawPath(path = sysPath, color = sysColor, style = Stroke(width = 4f))
                    drawPath(path = diaPath, color = diaColor, style = Stroke(width = 4f))
                }
            }
        }
    }
}
