package com.buildfleet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        EquipmentEntity::class,
        BookingEntity::class,
        RentalRequestEntity::class,
        RentalProgressEntity::class,
        EarningsEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BuildFleetDatabase : RoomDatabase() {
    abstract fun equipmentDao(): EquipmentDao
    abstract fun bookingDao(): BookingDao
    abstract fun rentalRequestDao(): RentalRequestDao
    abstract fun rentalProgressDao(): RentalProgressDao
    abstract fun earningsDao(): EarningsDao
    abstract fun notificationDao(): NotificationDao
}
