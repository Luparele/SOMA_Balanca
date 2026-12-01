package com.example.yodabia.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.BluetoothSearching
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yodabia.theme.YodaColors
import com.example.yodabia.ui.YodaBiaUiState
import com.example.yodabia.ui.components.GlassCard
import com.example.yodabia.ui.components.GlassSurface
import com.example.yodabia.ui.components.MetricItemCard
import com.example.yodabia.ui.components.SegmentedRangeBar
import com.example.yodabia.ui.components.buildFourteenMetrics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MeasurementScreen(
    state: YodaBiaUiState,
    onRequestBlePermissions: () -> Unit,
    onStartScan: () -> Unit,
    onSaveReading: () -> Unit,
    onLoadDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val result = state.activeResult

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // BLE Status Banner
        item {
            BleStatusHeader(
                statusText = state.bleStatus.statusText,
                isConnected = state.bleStatus.isConnected,
                isScanning = state.bleStatus.isScanning,
                needsPermission = state.bleStatus.needsPermission,
                onActionClick = {
                    if (state.bleStatus.needsPermission) {
                        onRequestBlePermissions()
                    } else {
                        onStartScan()
                    }
                }
            )
        }

        if (result == null) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BluetoothSearching,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Aguardando pesagem na Yoda0",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Suba na balança com os pés descalços. O app detectará automaticamente o sinal BLE sem necessidade de pareamento.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        FilledTonalButton(onClick = onLoadDemoData) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Visualizar com Dados de Exemplo")
                        }
                    }
                }
            }
        } else {
            // Top Weight Status Card + SegmentedRangeBar
            item {
                val category = result.thresholds.classify(result.weightKg)
                val badgeColor = YodaColors.colorFor(category)

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = badgeColor.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = category.label,
                                    color = badgeColor,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = dateFormat.format(Date(result.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", result.weightKg),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "kg",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }

                            if (state.isLiveReading) {
                                FilledTonalButton(onClick = onSaveReading) {
                                    Icon(
                                        imageVector = Icons.Outlined.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Salvar Leitura")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        SegmentedRangeBar(
                            weightKg = result.weightKg,
                            thresholds = result.thresholds
                        )
                    }
                }
            }

            // Quick Comparative Summary
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val delta = state.weightDeltaFromPreviousKg
                    val deltaText = when {
                        delta == null -> "—"
                        else -> String.format(Locale.US, "%+.1f kg", delta)
                    }
                    val deltaColor = when {
                        delta == null -> MaterialTheme.colorScheme.onSurface
                        delta <= 0.0 -> YodaColors.HealthyGreen
                        else -> YodaColors.ObeseRed
                    }

                    GlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Vs. última vez",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = deltaText,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = deltaColor
                            )
                        }
                    }

                    val best30 = state.bestHealthyWeightLast30DaysKg
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Melhor (30 dias)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (best30 != null) {
                                    String.format(Locale.US, "%.1f kg", best30)
                                } else {
                                    "—"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 14 Body Metrics Section Header
            item {
                Text(
                    text = "Composição Corporal (14 indicadores)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            val metrics = buildFourteenMetrics(
                result = result,
                sex = state.profile.sex,
                ageYears = state.ageYears
            )
            items(metrics, key = { it.id }) { metric ->
                MetricItemCard(item = metric)
            }
        }
    }
}

@Composable
private fun BleStatusHeader(
    statusText: String,
    isConnected: Boolean,
    isScanning: Boolean,
    needsPermission: Boolean,
    onActionClick: () -> Unit
) {
    val dotColor = when {
        isConnected -> YodaColors.HealthyGreen
        isScanning -> YodaColors.LowBlue
        else -> YodaColors.HighAmber
    }

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(dotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Outlined.Bluetooth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            if (needsPermission || !isScanning) {
                Button(
                    onClick = onActionClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (needsPermission) "Permitir" else "Escanear",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
