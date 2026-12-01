package com.example.yodabia.domain

import com.example.yodabia.domain.model.BiologicalSex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BioImpedanceCalculatorTest {

    private val calculator = BioImpedanceCalculator()

    @Test
    fun `thresholds for 183cm match specification`() {
        val thresholds = calculator.calculateThresholds(183.0)
        assertEquals(61.95, thresholds.lowToHealthyKg, 0.01)
        assertEquals(83.39, thresholds.healthyToHighKg, 0.01)
        assertEquals(100.13, thresholds.highToObeseKg, 0.01)
    }

    @Test
    fun `reference profile 97_2kg 500ohm 183cm 43yo male produces expected metrics`() {
        val result = calculator.calculate(
            weightKg = 97.2,
            impedanceOhm = 500.0,
            heightCm = 183.0,
            ageYears = 43,
            sex = BiologicalSex.MALE,
            timestamp = 1_700_000_000_000L
        )

        // IMC = 97.2 / 1.83^2 = 29.02
        assertEquals(29.02, result.bmi, 0.05)
        // Ideal weight = 22.0 * 1.83^2 = 73.68
        assertEquals(73.68, result.idealWeightKg, 0.05)
        // LBM = 0.406*(183^2/500) + 0.360*97.2 + 5.58*1.83 + 0.056 - 0.07*43 + 1.8 = 71.24 kg
        assertEquals(71.24, result.lbmKg, 0.05)
        // Body fat = 97.2 - LBM
        assertEquals(97.2 - result.lbmKg, result.bodyFatKg, 0.01)
        assertEquals((result.bodyFatKg / 97.2) * 100.0, result.bodyFatPercent, 0.01)
        // Water = LBM * 0.719
        assertEquals(result.lbmKg * 0.719, result.waterKg, 0.01)
        // Bone = LBM * 0.0462
        assertEquals(result.lbmKg * 0.0462, result.boneMassKg, 0.01)
        // Muscle = LBM - Bone
        assertEquals(result.lbmKg - result.boneMassKg, result.muscleMassKg, 0.01)
        // Skeletal Muscle = LBM * 0.530
        assertEquals(result.lbmKg * 0.530, result.skeletalMuscleKg, 0.01)
        // BMR = 21.6 * LBM + 469.0
        assertEquals(21.6 * result.lbmKg + 469.0, result.bmrKcal, 0.1)
        // Visceral fat clamped 1..30: 0.42*29.02 + 0.14*43 - 0.2 = 18.01
        assertEquals(18.01, result.visceralFat, 0.1)
        assertTrue(result.metabolicAge >= 43)
    }
}
