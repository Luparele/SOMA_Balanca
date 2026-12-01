package com.example.yodabia.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yodabia.domain.model.BiologicalSex
import com.example.yodabia.domain.model.BodyCompositionResult
import com.example.yodabia.domain.model.MetricBadge
import com.example.yodabia.theme.YodaColors
import java.util.Locale

data class BodyMetricUiItem(
    val id: String,
    val title: String,
    val formattedValue: String,
    val badge: MetricBadge,
    val icon: ImageVector,
    val value: Double,
    val minRange: Double,
    val idealMin: Double,
    val idealMax: Double,
    val maxRange: Double,
    val idealDescription: String
)

fun buildFourteenMetrics(
    result: BodyCompositionResult,
    sex: BiologicalSex,
    ageYears: Int
): List<BodyMetricUiItem> {
    val isMale = sex == BiologicalSex.MALE
    val t = result.thresholds

    val fatIdealMin = if (isMale) 10.0 else 18.0
    val fatIdealMax = if (isMale) 20.0 else 28.0
    val fatBadge = when {
        result.bodyFatPercent < fatIdealMin -> MetricBadge.LOW
        result.bodyFatPercent <= fatIdealMax -> MetricBadge.HEALTHY
        result.bodyFatPercent <= fatIdealMax + 6.0 -> MetricBadge.HIGH
        else -> MetricBadge.OBESE
    }

    val waterIdealMin = if (isMale) 55.0 else 45.0
    val waterIdealMax = if (isMale) 65.0 else 60.0
    val waterBadge = when {
        result.waterPercent < waterIdealMin -> MetricBadge.LOW
        result.waterPercent <= waterIdealMax -> MetricBadge.HEALTHY
        else -> MetricBadge.EXCELLENT
    }

    val smmIdealMin = if (isMale) 38.0 else 30.0
    val smmIdealMax = if (isMale) 48.0 else 40.0
    val smmBadge = when {
        result.skeletalMusclePercent < smmIdealMin -> MetricBadge.LOW
        result.skeletalMusclePercent <= smmIdealMax -> MetricBadge.HEALTHY
        else -> MetricBadge.EXCELLENT
    }

    val bmiBadge = when {
        result.bmi < 18.5 -> MetricBadge.LOW
        result.bmi < 25.0 -> MetricBadge.HEALTHY
        result.bmi < 30.0 -> MetricBadge.HIGH
        else -> MetricBadge.OBESE
    }

    val weightBadge = when {
        result.weightKg < t.lowToHealthyKg -> MetricBadge.LOW
        result.weightKg < t.healthyToHighKg -> MetricBadge.HEALTHY
        result.weightKg < t.highToObeseKg -> MetricBadge.HIGH
        else -> MetricBadge.OBESE
    }

    val visceralBadge = when {
        result.visceralFat <= 9.0 -> MetricBadge.HEALTHY
        result.visceralFat <= 14.0 -> MetricBadge.HIGH
        else -> MetricBadge.OBESE
    }

    val proteinBadge = when {
        result.proteinPercent < 16.0 -> MetricBadge.LOW
        result.proteinPercent <= 20.0 -> MetricBadge.HEALTHY
        else -> MetricBadge.EXCELLENT
    }

    val obesityBadge = when {
        result.obesityPercent < -10.0 -> MetricBadge.LOW
        result.obesityPercent <= 10.0 -> MetricBadge.HEALTHY
        result.obesityPercent <= 25.0 -> MetricBadge.HIGH
        else -> MetricBadge.OBESE
    }

    val metaAgeBadge = when {
        result.metabolicAge <= ageYears - 2 -> MetricBadge.EXCELLENT
        result.metabolicAge <= ageYears + 2 -> MetricBadge.HEALTHY
        else -> MetricBadge.HIGH
    }

    val boneMin = if (isMale) 2.5 else 1.8
    val boneMax = if (isMale) 4.0 else 3.2
    val boneBadge = if (result.boneMassKg < boneMin) MetricBadge.LOW else MetricBadge.HEALTHY

    return listOf(
        BodyMetricUiItem(
            id = "weight",
            title = "Peso Corporal",
            formattedValue = String.format(Locale.US, "%.2f kg", result.weightKg),
            badge = weightBadge,
            icon = Icons.Outlined.MonitorWeight,
            value = result.weightKg,
            minRange = (t.lowToHealthyKg - 20.0).coerceAtLeast(30.0),
            idealMin = t.lowToHealthyKg,
            idealMax = t.healthyToHighKg,
            maxRange = t.highToObeseKg + 25.0,
            idealDescription = String.format(
                Locale.US,
                "Faixa saudável: %.1f – %.1f kg",
                t.lowToHealthyKg,
                t.healthyToHighKg
            )
        ),
        BodyMetricUiItem(
            id = "bmi",
            title = "IMC",
            formattedValue = String.format(Locale.US, "%.1f", result.bmi),
            badge = bmiBadge,
            icon = Icons.Outlined.Speed,
            value = result.bmi,
            minRange = 14.0,
            idealMin = 18.5,
            idealMax = 24.9,
            maxRange = 40.0,
            idealDescription = "Faixa saudável: 18.5 – 24.9"
        ),
        BodyMetricUiItem(
            id = "body_fat_pct",
            title = "Gordura Corporal",
            formattedValue = String.format(Locale.US, "%.1f%%", result.bodyFatPercent),
            badge = fatBadge,
            icon = Icons.Outlined.PieChart,
            value = result.bodyFatPercent,
            minRange = 5.0,
            idealMin = fatIdealMin,
            idealMax = fatIdealMax,
            maxRange = 45.0,
            idealDescription = String.format(Locale.US, "Ideal: %.0f%% – %.0f%%", fatIdealMin, fatIdealMax)
        ),
        BodyMetricUiItem(
            id = "body_fat_kg",
            title = "Massa Gorda",
            formattedValue = String.format(Locale.US, "%.2f kg", result.bodyFatKg),
            badge = fatBadge,
            icon = Icons.Outlined.Balance,
            value = result.bodyFatKg,
            minRange = 3.0,
            idealMin = result.idealWeightKg * (fatIdealMin / 100.0),
            idealMax = result.idealWeightKg * (fatIdealMax / 100.0),
            maxRange = 50.0,
            idealDescription = String.format(
                Locale.US,
                "Ideal: %.1f – %.1f kg",
                result.idealWeightKg * (fatIdealMin / 100.0),
                result.idealWeightKg * (fatIdealMax / 100.0)
            )
        ),
        BodyMetricUiItem(
            id = "smm_pct",
            title = "Músculo Esquelético",
            formattedValue = String.format(Locale.US, "%.1f%%", result.skeletalMusclePercent),
            badge = smmBadge,
            icon = Icons.Outlined.FitnessCenter,
            value = result.skeletalMusclePercent,
            minRange = 20.0,
            idealMin = smmIdealMin,
            idealMax = smmIdealMax,
            maxRange = 60.0,
            idealDescription = String.format(Locale.US, "Ideal: %.0f%% – %.0f%%", smmIdealMin, smmIdealMax)
        ),
        BodyMetricUiItem(
            id = "muscle_kg",
            title = "Massa Muscular Total",
            formattedValue = String.format(Locale.US, "%.2f kg", result.muscleMassKg),
            badge = MetricBadge.HEALTHY,
            icon = Icons.AutoMirrored.Outlined.DirectionsRun,
            value = result.muscleMassKg,
            minRange = 20.0,
            idealMin = result.idealWeightKg * 0.65,
            idealMax = result.idealWeightKg * 0.85,
            maxRange = 90.0,
            idealDescription = String.format(
                Locale.US,
                "Referência: %.1f – %.1f kg",
                result.idealWeightKg * 0.65,
                result.idealWeightKg * 0.85
            )
        ),
        BodyMetricUiItem(
            id = "water_pct",
            title = "Água Corporal",
            formattedValue = String.format(Locale.US, "%.1f%%", result.waterPercent),
            badge = waterBadge,
            icon = Icons.Outlined.WaterDrop,
            value = result.waterPercent,
            minRange = 35.0,
            idealMin = waterIdealMin,
            idealMax = waterIdealMax,
            maxRange = 75.0,
            idealDescription = String.format(Locale.US, "Ideal: %.0f%% – %.0f%%", waterIdealMin, waterIdealMax)
        ),
        BodyMetricUiItem(
            id = "visceral",
            title = "Gordura Visceral",
            formattedValue = String.format(Locale.US, "%.1f", result.visceralFat),
            badge = visceralBadge,
            icon = Icons.Outlined.Shield,
            value = result.visceralFat,
            minRange = 1.0,
            idealMin = 1.0,
            idealMax = 9.0,
            maxRange = 30.0,
            idealDescription = "Saudável: 1.0 – 9.0 (máx. 30)"
        ),
        BodyMetricUiItem(
            id = "bone_kg",
            title = "Massa Óssea",
            formattedValue = String.format(Locale.US, "%.2f kg", result.boneMassKg),
            badge = boneBadge,
            icon = Icons.Outlined.AccessibilityNew,
            value = result.boneMassKg,
            minRange = 1.0,
            idealMin = boneMin,
            idealMax = boneMax,
            maxRange = 5.5,
            idealDescription = String.format(Locale.US, "Ideal: %.1f – %.1f kg", boneMin, boneMax)
        ),
        BodyMetricUiItem(
            id = "bmr",
            title = "Taxa Metabólica Basal",
            formattedValue = String.format(Locale.US, "%.0f kcal", result.bmrKcal),
            badge = MetricBadge.HEALTHY,
            icon = Icons.Outlined.LocalFireDepartment,
            value = result.bmrKcal,
            minRange = 1000.0,
            idealMin = 1400.0,
            idealMax = 2200.0,
            maxRange = 3000.0,
            idealDescription = "Gasto calórico em repouso (1400 – 2200 kcal)"
        ),
        BodyMetricUiItem(
            id = "protein",
            title = "Proteína",
            formattedValue = String.format(Locale.US, "%.1f%%", result.proteinPercent),
            badge = proteinBadge,
            icon = Icons.Outlined.Restaurant,
            value = result.proteinPercent,
            minRange = 10.0,
            idealMin = 16.0,
            idealMax = 20.0,
            maxRange = 28.0,
            idealDescription = "Ideal: 16.0% – 20.0%"
        ),
        BodyMetricUiItem(
            id = "obesity",
            title = "Índice de Obesidade",
            formattedValue = String.format(Locale.US, "%+.1f%%", result.obesityPercent),
            badge = obesityBadge,
            icon = Icons.Outlined.Opacity,
            value = result.obesityPercent,
            minRange = -30.0,
            idealMin = -10.0,
            idealMax = 10.0,
            maxRange = 60.0,
            idealDescription = "Normal: -10.0% a +10.0% do peso ideal"
        ),
        BodyMetricUiItem(
            id = "metabolic_age",
            title = "Idade Metabólica",
            formattedValue = "${result.metabolicAge} anos",
            badge = metaAgeBadge,
            icon = Icons.Outlined.Cake,
            value = result.metabolicAge.toDouble(),
            minRange = 15.0,
            idealMin = (ageYears - 10).coerceAtLeast(15).toDouble(),
            idealMax = ageYears.toDouble(),
            maxRange = 90.0,
            idealDescription = "Ideal: igual ou menor que sua idade ($ageYears anos)"
        ),
        BodyMetricUiItem(
            id = "lbm",
            title = "Massa Livre de Gordura",
            formattedValue = String.format(Locale.US, "%.2f kg", result.lbmKg),
            badge = MetricBadge.HEALTHY,
            icon = Icons.Outlined.FitnessCenter,
            value = result.lbmKg,
            minRange = 30.0,
            idealMin = result.idealWeightKg * 0.78,
            idealMax = result.idealWeightKg * 0.90,
            maxRange = 95.0,
            idealDescription = String.format(
                Locale.US,
                "Referência: %.1f – %.1f kg",
                result.idealWeightKg * 0.78,
                result.idealWeightKg * 0.90
            )
        )
    )
}

@Composable
fun MetricItemCard(
    item: BodyMetricUiItem,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val badgeColor = YodaColors.colorFor(item.badge)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(badgeColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = badgeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            color = badgeColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = item.badge.label,
                                color = badgeColor,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.formattedValue,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = item.idealDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MiniIdealRangeBar(
                        value = item.value,
                        minRange = item.minRange,
                        idealMin = item.idealMin,
                        idealMax = item.idealMax,
                        maxRange = item.maxRange,
                        markerColor = badgeColor
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniIdealRangeBar(
    value: Double,
    minRange: Double,
    idealMin: Double,
    idealMax: Double,
    maxRange: Double,
    markerColor: Color
) {
    val span = (maxRange - minRange).coerceAtLeast(1.0)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val barTop = 6.dp.toPx()
        val barHeight = 8.dp.toPx()
        val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

        fun xFor(v: Double): Float = (((v - minRange) / span).toFloat().coerceIn(0f, 1f)) * size.width

        // Background track
        drawRoundRect(
            color = Color.Gray.copy(alpha = 0.2f),
            topLeft = Offset(0f, barTop),
            size = Size(size.width, barHeight),
            cornerRadius = corner
        )

        // Ideal zone highlight
        val idealStart = xFor(idealMin)
        val idealEnd = xFor(idealMax)
        drawRoundRect(
            color = YodaColors.HealthyGreen.copy(alpha = 0.75f),
            topLeft = Offset(idealStart, barTop),
            size = Size((idealEnd - idealStart).coerceAtLeast(4f), barHeight),
            cornerRadius = corner
        )

        // Current value marker
        val markerX = xFor(value).coerceIn(7.dp.toPx(), size.width - 7.dp.toPx())
        val center = Offset(markerX, barTop + barHeight / 2f)
        drawCircle(color = Color.White, radius = 6.5.dp.toPx(), center = center)
        drawCircle(
            color = markerColor,
            radius = 6.5.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5.dp.toPx())
        )
    }
}
