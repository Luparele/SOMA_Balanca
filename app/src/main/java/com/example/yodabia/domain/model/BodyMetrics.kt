package com.example.yodabia.domain.model

enum class BiologicalSex(val label: String, val factor: Double) {
    MALE("Masculino", 1.0),
    FEMALE("Feminino", 0.0)
}

enum class AppThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Escuro")
}

enum class WeightCategory(val label: String) {
    LOW("Baixo"),
    HEALTHY("Saudável"),
    HIGH("Alto"),
    OBESE("Obeso")
}

enum class MetricBadge(val label: String) {
    LOW("Baixo"),
    HEALTHY("Saudável"),
    EXCELLENT("Excelente"),
    HIGH("Alto"),
    OBESE("Obeso")
}

data class WeightThresholds(
    val lowToHealthyKg: Double,
    val healthyToHighKg: Double,
    val highToObeseKg: Double
) {
    fun classify(weightKg: Double): WeightCategory = when {
        weightKg < lowToHealthyKg -> WeightCategory.LOW
        weightKg < healthyToHighKg -> WeightCategory.HEALTHY
        weightKg < highToObeseKg -> WeightCategory.HIGH
        else -> WeightCategory.OBESE
    }
}

data class UserProfile(
    val name: String = "Usuário",
    val sex: BiologicalSex = BiologicalSex.MALE,
    val birthYear: Int = 1983,
    val birthMonth: Int = 1,
    val birthDay: Int = 1,
    val heightCm: Double = 183.0,
    val targetWeightKg: Double? = null
)

data class BodyCompositionResult(
    val timestamp: Long,
    val weightKg: Double,
    val impedanceOhm: Double,
    val bmi: Double,
    val idealWeightKg: Double,
    val obesityPercent: Double,
    val lbmKg: Double,
    val bodyFatKg: Double,
    val bodyFatPercent: Double,
    val waterKg: Double,
    val waterPercent: Double,
    val boneMassKg: Double,
    val muscleMassKg: Double,
    val muscleMassPercent: Double,
    val skeletalMuscleKg: Double,
    val skeletalMusclePercent: Double,
    val proteinPercent: Double,
    val bmrKcal: Double,
    val visceralFat: Double,
    val metabolicAge: Int,
    val thresholds: WeightThresholds
)
