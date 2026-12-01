package com.example.yodabia.data.repository

import com.example.yodabia.data.ble.BleScanEvent
import com.example.yodabia.data.ble.YodaBleScanner
import com.example.yodabia.data.ble.YodaRawPacket
import com.example.yodabia.data.local.MeasurementDao
import com.example.yodabia.data.local.MeasurementEntity
import com.example.yodabia.data.local.UserProfileDataStore
import com.example.yodabia.domain.BioImpedanceCalculator
import com.example.yodabia.domain.model.AppThemeMode
import com.example.yodabia.domain.model.BodyCompositionResult
import com.example.yodabia.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiaRepository @Inject constructor(
    private val measurementDao: MeasurementDao,
    private val userProfileDataStore: UserProfileDataStore,
    private val bleScanner: YodaBleScanner,
    private val calculator: BioImpedanceCalculator
) {
    val profileFlow: Flow<UserProfile> = userProfileDataStore.profileFlow
    val themeModeFlow: Flow<AppThemeMode> = userProfileDataStore.themeModeFlow
    val allMeasurementsFlow: Flow<List<MeasurementEntity>> = measurementDao.observeAll()
    val latestMeasurementFlow: Flow<MeasurementEntity?> = measurementDao.observeLatest()
    val latestTwoMeasurementsFlow: Flow<List<MeasurementEntity>> = measurementDao.observeLatestTwo()

    fun observeMeasurementsSince(sinceTimestamp: Long): Flow<List<MeasurementEntity>> =
        measurementDao.observeSince(sinceTimestamp)

    fun scanScale(): Flow<BleScanEvent> = bleScanner.scanMeasurements()

    fun hasBlePermissions(): Boolean = bleScanner.hasBlePermissions()

    suspend fun updateProfile(profile: UserProfile) {
        userProfileDataStore.updateProfile(profile)
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        userProfileDataStore.updateThemeMode(mode)
    }

    fun calculateFromPacket(packet: YodaRawPacket, profile: UserProfile): BodyCompositionResult {
        val age = UserProfileDataStore.calculateAgeYears(profile)
        return calculator.calculate(
            weightKg = packet.weightKg,
            impedanceOhm = packet.impedanceOhm,
            heightCm = profile.heightCm,
            ageYears = age,
            sex = profile.sex,
            timestamp = packet.timestampMs
        )
    }

    suspend fun saveMeasurement(result: BodyCompositionResult): Long {
        return measurementDao.insert(MeasurementEntity.fromResult(result))
    }

    suspend fun deleteMeasurement(id: Long) {
        measurementDao.deleteById(id)
    }

    suspend fun exportCsv(): String {
        val items = allMeasurementsFlow.first()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val header = "id,timestamp,date_time,weight_kg,impedance_ohm,bmi,body_fat_pct,body_fat_kg," +
            "skeletal_muscle_pct,skeletal_muscle_kg,muscle_mass_pct,muscle_mass_kg,water_pct,water_kg," +
            "visceral_fat,bone_mass_kg,bmr_kcal,protein_pct,obesity_pct,metabolic_age,lbm_kg"
        val rows = items.joinToString("\n") { m ->
            val dt = sdf.format(Date(m.timestamp))
            "${m.id},${m.timestamp},\"$dt\",${m.weightKg},${m.impedanceOhm},${m.bmi}," +
                "${m.bodyFatPercent},${m.bodyFatKg},${m.skeletalMusclePercent},${m.skeletalMuscleKg}," +
                "${m.muscleMassPercent},${m.muscleMassKg},${m.waterPercent},${m.waterKg}," +
                "${m.visceralFat},${m.boneMassKg},${m.bmrKcal},${m.proteinPercent}," +
                "${m.obesityPercent},${m.metabolicAge},${m.lbmKg}"
        }
        return "$header\n$rows"
    }

    suspend fun exportJson(): String {
        val items = allMeasurementsFlow.first()
        val jsonItems = items.joinToString(",\n  ") { m ->
            """{"id":${m.id},"timestamp":${m.timestamp},"weightKg":${m.weightKg},"impedanceOhm":${m.impedanceOhm},"bmi":${m.bmi},"bodyFatPercent":${m.bodyFatPercent},"bodyFatKg":${m.bodyFatKg},"skeletalMusclePercent":${m.skeletalMusclePercent},"skeletalMuscleKg":${m.skeletalMuscleKg},"muscleMassPercent":${m.muscleMassPercent},"muscleMassKg":${m.muscleMassKg},"waterPercent":${m.waterPercent},"waterKg":${m.waterKg},"visceralFat":${m.visceralFat},"boneMassKg":${m.boneMassKg},"bmrKcal":${m.bmrKcal},"proteinPercent":${m.proteinPercent},"obesityPercent":${m.obesityPercent},"metabolicAge":${m.metabolicAge},"lbmKg":${m.lbmKg}}"""
        }
        return "[\n  $jsonItems\n]"
    }
}
