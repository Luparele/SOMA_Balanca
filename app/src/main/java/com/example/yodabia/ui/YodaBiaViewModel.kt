package com.example.yodabia.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yodabia.data.ble.BleScanEvent
import com.example.yodabia.data.ble.YodaRawPacket
import com.example.yodabia.data.ble.YodaReadingStabilizer
import com.example.yodabia.data.local.MeasurementEntity
import com.example.yodabia.data.local.UserProfileDataStore
import com.example.yodabia.data.repository.BiaRepository
import com.example.yodabia.domain.BioImpedanceCalculator
import com.example.yodabia.domain.model.AppThemeMode
import com.example.yodabia.domain.model.BodyCompositionResult
import com.example.yodabia.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PeriodFilter(val label: String, val days: Int?) {
    DAYS_7("7 dias", 7),
    DAYS_30("30 dias", 30),
    DAYS_90("90 dias", 90),
    ALL("Tudo", null)
}

enum class ChartMetric(val label: String, val unit: String) {
    WEIGHT("Peso (kg)", "kg"),
    BODY_FAT("Gordura (%)", "%"),
    MUSCLE_MASS("Massa Muscular (kg)", "kg"),
    WATER("Água (%)", "%"),
    VISCERAL_FAT("Gordura Visceral", "índice"),
    BMI("IMC", "kg/m²")
}

data class BleStatusUi(
    val statusText: String = "Aguardando permissão BLE",
    val isScanning: Boolean = false,
    val isConnected: Boolean = false,
    val needsPermission: Boolean = true,
    val bluetoothDisabled: Boolean = false,
    val lastRawPacket: YodaRawPacket? = null
)

data class YodaBiaUiState(
    val profile: UserProfile = UserProfile(),
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val ageYears: Int = 43,
    val bleStatus: BleStatusUi = BleStatusUi(),
    val activeResult: BodyCompositionResult? = null,
    val isLiveReading: Boolean = false,
    val weightDeltaFromPreviousKg: Double? = null,
    val bestHealthyWeightLast30DaysKg: Double? = null,
    val allMeasurements: List<MeasurementEntity> = emptyList(),
    val selectedPeriod: PeriodFilter = PeriodFilter.DAYS_30,
    val selectedMetric: ChartMetric = ChartMetric.WEIGHT
)

@HiltViewModel
class YodaBiaViewModel @Inject constructor(
    private val repository: BiaRepository,
    private val calculator: BioImpedanceCalculator
) : ViewModel() {

    private val bleStatusFlow = MutableStateFlow(
        BleStatusUi(
            needsPermission = !repository.hasBlePermissions(),
            statusText = if (repository.hasBlePermissions()) "Pronto para escanear" else "Permissão BLE necessária"
        )
    )
    private val livePacketFlow = MutableStateFlow<YodaRawPacket?>(null)
    private val selectedPeriodFlow = MutableStateFlow(PeriodFilter.DAYS_30)
    private val selectedMetricFlow = MutableStateFlow(ChartMetric.WEIGHT)

    private val autoSaveStabilizer = YodaReadingStabilizer()
    private var scanJob: Job? = null

    val uiState: StateFlow<YodaBiaUiState> = combine(
        repository.profileFlow,
        repository.themeModeFlow,
        repository.allMeasurementsFlow,
        bleStatusFlow,
        livePacketFlow,
        selectedPeriodFlow,
        selectedMetricFlow
    ) { values ->
        val profile = values[0] as UserProfile
        val themeMode = values[1] as AppThemeMode
        @Suppress("UNCHECKED_CAST")
        val measurements = values[2] as List<MeasurementEntity>
        val bleStatus = values[3] as BleStatusUi
        val livePacket = values[4] as YodaRawPacket?
        val period = values[5] as PeriodFilter
        val metric = values[6] as ChartMetric

        val age = UserProfileDataStore.calculateAgeYears(profile)
        val thresholds = calculator.calculateThresholds(profile.heightCm)

        val activeResult = when {
            livePacket != null -> repository.calculateFromPacket(livePacket, profile)
            measurements.isNotEmpty() -> measurements.first().toBodyCompositionResult(thresholds)
            else -> null
        }

        val deltaKg = if (measurements.size >= 2) {
            measurements[0].weightKg - measurements[1].weightKg
        } else if (livePacket != null && measurements.isNotEmpty()) {
            livePacket.weightKg - measurements[0].weightKg
        } else {
            null
        }

        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        val last30 = measurements.filter { it.timestamp >= thirtyDaysAgo }
        val bestHealthy30 = last30
            .filter {
                it.weightKg >= thresholds.lowToHealthyKg &&
                    it.weightKg <= thresholds.healthyToHighKg
            }
            .minOfOrNull { it.weightKg }

        YodaBiaUiState(
            profile = profile,
            themeMode = themeMode,
            ageYears = age,
            bleStatus = bleStatus,
            activeResult = activeResult,
            isLiveReading = livePacket != null,
            weightDeltaFromPreviousKg = deltaKg,
            bestHealthyWeightLast30DaysKg = bestHealthy30,
            allMeasurements = measurements,
            selectedPeriod = period,
            selectedMetric = metric
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = YodaBiaUiState()
    )

    init {
        if (repository.hasBlePermissions()) {
            startBleScan()
        }
    }

    fun onPermissionsResult(granted: Boolean) {
        if (granted) {
            startBleScan()
        } else {
            bleStatusFlow.value = bleStatusFlow.value.copy(
                needsPermission = true,
                isScanning = false,
                statusText = "Permissão BLE necessária"
            )
        }
    }

    fun startBleScan() {
        if (!repository.hasBlePermissions()) {
            bleStatusFlow.value = bleStatusFlow.value.copy(
                needsPermission = true,
                isScanning = false,
                statusText = "Permissão BLE necessária"
            )
            return
        }
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            repository.scanScale().collect { event ->
                when (event) {
                    BleScanEvent.Scanning -> {
                        bleStatusFlow.value = bleStatusFlow.value.copy(
                            needsPermission = false,
                            bluetoothDisabled = false,
                            isScanning = true,
                            statusText = "Escaneando Yoda0..."
                        )
                    }
                    BleScanEvent.BluetoothDisabled -> {
                        bleStatusFlow.value = bleStatusFlow.value.copy(
                            needsPermission = false,
                            bluetoothDisabled = true,
                            isScanning = false,
                            isConnected = false,
                            statusText = "Bluetooth desligado"
                        )
                    }
                    BleScanEvent.MissingPermission -> {
                        bleStatusFlow.value = bleStatusFlow.value.copy(
                            needsPermission = true,
                            isScanning = false,
                            isConnected = false,
                            statusText = "Permissão BLE necessária"
                        )
                    }
                    is BleScanEvent.Error -> {
                        bleStatusFlow.value = bleStatusFlow.value.copy(
                            isScanning = false,
                            statusText = event.message
                        )
                    }
                    is BleScanEvent.RawPacket -> {
                        bleStatusFlow.value = bleStatusFlow.value.copy(
                            isConnected = true,
                            isScanning = true,
                            statusText = "Conectado (Yoda0)",
                            lastRawPacket = event.packet
                        )
                    }
                    is BleScanEvent.StabilizedReading -> {
                        livePacketFlow.value = event.packet
                        if (autoSaveStabilizer.shouldAutoSave(event.packet)) {
                            val currentProfile = uiState.value.profile
                            val result = repository.calculateFromPacket(event.packet, currentProfile)
                            repository.saveMeasurement(result)
                        }
                    }
                }
            }
        }
    }

    fun saveCurrentReading() {
        val result = uiState.value.activeResult ?: return
        viewModelScope.launch {
            repository.saveMeasurement(result.copy(timestamp = System.currentTimeMillis()))
        }
    }

    fun deleteMeasurement(id: Long) {
        viewModelScope.launch {
            repository.deleteMeasurement(id)
        }
    }

    fun setPeriodFilter(period: PeriodFilter) {
        selectedPeriodFlow.value = period
    }

    fun setChartMetric(metric: ChartMetric) {
        selectedMetricFlow.value = metric
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun loadDemoMeasurements() {
        viewModelScope.launch {
            val profile = uiState.value.profile
            val age = UserProfileDataStore.calculateAgeYears(profile)
            val now = System.currentTimeMillis()
            val dayMs = 24L * 60 * 60 * 1000
            val samples = listOf(
                Triple(now - 21 * dayMs, 98.4, 504.0),
                Triple(now - 14 * dayMs, 97.9, 502.0),
                Triple(now - 7 * dayMs, 97.5, 501.0),
                Triple(now - 2 * dayMs, 97.6, 500.5),
                Triple(now, 97.2, 500.0)
            )
            samples.forEach { (ts, w, z) ->
                val result = calculator.calculate(
                    weightKg = w,
                    impedanceOhm = z,
                    heightCm = profile.heightCm,
                    ageYears = age,
                    sex = profile.sex,
                    timestamp = ts
                )
                repository.saveMeasurement(result)
            }
        }
    }

    suspend fun exportCsv(): String = repository.exportCsv()

    suspend fun exportJson(): String = repository.exportJson()

    override fun onCleared() {
        super.onCleared()
        scanJob?.cancel()
    }
}
