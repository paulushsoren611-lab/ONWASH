package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WashServiceEntity::class,
        ServiceAreaEntity::class,
        WorkerEntity::class,
        PromoOfferEntity::class,
        BookingEntity::class,
        CustomerProfileEntity::class,
        SavedVehicleEntity::class,
        SavedAddressEntity::class,
        AppNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PmsDatabase : RoomDatabase() {
    abstract fun pmsDao(): PmsDao

    companion object {
        @Volatile
        private var INSTANCE: PmsDatabase? = null

        fun getInstance(context: Context): PmsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PmsDatabase::class.java,
                    "pms_car_wash_vijayawada.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
