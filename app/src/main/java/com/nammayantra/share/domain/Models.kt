package com.nammayantra.share.domain

import androidx.compose.ui.graphics.Color

data class User(
    val id: Long,
    val name: String,
    val phone: String,
    val userType: UserType,
    val latitude: Double,
    val longitude: Double,
    val address: String
)

data class ProfileState(
    val id: Long,
    val name: String,
    val phone: String,
    val userType: UserType,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val memberSinceLabel: String,
    val avatarUri: String? = null
)

enum class UserType { FARMER, OWNER, BOTH }

enum class PaymentStatus { PENDING, COMPLETED, FAILED, REFUNDED }

data class PaymentRecord(
    val id: Long,
    val requestId: Long?,
    val title: String,
    val amount: Double,
    val status: PaymentStatus,
    val timestamp: Long
)

enum class VehicleAction { LISTED, RENTED, RETURNED }

data class VehicleHistoryItem(
    val id: Long,
    val machineId: Long?,
    val title: String,
    val details: String,
    val action: VehicleAction,
    val timestamp: Long
)

enum class MachineType(val label: String, val shortName: String, val icon: String, val tint: Color) {
    TRACTOR("Tractor", "Tractors", "🚜", Color(0xFFEAF4EA)),
    HARVESTER("Harvester", "Harvesters", "🌾", Color(0xFFFFF3D0)),
    SPRAYER("Sprayer", "Sprayers", "💧", Color(0xFFE4F1FB)),
    POWER_TILLER("Power Tiller", "Tillers", "⚙", Color(0xFFF0EAF7)),
    CULTIVATOR("Cultivator", "Cultivators", "▦", Color(0xFFF5ECE5))
}

data class Machine(
    val id: Long,
    val ownerId: Long,
    val ownerName: String,
    val name: String,
    val type: MachineType,
    val brand: String,
    val model: String,
    val hourlyRate: Double,
    val dailyRate: Double,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val available: Boolean,
    val conditionRating: Float,
    val lastServiceDaysAgo: Int,
    val totalRentals: Int,
    val distanceKm: Double,
    val description: String,
    val imageUri: String? = null
)

data class RentalRequest(
    val id: Long,
    val machineId: Long,
    val machineName: String,
    val ownerId: Long,
    val requesterId: Long,
    val durationHours: Int,
    val totalPrice: Double,
    val status: RequestStatus,
    val note: String
)

enum class RequestStatus { PENDING, ACCEPTED, DECLINED, COMPLETED, CANCELLED }

enum class RentalType { HOURLY, DAILY }

data class PriceBreakdown(
    val subtotal: Double,
    val serviceFee: Double,
    val total: Double,
    val recommendedType: RentalType,
    val savings: Double
)

data class MachineHealth(
    val scorePercent: Int,
    val status: String,
    val recommendation: String
)

val SampleUser = User(
    id = 1,
    name = "Srajan Gowda",
    phone = "9876543210",
    userType = UserType.BOTH,
    latitude = 12.9716,
    longitude = 77.5946,
    address = "Mandya Rural"
)

val SampleProfile = ProfileState(
    id = SampleUser.id,
    name = SampleUser.name,
    phone = SampleUser.phone,
    userType = SampleUser.userType,
    latitude = SampleUser.latitude,
    longitude = SampleUser.longitude,
    address = SampleUser.address,
    memberSinceLabel = "Member since 2026"
)

