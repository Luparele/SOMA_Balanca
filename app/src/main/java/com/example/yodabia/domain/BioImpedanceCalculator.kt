package com.example.yodabia.domain

import com.example.yodabia.domain.model.BiologicalSex
import com.example.yodabia.domain.model.BodyCompositionResult
import com.example.yodabia.domain.model.WeightThresholds
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/**
 * Calibrated BIA (Bioelectrical Impedance Analysis) engine for the Yoda0 smart scale.
 */
@Singleton
class BioImpedanceCalculator @Inject constructor() {

    fun calculateThresholds(heightCm: Double): WeightThresholds {
        val heightM = (heightCm / 100.0).coerceAtLeast(0.5)
        val h2 = heightM * heightM
        return WeightThresholds(
            lowToHealthyKg = 18.5 * h2,
            healthyToHighKg = 24.9 * h2,
            highToObeseKg = 29.9 * h2
        )
    }

    fun calculate(
        weightKg: Double,
        impedanceOhm: Double,
        heightCm: Double,
        ageYears: Int,
        sex: BiologicalSex,
        timestamp: Long = System.currentTimeMillis()
    ): BodyCompositionResult {
        val safeWeight = weightKg.coerceAtLeast(1.0)
        val safeImpedance = impedanceOhm.coerceAtLeast(50.0)
        val safeHeightCm = heightCm.coerceAtLeast(50.0)
        val heightM = safeHeightCm / 100.0
        val h2M = heightM * heightM

        val thresholds = calculateThresholds(safeHeightCm)
        val bmi = safeWeight / h2M
        val idealWeightKg = 22.0 * h2M
        val obesityPercent = ((safeWeight - idealWeightKg) / idealWeightKg) * 100.0

        val rawLbm = 0.406 * ((safeHeightCm * safeHeightCm) / safeImpedance) +
            0.360 * safeWeight +
            5.58 * heightM +
            0.056 * sex.factor -
            0.07 * ageYears +
            1.8
        val lbmKg = rawLbm.coerceIn(1.0, (safeWeight - 0.5).coerceAtLeast(1.0))

        val bodyFatKg = (safeWeight - lbmKg).coerceAtLeast(0.0)
        val bodyFatPercent = ((bodyFatKg / safeWeight) * 100.0).coerceIn(0.0, 90.0)

        val waterKg = lbmKg * 0.719
        val waterPercent = (waterKg / safeWeight) * 100.0

        val boneMassKg = lbmKg * 0.0462
        val muscleMassKg = (lbmKg - boneMassKg).coerceAtLeast(0.0)
        val muscleMassPercent = (muscleMassKg / safeWeight) * 100.0

        val skeletalMuscleKg = lbmKg * 0.530
        val skeletalMusclePercent = (skeletalMuscleKg / safeWeight) * 100.0

        val proteinPercent = (((lbmKg - waterKg - boneMassKg) / safeWeight) * 100.0).coerceAtLeast(0.0)
        val bmrKcal = 21.6 * lbmKg + 469.0
        val visceralFat = (0.42 * bmi + 0.14 * ageYears - 0.2).coerceIn(1.0, 30.0)
        val metabolicAge = (ageYears + ((bodyFatPercent - 21.0) * 1.0).roundToInt()).coerceAtLeast(12)

        return BodyCompositionResult(
            timestamp = timestamp,
            weightKg = safeWeight,
            impedanceOhm = safeImpedance,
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
}
