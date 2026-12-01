package com.example.yodabia.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.yodabia.domain.model.BodyCompositionResult
import com.example.yodabia.domain.model.WeightThresholds

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val weightKg: Double,
    val impedanceOhm: Double,
    val bmi: Double,
    val bodyFatPercent: Double,
    val bodyFatKg: Double,
    val skeletalMusclePercent: Double,
    val skeletalMuscleKg: Double,
    val muscleMassPercent: Double,
    val muscleMassKg: Double,
    val waterPercent: Double,
    val waterKg: Double,
    val visceralFat: Double,
    val boneMassKg: Double,
    val bmrKcal: Double,
    val proteinPercent: Double,
    val obesityPercent: Double,
    val metabolicAge: Int,
    val lbmKg: Double
) {
    fun toBodyCompositionResult(thresholds: WeightThresholds): BodyCompositionResult {
        val h2M = if (bmi > 0.0) weightKg / bmi else 1.0
        val idealWeightKg = 22.0 * h2M
        return BodyCompositionResult(
            timestamp = timestamp,
            weightKg = weightKg,
            impedanceOhm = impedanceOhm,
            bmi = bmi,
            idealWeightKg = idealWeightKg,
            obesityPercent = obesityPercent,
            lbmKg = lbmKg,
            bodyFatKg = bodyFatKg,
            bodyFatPercent = bodyFatPercent,
            waterKg = waterKg,
            waterPercent = waterPercent,
            boneMassKg = boneMassKg,
            muscleMassKg = muscleMassKg,
            muscleMassPercent = muscleMassPercent,
            skeletalMuscleKg = skeletalMuscleKg,
            skeletalMusclePercent = skeletalMusclePercent,
            proteinPercent = proteinPercent,
            bmrKcal = bmrKcal,
            visceralFat = visceralFat,
            metabolicAge = metabolicAge,
            thresholds = thresholds
        )
    }

    companion object {
        fun fromResult(result: BodyCompositionResult): MeasurementEntity = MeasurementEntity(
            timestamp = result.timestamp,
            weightKg = result.weightKg,
            impedanceOhm = result.impedanceOhm,
            bmi = result.bmi,
            bodyFatPercent = result.bodyFatPercent,
            bodyFatKg = result.bodyFatKg,
            skeletalMusclePercent = result.skeletalMusclePercent,
            skeletalMuscleKg = result.skeletalMuscleKg,
            muscleMassPercent = result.muscleMassPercent,
            muscleMassKg = result.muscleMassKg,
            waterPercent = result.waterPercent,
            waterKg = result.waterKg,
            visceralFat = result.visceralFat,
            boneMassKg = result.boneMassKg,
            bmrKcal = result.bmrKcal,
            proteinPercent = result.proteinPercent,
            obesityPercent = result.obesityPercent,
            metabolicAge = result.metabolicAge,
            lbmKg = result.lbmKg
        )
    }
}
