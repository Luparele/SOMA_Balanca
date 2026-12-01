package com.example.yodabia.theme

import androidx.compose.ui.graphics.Color
import com.example.yodabia.domain.model.MetricBadge
import com.example.yodabia.domain.model.WeightCategory

object YodaColors {
    val LowBlue = Color(0xFF38BDF8)
    val HealthyGreen = Color(0xFF22C55E)
    val ExcellentTeal = Color(0xFF10B981)
    val HighAmber = Color(0xFFFACC15)
    val ObeseRed = Color(0xFFEF4444)

    fun colorFor(category: WeightCategory): Color = when (category) {
        WeightCategory.LOW -> LowBlue
        WeightCategory.HEALTHY -> HealthyGreen
        WeightCategory.HIGH -> HighAmber
        WeightCategory.OBESE -> ObeseRed
    }

    fun colorFor(badge: MetricBadge): Color = when (badge) {
        MetricBadge.LOW -> LowBlue
        MetricBadge.HEALTHY -> HealthyGreen
        MetricBadge.EXCELLENT -> ExcellentTeal
        MetricBadge.HIGH -> HighAmber
        MetricBadge.OBESE -> ObeseRed
    }
}
