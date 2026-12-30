package com.buildfleet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY recommendedScore DESC")
    fun observeAll(): Flow<List<EquipmentEntity>>

    @Query("SELECT * FROM equipment WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<EquipmentEntity?>

    @Query("SELECT * FROM equipment WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): EquipmentEntity?

    @Query("SELECT COUNT(*) FROM equipment")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EquipmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: EquipmentEntity)

    @Query("UPDATE equipment SET availability = :availability WHERE id = :id")
    suspend fun updateAvailability(id: String, availability: String)

    @Query("UPDATE equipment SET dailyRateInr = :newRate WHERE id = :id")
    suspend fun updateDailyRate(id: String, newRate: Int)

    @Query("DELETE FROM equipment WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<BookingEntity?>

    @Query("SELECT COUNT(*) FROM bookings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BookingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BookingEntity)

    @Query("UPDATE bookings SET status = :status, trackingStep = :trackingStep WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, trackingStep: Int)
}

@Dao
interface RentalRequestDao {
    @Query("SELECT * FROM rental_requests")
    fun observeAll(): Flow<List<RentalRequestEntity>>

    @Query("SELECT * FROM rental_requests WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RentalRequestEntity?

    @Query("SELECT COUNT(*) FROM rental_requests")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RentalRequestEntity>)

    @Query("UPDATE rental_requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}

@Dao
interface RentalProgressDao {
    @Query("SELECT * FROM rental_progress")
    fun observeAll(): Flow<List<RentalProgressEntity>>

    @Query("SELECT * FROM rental_progress WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RentalProgressEntity?

    @Query("SELECT COUNT(*) FROM rental_progress")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RentalProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RentalProgressEntity)
}

@Dao
interface EarningsDao {
    @Query("SELECT * FROM earnings")
    fun observeAll(): Flow<List<EarningsEntity>>

    @Query("SELECT COUNT(*) FROM earnings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EarningsEntity>)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}
