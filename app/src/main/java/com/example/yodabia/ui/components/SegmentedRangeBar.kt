package com.example.yodabia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yodabia.domain.model.WeightThresholds
import com.example.yodabia.theme.YodaColors
import java.util.Locale

/**
 * Custom Canvas range bar showing 4 rounded horizontal segments (Baixo, Saudável, Alto, Obeso),
 * dynamic threshold labels above the divisions, and a circular marker at the measured weight.
 */
@Composable
fun SegmentedRangeBar(
    weightKg: Double,
    thresholds: WeightThresholds,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = TextStyle(
        color = labelColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium
    )

    val t1 = thresholds.lowToHealthyKg
    val t2 = thresholds.healthyToHighKg
    val t3 = thresholds.highToObeseKg

    // Visual range spans from (t1 - 20) to (t3 + 25) so all 4 segments have balanced proportions
    val minVisual = (t1 - 22.0).coerceAtLeast(25.0)
    val maxVisual = (t3 + 25.0).coerceAtLeast(weightKg + 5.0)
    val totalSpan = (maxVisual - minVisual).coerceAtLeast(1.0)

    val category = thresholds.classify(weightKg)
    val markerBorderColor = YodaColors.colorFor(category)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp)
        ) {
            val width = size.width
            val barTop = 26.dp.toPx()
            val barHeight = 12.dp.toPx()
            val gap = 4.dp.toPx()
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            fun xFor(kg: Double): Float {
                val fraction = ((kg - minVisual) / totalSpan).toFloat().coerceIn(0f, 1f)
                return fraction * width
            }

            val x1 = xFor(t1)
            val x2 = xFor(t2)
            val x3 = xFor(t3)

            // Draw threshold labels above divisions
            listOf(t1 to x1, t2 to x2, t3 to x3).forEach { (value, xPos) ->
                val text = String.format(Locale.US, "%.2f", value)
                val measured = textMeasurer.measure(text, labelStyle)
                val textX = (xPos - measured.size.width / 2f)
                    .coerceIn(0f, (width - measured.size.width).coerceAtLeast(0f))
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(textX, 2.dp.toPx())
                )
            }

            // 4 Segments: Baixo, Saudável, Alto, Obeso
            val segments = listOf(
                Triple(0f, (x1 - gap / 2f).coerceAtLeast(0f), YodaColors.LowBlue),
                Triple(x1 + gap / 2f, (x2 - gap / 2f), YodaColors.HealthyGreen),
                Triple(x2 + gap / 2f, (x3 - gap / 2f), YodaColors.HighAmber),
                Triple(x3 + gap / 2f, width, YodaColors.ObeseRed)
            )

            segments.forEach { (start, end, color) ->
                val segWidth = (end - start).coerceAtLeast(2f)
                drawRoundRect(
                    color = color,
                    topLeft = Offset(start, barTop),
                    size = Size(segWidth, barHeight),
                    cornerRadius = corner
                )
            }

            // Circular marker positioned proportionally to weightKg
            val markerX = xFor(weightKg).coerceIn(10.dp.toPx(), width - 10.dp.toPx())
            val markerCenter = Offset(markerX, barTop + barHeight / 2f)
            val markerRadius = 9.dp.toPx()

            drawCircle(
                color = Color.White,
                radius = markerRadius,
                center = markerCenter
            )
            drawCircle(
                color = markerBorderColor,
                radius = markerRadius,
                center = markerCenter,
                style = Stroke(width = 3.5.dp.toPx())
            )
        }
    }
}
