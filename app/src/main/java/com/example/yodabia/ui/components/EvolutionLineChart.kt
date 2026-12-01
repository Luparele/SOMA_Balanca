package com.example.yodabia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yodabia.theme.YodaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class ChartDataPoint(
    val timestamp: Long,
    val value: Double
)

/**
 * Interactive smoothed line chart with gradient fill, dashed target line, and tap-to-inspect tooltip.
 */
@Composable
fun EvolutionLineChart(
    points: List<ChartDataPoint>,
    unit: String,
    targetLineValue: Double?,
    targetLineLabel: String?,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Sem medições neste período",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }
    val textMeasurer = rememberTextMeasurer()
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
    val axisStyle = TextStyle(color = axisColor, fontSize = 10.sp)
    val dateFormat = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxWidth()) {
        selectedIndex?.let { idx ->
            val pt = points.getOrNull(idx)
            if (pt != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "${dateFormat.format(Date(pt.timestamp))} • ${
                            String.format(Locale.US, "%.2f", pt.value)
                        } $unit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        val values = points.map { it.value } + listOfNotNull(targetLineValue)
        val rawMin = values.minOrNull() ?: 0.0
        val rawMax = values.maxOrNull() ?: 100.0
        val padding = ((rawMax - rawMin) * 0.15).coerceAtLeast(1.0)
        val minY = rawMin - padding
        val maxY = rawMax + padding
        val spanY = (maxY - minY).coerceAtLeast(1.0)

        var pointOffsets by remember { mutableStateOf<List<Offset>>(emptyList()) }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .pointerInput(points) {
                    detectTapGestures { tap ->
                        if (pointOffsets.isEmpty()) return@detectTapGestures
                        val nearest = pointOffsets.indices.minByOrNull { i ->
                            abs(pointOffsets[i].x - tap.x)
                        }
                        selectedIndex = if (nearest == selectedIndex) null else nearest
                    }
                }
        ) {
            val leftPad = 42.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 12.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            fun yFor(v: Double): Float {
                val ratio = ((v - minY) / spanY).toFloat().coerceIn(0f, 1f)
                return topPad + chartH * (1f - ratio)
            }

            // Y-axis labels (min, mid, max)
            listOf(minY, (minY + maxY) / 2.0, maxY).forEach { v ->
                val y = yFor(v)
                drawLine(
                    color = axisColor.copy(alpha = 0.15f),
                    start = Offset(leftPad, y),
                    end = Offset(leftPad + chartW, y),
                    strokeWidth = 1.dp.toPx()
                )
                val label = String.format(Locale.US, "%.1f", v)
                val measured = textMeasurer.measure(label, axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(2.dp.toPx(), (y - measured.size.height / 2f).coerceAtLeast(0f))
                )
            }

            // Horizontal dashed target / healthy max line
            if (targetLineValue != null) {
                val ty = yFor(targetLineValue)
                drawLine(
                    color = YodaColors.HealthyGreen,
                    start = Offset(leftPad, ty),
                    end = Offset(leftPad + chartW, ty),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
                if (!targetLineLabel.isNullOrBlank()) {
                    val targetMeasured = textMeasurer.measure(
                        targetLineLabel,
                        TextStyle(color = YodaColors.HealthyGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    )
                    drawText(
                        textLayoutResult = targetMeasured,
                        topLeft = Offset(
                            (leftPad + chartW - targetMeasured.size.width).coerceAtLeast(leftPad),
                            (ty - targetMeasured.size.height - 2.dp.toPx()).coerceAtLeast(0f)
                        )
                    )
                }
            }

            // Compute point coordinates
            val offsets = if (points.size == 1) {
                listOf(Offset(leftPad + chartW / 2f, yFor(points[0].value)))
            } else {
                points.mapIndexed { idx, pt ->
                    val x = leftPad + (idx.toFloat() / (points.size - 1)) * chartW
                    Offset(x, yFor(pt.value))
                }
            }
            pointOffsets = offsets

            if (offsets.size > 1) {
                val linePath = Path().apply {
                    moveTo(offsets.first().x, offsets.first().y)
                    for (i in 0 until offsets.lastIndex) {
                        val p0 = offsets[i]
                        val p1 = offsets[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(offsets.last().x, topPad + chartH)
                    lineTo(offsets.first().x, topPad + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Draw data points
            offsets.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                drawCircle(
                    color = if (isSelected) lineColor else Color.White,
                    radius = if (isSelected) 6.5.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = lineColor,
                    radius = if (isSelected) 6.5.dp.toPx() else 4.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
