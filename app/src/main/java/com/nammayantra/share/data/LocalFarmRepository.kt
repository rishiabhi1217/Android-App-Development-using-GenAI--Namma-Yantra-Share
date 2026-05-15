package com.nammayantra.share.data

import android.content.Context
import androidx.core.content.edit
import com.nammayantra.share.domain.Machine
import com.nammayantra.share.domain.MachineType
import com.nammayantra.share.domain.PaymentRecord
import com.nammayantra.share.domain.PaymentStatus
import com.nammayantra.share.domain.PriceCalculator
import com.nammayantra.share.domain.ProfileState
import com.nammayantra.share.domain.RentalRequest
import com.nammayantra.share.domain.RequestStatus
import com.nammayantra.share.domain.SampleProfile
import com.nammayantra.share.domain.VehicleAction
import com.nammayantra.share.domain.VehicleHistoryItem
import org.json.JSONArray
import org.json.JSONObject

class LocalFarmRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var profile: ProfileState = loadProfile() ?: SampleProfile
        private set
    var machines: List<Machine> = loadMachines() ?: defaultMachines()
        private set
    var requests: List<RentalRequest> = loadRequests() ?: defaultRequests()
        private set
    var paymentHistory: List<PaymentRecord> = loadPayments() ?: defaultPayments()
        private set
    var vehicleHistory: List<VehicleHistoryItem> = loadVehicleHistory() ?: defaultVehicleHistory()
        private set

    init {
        persistAll()
    }

    fun updateProfile(name: String, phone: String, avatarUri: String?): ProfileState {
        profile = profile.copy(name = name.trim(), phone = phone.trim(), avatarUri = avatarUri?.takeIf { it.isNotBlank() })
        persistProfile()
        return profile
    }

    fun addMachineListing(
        name: String,
        type: MachineType,
        brand: String,
        model: String,
        hourlyRate: Double,
        dailyRate: Double,
        address: String,
        description: String,
        imageUri: String?
    ): Machine {
        val machine = Machine(
            id = (machines.maxOfOrNull { it.id } ?: 0L) + 1L,
            ownerId = profile.id,
            ownerName = profile.name,
            name = name,
            type = type,
            brand = brand,
            model = model,
            hourlyRate = hourlyRate,
            dailyRate = dailyRate,
            latitude = profile.latitude,
            longitude = profile.longitude,
            address = address,
            available = true,
            conditionRating = 4.5f,
            lastServiceDaysAgo = 0,
            totalRentals = 0,
            distanceKm = 0.0,
            description = description,
            imageUri = imageUri?.takeIf { it.isNotBlank() }
        )
        machines = listOf(machine) + machines
        vehicleHistory = listOf(
            VehicleHistoryItem(
                id = (vehicleHistory.maxOfOrNull { it.id } ?: 0L) + 1L,
                machineId = machine.id,
                title = machine.name,
                details = "Added locally from your profile",
                action = VehicleAction.LISTED,
                timestamp = System.currentTimeMillis()
            )
        ) + vehicleHistory
        persistAll()
        return machine
    }

    fun addRequest(machine: Machine, durationHours: Int, note: String): List<RentalRequest> {
        val price = PriceCalculator.calculate(machine.hourlyRate, machine.dailyRate, durationHours)
        val request = RentalRequest(
            id = (requests.maxOfOrNull { it.id } ?: 1000) + 1,
            machineId = machine.id,
            machineName = machine.name,
            ownerId = machine.ownerId,
            requesterId = profile.id,
            durationHours = durationHours,
            totalPrice = price.total,
            status = RequestStatus.PENDING,
            note = note
        )
        requests = listOf(request) + requests
        paymentHistory = listOf(
            PaymentRecord(
                id = (paymentHistory.maxOfOrNull { it.id } ?: 0L) + 1L,
                requestId = request.id,
                title = "Rental request for ${machine.name}",
                amount = price.total,
                status = PaymentStatus.PENDING,
                timestamp = System.currentTimeMillis()
            )
        ) + paymentHistory
        vehicleHistory = listOf(
            VehicleHistoryItem(
                id = (vehicleHistory.maxOfOrNull { it.id } ?: 0L) + 1L,
                machineId = machine.id,
                title = machine.name,
                details = "Requested for ${durationHours}h"
                    + if (note.isBlank()) "" else " • $note",
                action = VehicleAction.RENTED,
                timestamp = System.currentTimeMillis()
            )
        ) + vehicleHistory
        persistAll()
        return requests
    }

    fun updateStatus(requestId: Long, status: RequestStatus): List<RentalRequest> {
        requests = requests.map { if (it.id == requestId) it.copy(status = status) else it }
        paymentHistory = paymentHistory.map {
            if (it.requestId == requestId) {
                it.copy(
                    status = when (status) {
                        RequestStatus.ACCEPTED, RequestStatus.COMPLETED -> PaymentStatus.COMPLETED
                        RequestStatus.DECLINED, RequestStatus.CANCELLED -> PaymentStatus.FAILED
                        RequestStatus.PENDING -> PaymentStatus.PENDING
                    }
                )
            } else {
                it
            }
        }
        if (status == RequestStatus.COMPLETED) {
            val request = requests.firstOrNull { it.id == requestId }
            if (request != null) {
                vehicleHistory = listOf(
                    VehicleHistoryItem(
                        id = (vehicleHistory.maxOfOrNull { it.id } ?: 0L) + 1L,
                        machineId = request.machineId,
                        title = request.machineName,
                        details = "Rental completed",
                        action = VehicleAction.RETURNED,
                        timestamp = System.currentTimeMillis()
                    )
                ) + vehicleHistory
            }
        }
        persistAll()
        return requests
    }

    private fun persistAll() {
        persistProfile()
        prefs.edit {
            putString(KEY_MACHINES, machinesToJson(machines).toString())
            putString(KEY_REQUESTS, requestsToJson(requests).toString())
            putString(KEY_PAYMENTS, paymentsToJson(paymentHistory).toString())
            putString(KEY_VEHICLES, vehicleHistoryToJson(vehicleHistory).toString())
        }
    }

    private fun persistProfile() {
        prefs.edit { putString(KEY_PROFILE, profileToJson(profile).toString()) }
    }

    private fun loadProfile(): ProfileState? = runCatching {
        prefs.getString(KEY_PROFILE, null)?.let { profileFromJson(JSONObject(it)) }
    }.getOrNull()

    private fun loadMachines(): List<Machine>? = runCatching {
        prefs.getString(KEY_MACHINES, null)?.let { machinesFromJson(JSONArray(it)) }
    }.getOrNull()

    private fun loadRequests(): List<RentalRequest>? = runCatching {
        prefs.getString(KEY_REQUESTS, null)?.let { requestsFromJson(JSONArray(it)) }
    }.getOrNull()

    private fun loadPayments(): List<PaymentRecord>? = runCatching {
        prefs.getString(KEY_PAYMENTS, null)?.let { paymentsFromJson(JSONArray(it)) }
    }.getOrNull()

    private fun loadVehicleHistory(): List<VehicleHistoryItem>? = runCatching {
        prefs.getString(KEY_VEHICLES, null)?.let { vehicleHistoryFromJson(JSONArray(it)) }
    }.getOrNull()

    private fun profileToJson(profile: ProfileState): JSONObject = JSONObject()
        .put("id", profile.id)
        .put("name", profile.name)
        .put("phone", profile.phone)
        .put("userType", profile.userType.name)
        .put("latitude", profile.latitude)
        .put("longitude", profile.longitude)
        .put("address", profile.address)
        .put("memberSinceLabel", profile.memberSinceLabel)
        .put("avatarUri", profile.avatarUri)

    private fun profileFromJson(json: JSONObject): ProfileState = ProfileState(
        id = json.getLong("id"),
        name = json.getString("name"),
        phone = json.getString("phone"),
        userType = com.nammayantra.share.domain.UserType.valueOf(json.getString("userType")),
        latitude = json.getDouble("latitude"),
        longitude = json.getDouble("longitude"),
        address = json.getString("address"),
        memberSinceLabel = json.getString("memberSinceLabel"),
        avatarUri = if (json.isNull("avatarUri")) null else json.getString("avatarUri")
    )

    private fun machinesToJson(items: List<Machine>): JSONArray = JSONArray().apply {
        items.forEach { put(machineToJson(it)) }
    }

    private fun machineToJson(item: Machine): JSONObject = JSONObject()
        .put("id", item.id)
        .put("ownerId", item.ownerId)
        .put("ownerName", item.ownerName)
        .put("name", item.name)
        .put("type", item.type.name)
        .put("brand", item.brand)
        .put("model", item.model)
        .put("hourlyRate", item.hourlyRate)
        .put("dailyRate", item.dailyRate)
        .put("latitude", item.latitude)
        .put("longitude", item.longitude)
        .put("address", item.address)
        .put("available", item.available)
        .put("conditionRating", item.conditionRating)
        .put("lastServiceDaysAgo", item.lastServiceDaysAgo)
        .put("totalRentals", item.totalRentals)
        .put("distanceKm", item.distanceKm)
        .put("description", item.description)
        .put("imageUri", item.imageUri)

    private fun machinesFromJson(items: JSONArray): List<Machine> = buildList {
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            add(
                Machine(
                    id = item.getLong("id"),
                    ownerId = item.getLong("ownerId"),
                    ownerName = item.getString("ownerName"),
                    name = item.getString("name"),
                    type = MachineType.valueOf(item.getString("type")),
                    brand = item.getString("brand"),
                    model = item.getString("model"),
                    hourlyRate = item.getDouble("hourlyRate"),
                    dailyRate = item.getDouble("dailyRate"),
                    latitude = item.getDouble("latitude"),
                    longitude = item.getDouble("longitude"),
                    address = item.getString("address"),
                    available = item.getBoolean("available"),
                    conditionRating = item.getDouble("conditionRating").toFloat(),
                    lastServiceDaysAgo = item.getInt("lastServiceDaysAgo"),
                    totalRentals = item.getInt("totalRentals"),
                    distanceKm = item.getDouble("distanceKm"),
                    description = item.getString("description"),
                    imageUri = if (item.isNull("imageUri")) null else item.getString("imageUri")
                )
            )
        }
    }

    private fun requestsToJson(items: List<RentalRequest>): JSONArray = JSONArray().apply {
        items.forEach { put(requestToJson(it)) }
    }

    private fun requestToJson(item: RentalRequest): JSONObject = JSONObject()
        .put("id", item.id)
        .put("machineId", item.machineId)
        .put("machineName", item.machineName)
        .put("ownerId", item.ownerId)
        .put("requesterId", item.requesterId)
        .put("durationHours", item.durationHours)
        .put("totalPrice", item.totalPrice)
        .put("status", item.status.name)
        .put("note", item.note)

    private fun requestsFromJson(items: JSONArray): List<RentalRequest> = buildList {
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            add(
                RentalRequest(
                    id = item.getLong("id"),
                    machineId = item.getLong("machineId"),
                    machineName = item.getString("machineName"),
                    ownerId = item.getLong("ownerId"),
                    requesterId = item.getLong("requesterId"),
                    durationHours = item.getInt("durationHours"),
                    totalPrice = item.getDouble("totalPrice"),
                    status = RequestStatus.valueOf(item.getString("status")),
                    note = item.getString("note")
                )
            )
        }
    }

    private fun paymentsToJson(items: List<PaymentRecord>): JSONArray = JSONArray().apply {
        items.forEach { put(paymentToJson(it)) }
    }

    private fun paymentToJson(item: PaymentRecord): JSONObject = JSONObject()
        .put("id", item.id)
        .put("requestId", item.requestId)
        .put("title", item.title)
        .put("amount", item.amount)
        .put("status", item.status.name)
        .put("timestamp", item.timestamp)

    private fun paymentsFromJson(items: JSONArray): List<PaymentRecord> = buildList {
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            add(
                PaymentRecord(
                    id = item.getLong("id"),
                    requestId = if (item.isNull("requestId")) null else item.getLong("requestId"),
                    title = item.getString("title"),
                    amount = item.getDouble("amount"),
                    status = PaymentStatus.valueOf(item.getString("status")),
                    timestamp = item.getLong("timestamp")
                )
            )
        }
    }

    private fun vehicleHistoryToJson(items: List<VehicleHistoryItem>): JSONArray = JSONArray().apply {
        items.forEach { put(vehicleHistoryToJson(it)) }
    }

    private fun vehicleHistoryToJson(item: VehicleHistoryItem): JSONObject = JSONObject()
        .put("id", item.id)
        .put("machineId", item.machineId)
        .put("title", item.title)
        .put("details", item.details)
        .put("action", item.action.name)
        .put("timestamp", item.timestamp)

    private fun vehicleHistoryFromJson(items: JSONArray): List<VehicleHistoryItem> = buildList {
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            add(
                VehicleHistoryItem(
                    id = item.getLong("id"),
                    machineId = if (item.isNull("machineId")) null else item.getLong("machineId"),
                    title = item.getString("title"),
                    details = item.getString("details"),
                    action = VehicleAction.valueOf(item.getString("action")),
                    timestamp = item.getLong("timestamp")
                )
            )
        }
    }

    private fun defaultMachines() = listOf(
        Machine(1, 10, "Ramesh Patil", "Mahindra 575 DI", MachineType.TRACTOR, "Mahindra", "575 DI", 500.0, 3000.0, 12.98, 77.58, "Keregodu", true, 4.6f, 18, 12, 2.4, "50 HP tractor suited for ploughing, rotavator work, and trailer transport."),
        Machine(2, 11, "Lakshmi Farms", "Kubota Power Tiller", MachineType.POWER_TILLER, "Kubota", "PEM140DI", 280.0, 1600.0, 12.96, 77.61, "Hulikere", true, 4.2f, 42, 21, 4.1, "Compact tiller for smaller plots, vegetable beds, and wet land preparation."),
        Machine(3, 12, "Nanjappa Gowda", "Swaraj Harvester", MachineType.HARVESTER, "Swaraj", "Pro Combine", 1200.0, 7600.0, 12.94, 77.57, "Pandavapura Road", false, 4.0f, 87, 33, 7.8, "Reliable paddy and ragi harvesting machine with operator support available."),
        Machine(4, 13, "Green Fields Co-op", "Battery Sprayer Set", MachineType.SPRAYER, "Neptune", "BS-21", 120.0, 650.0, 12.99, 77.63, "Sugar Factory Layout", true, 4.8f, 10, 6, 3.6, "Clean battery sprayers for pesticide and nutrient application across small farms."),
        Machine(5, 14, "Anil Agro Services", "Rigid Cultivator", MachineType.CULTIVATOR, "Fieldking", "FKRDC", 350.0, 1900.0, 12.95, 77.60, "Maddur Main Road", true, 4.4f, 26, 15, 5.2, "Nine-tyne cultivator available with tractor attachment and operator on request.")
    )

    private fun defaultRequests() = listOf(
        RentalRequest(1001, 3, "Swaraj Harvester", 12, SampleProfile.id, 16, 10080.0, RequestStatus.PENDING, "Harvesting two acres of paddy"),
        RentalRequest(1002, 2, "Kubota Power Tiller", 11, SampleProfile.id, 8, 1680.0, RequestStatus.ACCEPTED, "Vegetable plot preparation")
    )

    private fun defaultPayments() = listOf(
        PaymentRecord(1, 1001, "Rental request for Swaraj Harvester", 10080.0, PaymentStatus.PENDING, System.currentTimeMillis() - 86_400_000L),
        PaymentRecord(2, 1002, "Rental request for Kubota Power Tiller", 1680.0, PaymentStatus.COMPLETED, System.currentTimeMillis() - 43_200_000L)
    )

    private fun defaultVehicleHistory() = listOf(
        VehicleHistoryItem(1, 3, "Swaraj Harvester", "Requested for paddy harvest", VehicleAction.RENTED, System.currentTimeMillis() - 86_400_000L),
        VehicleHistoryItem(2, 2, "Kubota Power Tiller", "Added to recent rental history", VehicleAction.RENTED, System.currentTimeMillis() - 43_200_000L),
        VehicleHistoryItem(3, null, "Mahindra 575 DI", "Seeded local listing", VehicleAction.LISTED, System.currentTimeMillis() - 120_000_000L)
    )

    companion object {
        private const val PREFS_NAME = "local_farm_repository"
        private const val KEY_PROFILE = "profile"
        private const val KEY_MACHINES = "machines"
        private const val KEY_REQUESTS = "requests"
        private const val KEY_PAYMENTS = "payments"
        private const val KEY_VEHICLES = "vehicle_history"
    }
}
