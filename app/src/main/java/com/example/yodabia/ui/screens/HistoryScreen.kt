package com.example.yodabia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yodabia.data.local.MeasurementEntity
import com.example.yodabia.domain.BioImpedanceCalculator
import com.example.yodabia.theme.YodaColors
import com.example.yodabia.ui.ChartMetric
import com.example.yodabia.ui.PeriodFilter
import com.example.yodabia.ui.YodaBiaUiState
import com.example.yodabia.ui.components.ChartDataPoint
import com.example.yodabia.ui.components.EvolutionLineChart
import com.example.yodabia.ui.components.GlassCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: YodaBiaUiState,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onSelectMetric: (ChartMetric) -> Unit,
    onDeleteMeasurement: (Long) -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val filteredAsc = remember(state.allMeasurements, state.selectedPeriod) {
        val cutoff = state.selectedPeriod.days?.let { days ->
            now - days.toLong() * 24L * 60L * 60L * 1000L
        } ?: 0L
        state.allMeasurements
            .filter { it.timestamp >= cutoff }
            .sortedBy { it.timestamp }
    }

    val chartPoints = remember(filteredAsc, state.selectedMetric) {
        filteredAsc.map { m ->
            val value = when (state.selectedMetric) {
                ChartMetric.WEIGHT -> m.weightKg
                ChartMetric.BODY_FAT -> m.bodyFatPercent
                ChartMetric.MUSCLE_MASS -> m.muscleMassKg
                ChartMetric.WATER -> m.waterPercent
                ChartMetric.VISCERAL_FAT -> m.visceralFat
                ChartMetric.BMI -> m.bmi
            }
            ChartDataPoint(timestamp = m.timestamp, value = value)
        }
    }

    val thresholds = remember(state.profile.heightCm) {
        BioImpedanceCalculator().calculateThresholds(state.profile.heightCm)
    }

    val targetLineValue = if (state.selectedMetric == ChartMetric.WEIGHT) {
        state.profile.targetWeightKg ?: thresholds.healthyToHighKg
    } else null

    val targetLineLabel = if (state.selectedMetric == ChartMetric.WEIGHT && targetLineValue != null) {
        if (state.profile.targetWeightKg != null) {
            String.format(Locale.US, "Meta: %.1f kg", targetLineValue)
        } else {
            String.format(Locale.US, "Saudável máx: %.1f kg", targetLineValue)
        }
    } else null

    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale("pt", "BR")) }
    val itemDateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val groupedDesc = remember(filteredAsc) {
        filteredAsc
            .sortedByDescending { it.timestamp }
            .groupBy { monthFormat.format(Date(it.timestamp)).replaceFirstChar { c -> c.uppercase() } }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Export actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Evolução & Histórico",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onExportCsv,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CSV")
                    }
                    OutlinedButton(
                        onClick = onExportJson,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("JSON")
                    }
                }
            }
        }

        // Period Segmented Buttons
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                PeriodFilter.entries.forEachIndexed { index, period ->
                    SegmentedButton(
                        selected = state.selectedPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = PeriodFilter.entries.size
                        )
                    ) {
                        Text(period.label, maxLines = 1)
                    }
                }
            }
        }

        // Metric FilterChips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartMetric.entries.forEach { metric ->
                    FilterChip(
                        selected = state.selectedMetric == metric,
                        onClick = { onSelectMetric(metric) },
                        label = { Text(metric.label) }
                    )
                }
            }
        }

        // Interactive Line Chart
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    EvolutionLineChart(
                        points = chartPoints,
                        unit = state.selectedMetric.unit,
                        targetLineValue = targetLineValue,
                        targetLineLabel = targetLineLabel
                    )
                }
            }
        }

        // Chronological List Grouped by Month
        if (groupedDesc.isEmpty()) {
            item {
                Text(
                    text = "Nenhuma medição registrada neste período.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            groupedDesc.forEach { (monthHeader, entries) ->
                item(key = "header_$monthHeader") {
                    Text(
                        text = monthHeader,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(entries, key = { it.id }) { measurement ->
                    SwipeableMeasurementRow(
                        measurement = measurement,
                        formattedDate = itemDateFormat.format(Date(measurement.timestamp)),
                        onDelete = { onDeleteMeasurement(measurement.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableMeasurementRow(
    measurement: MeasurementEntity,
    formattedDate: String,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(YodaColors.ObeseRed, RoundedCornerShape(14.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Excluir medição",
                    tint = Color.White
                )
            }
        }
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = String.format(Locale.US, "%.2f kg", measurement.weightKg),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = String.format(Locale.US, "Gordura: %.1f%%", measurement.bodyFatPercent),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = String.format(Locale.US, "Músculo: %.1f kg", measurement.muscleMassKg),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
