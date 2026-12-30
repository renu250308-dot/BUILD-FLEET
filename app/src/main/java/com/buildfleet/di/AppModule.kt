package com.buildfleet.di

import android.content.Context
import androidx.room.Room
import com.buildfleet.data.local.BookingDao
import com.buildfleet.data.local.BuildFleetDatabase
import com.buildfleet.data.local.EarningsDao
import com.buildfleet.data.local.EquipmentDao
import com.buildfleet.data.local.NotificationDao
import com.buildfleet.data.local.RentalProgressDao
import com.buildfleet.data.local.RentalRequestDao
import com.buildfleet.data.remote.DemoFirebaseFallbackDataSource
import com.buildfleet.data.remote.RemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BuildFleetDatabase =
        Room.databaseBuilder(
            context,
            BuildFleetDatabase::class.java,
            "buildfleet.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()

    @Provides fun provideEquipmentDao(db: BuildFleetDatabase): EquipmentDao = db.equipmentDao()
    @Provides fun provideBookingDao(db: BuildFleetDatabase): BookingDao = db.bookingDao()
    @Provides fun provideRentalRequestDao(db: BuildFleetDatabase): RentalRequestDao = db.rentalRequestDao()
    @Provides fun provideRentalProgressDao(db: BuildFleetDatabase): RentalProgressDao = db.rentalProgressDao()
    @Provides fun provideEarningsDao(db: BuildFleetDatabase): EarningsDao = db.earningsDao()
    @Provides fun provideNotificationDao(db: BuildFleetDatabase): NotificationDao = db.notificationDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteModule {
    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(impl: DemoFirebaseFallbackDataSource): RemoteDataSource
}
