package com.nammayantra.share.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.nammayantra.share.domain.MachineType
import com.nammayantra.share.domain.RequestStatus
import com.nammayantra.share.domain.UserType
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val userId: Long = 0,
    val name: String,
    val phone: String,
    val userType: UserType,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "machines")
data class MachineEntity(
    @PrimaryKey(autoGenerate = true) val machineId: Long = 0,
    val ownerId: Long,
    val machineName: String,
    val machineType: MachineType,
    val brand: String,
    val model: String,
    val hourlyRate: Double,
    val dailyRate: Double,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val isAvailable: Boolean = true,
    val lastServiceDate: Long,
    val conditionRating: Float,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "rental_requests")
data class RentalRequestEntity(
    @PrimaryKey(autoGenerate = true) val requestId: Long = 0,
    val machineId: Long,
    val requesterId: Long,
    val ownerId: Long,
    val startDate: Long,
    val endDate: Long,
    val durationHours: Int,
    val totalPrice: Double,
    val status: RequestStatus,
    val requestedAt: Long = System.currentTimeMillis(),
    val respondedAt: Long? = null,
    val notes: String? = null
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val bookingId: Long = 0,
    val requestId: Long,
    val machineId: Long,
    val startTime: Long,
    val endTime: Long,
    val isActive: Boolean = true
)

@Dao
interface MachineDao {
    @Query("SELECT * FROM machines WHERE isAvailable = 1")
    fun getAllAvailableMachines(): Flow<List<MachineEntity>>

    @Query("SELECT * FROM machines WHERE ownerId = :ownerId")
    fun getMachinesByOwner(ownerId: Long): Flow<List<MachineEntity>>

    @Query("SELECT * FROM machines WHERE machineId = :id")
    suspend fun getMachineById(id: Long): MachineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMachine(machine: MachineEntity): Long

    @Update
    suspend fun updateMachine(machine: MachineEntity)

    @Delete
    suspend fun deleteMachine(machine: MachineEntity)
}

@Dao
interface RentalRequestDao {
    @Query("SELECT * FROM rental_requests WHERE requesterId = :userId ORDER BY requestedAt DESC")
    fun getRequestsByUser(userId: Long): Flow<List<RentalRequestEntity>>

    @Query("SELECT * FROM rental_requests WHERE ownerId = :ownerId ORDER BY requestedAt DESC")
    fun getRequestsByOwner(ownerId: Long): Flow<List<RentalRequestEntity>>

    @Query("SELECT * FROM rental_requests WHERE status = :status")
    fun getRequestsByStatus(status: RequestStatus): Flow<List<RentalRequestEntity>>

    @Insert
    suspend fun insertRequest(request: RentalRequestEntity): Long

    @Update
    suspend fun updateRequest(request: RentalRequestEntity)

    @Query("UPDATE rental_requests SET status = :status, respondedAt = :respondedAt WHERE requestId = :requestId")
    suspend fun updateRequestStatus(requestId: Long, status: RequestStatus, respondedAt: Long)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE machineId = :machineId AND isActive = 1 AND startTime < :endTime AND endTime > :startTime")
    suspend fun getOverlappingBookings(machineId: Long, startTime: Long, endTime: Long): List<BookingEntity>

    @Insert
    suspend fun insertBooking(booking: BookingEntity): Long
}

@Database(
    entities = [UserEntity::class, MachineEntity::class, RentalRequestEntity::class, BookingEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun machineDao(): MachineDao
    abstract fun rentalRequestDao(): RentalRequestDao
    abstract fun bookingDao(): BookingDao
}
