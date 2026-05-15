package com.nammayantra.share.domain

import kotlin.math.ceil
import kotlin.math.roundToInt

object PriceCalculator {
    fun calculate(hourlyRate: Double, dailyRate: Double, durationHours: Int): PriceBreakdown {
        val hourlyTotal = hourlyRate * durationHours
        val dailyDays = ceil(durationHours / 24.0).coerceAtLeast(1.0)
        val dailyTotal = dailyRate * dailyDays
        val subtotal = minOf(hourlyTotal, dailyTotal)
        val serviceFee = subtotal * 0.05
        return PriceBreakdown(
            subtotal = subtotal,
            serviceFee = serviceFee,
            total = subtotal + serviceFee,
            recommendedType = if (dailyTotal < hourlyTotal) RentalType.DAILY else RentalType.HOURLY,
            savings = (hourlyTotal - dailyTotal).coerceAtLeast(0.0)
        )
    }
}

object LocationHelper {
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        return earthRadiusKm * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
    }
}

object MachineHealthCalculator {
    fun calculate(lastServiceDaysAgo: Int, conditionRating: Float, totalRentals: Int): MachineHealth {
        val serviceScore = when {
            lastServiceDaysAgo < 30 -> 1.0
            lastServiceDaysAgo < 60 -> 0.8
            lastServiceDaysAgo < 90 -> 0.6
            else -> 0.4
        }
        val usageScore = when {
            totalRentals < 10 -> 1.0
            totalRentals < 25 -> 0.85
            totalRentals < 50 -> 0.7
            else -> 0.6
        }
        val healthScore = (conditionRating / 5.0) * 0.5 + serviceScore * 0.3 + usageScore * 0.2
        val percent = (healthScore * 100).roundToInt()
        return MachineHealth(
            scorePercent = percent,
            status = when {
                healthScore >= 0.8 -> "Excellent"
                healthScore >= 0.6 -> "Good"
                healthScore >= 0.4 -> "Fair"
                else -> "Needs service"
            },
            recommendation = if (lastServiceDaysAgo > 75) "Service soon before peak season." else "Ready for rental work."
        )
    }
}
