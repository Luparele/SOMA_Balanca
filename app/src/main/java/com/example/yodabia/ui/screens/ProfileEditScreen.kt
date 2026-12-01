package com.example.yodabia.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.yodabia.data.local.UserProfileDataStore
import com.example.yodabia.domain.model.BiologicalSex
import com.example.yodabia.domain.model.UserProfile
import com.example.yodabia.ui.YodaBiaUiState
import com.example.yodabia.ui.components.GlassCard
import com.example.yodabia.ui.components.GlassSurface
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    state: YodaBiaUiState,
    onSaveProfile: (UserProfile) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    var name by remember(profile) { mutableStateOf(profile.name) }
    var sex by remember(profile) { mutableStateOf(profile.sex) }
    var birthDay by remember(profile) { mutableStateOf(profile.birthDay.toString()) }
    var birthMonth by remember(profile) { mutableStateOf(profile.birthMonth.toString()) }
    var birthYear by remember(profile) { mutableStateOf(profile.birthYear.toString()) }
    var heightCm by remember(profile) { mutableStateOf(String.format(Locale.US, "%.0f", profile.heightCm)) }
    var targetWeightKg by remember(profile) {
        mutableStateOf(profile.targetWeightKg?.let { String.format(Locale.US, "%.1f", it) } ?: "")
    }
    var savedBanner by remember { mutableStateOf(false) }

    val previewProfile = UserProfile(
        name = name.ifBlank { "Usuário" },
        sex = sex,
        birthYear = birthYear.toIntOrNull() ?: profile.birthYear,
        birthMonth = birthMonth.toIntOrNull() ?: profile.birthMonth,
        birthDay = birthDay.toIntOrNull() ?: profile.birthDay,
        heightCm = heightCm.toDoubleOrNull() ?: profile.heightCm,
        targetWeightKg = targetWeightKg.toDoubleOrNull()
    )
    val calculatedAge = UserProfileDataStore.calculateAgeYears(previewProfile)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassSurface(cornerRadius = 50.dp) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Voltar ao perfil"
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Editar Perfil & Calibração",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Biometric Data Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Dados Biométricos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; savedBanner = false },
                        label = { Text("Nome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Sexo Biológico",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            BiologicalSex.entries.forEachIndexed { idx, item ->
                                SegmentedButton(
                                    selected = sex == item,
                                    onClick = { sex = item; savedBanner = false },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = BiologicalSex.entries.size
                                    )
                                ) {
                                    Text(item.label)
                                }
                            }
                        }
                    }

                    Text(
                        text = "Data de Nascimento (Idade calculada: $calculatedAge anos)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = birthDay,
                            onValueChange = { birthDay = it.filter(Char::isDigit).take(2); savedBanner = false },
                            label = { Text("Dia") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = birthMonth,
                            onValueChange = { birthMonth = it.filter(Char::isDigit).take(2); savedBanner = false },
                            label = { Text("Mês") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = birthYear,
                            onValueChange = { birthYear = it.filter(Char::isDigit).take(4); savedBanner = false },
                            label = { Text("Ano") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it; savedBanner = false },
                            label = { Text("Altura (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetWeightKg,
                            onValueChange = { targetWeightKg = it; savedBanner = false },
                            label = { Text("Meta de Peso (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    Button(
                        onClick = {
                            onSaveProfile(previewProfile)
                            savedBanner = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Salvar Perfil")
                    }

                    if (savedBanner) {
                        Text(
                            text = "Perfil salvo localmente com sucesso.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // BLE Diagnostics (Debug) Card
        item {
            val rawPacket = state.bleStatus.lastRawPacket
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Diagnóstico BLE (Debug Yoda0)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Status: ${state.bleStatus.statusText}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (rawPacket != null) {
                        Text(
                            text = "Bytes Hex (0xFF):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = rawPacket.rawHex,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format(
                                Locale.US,
                                "Peso bruto: %.2f kg | Impedância: %.1f Ω | Flag: 0x%02X | FW: %d",
                                rawPacket.weightKg,
                                rawPacket.impedanceOhm,
                                rawPacket.statusFlag,
                                rawPacket.firmwareVersion
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    } else {
                        Text(
                            text = "Nenhum pacote BLE 0xC0 recebido ainda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
