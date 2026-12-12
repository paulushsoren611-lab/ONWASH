package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PmsDao {
    // Services
    @Query("SELECT * FROM wash_services ORDER BY id ASC")
    fun observeAllServices(): Flow<List<WashServiceEntity>>

    @Query("SELECT COUNT(*) FROM wash_services")
    suspend fun countServices(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<WashServiceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: WashServiceEntity): Long

    @Update
    suspend fun updateService(service: WashServiceEntity)

    @Delete
    suspend fun deleteService(service: WashServiceEntity)

    // Vijayawada Service Areas
    @Query("SELECT * FROM service_areas ORDER BY name ASC")
    fun observeAllAreas(): Flow<List<ServiceAreaEntity>>

    @Query("SELECT COUNT(*) FROM service_areas")
    suspend fun countAreas(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAreas(areas: List<ServiceAreaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArea(area: ServiceAreaEntity)

    @Update
    suspend fun updateArea(area: ServiceAreaEntity)

    @Delete
    suspend fun deleteArea(area: ServiceAreaEntity)

    // Workers
    @Query("SELECT * FROM workers ORDER BY id ASC")
    fun observeAllWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT COUNT(*) FROM workers")
    suspend fun countWorkers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkers(workers: List<WorkerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: WorkerEntity)

    @Update
    suspend fun updateWorker(worker: WorkerEntity)

    @Delete
    suspend fun deleteWorker(worker: WorkerEntity)

    // Promo Offers
    @Query("SELECT * FROM promo_offers ORDER BY id ASC")
    fun observeAllOffers(): Flow<List<PromoOfferEntity>>

    @Query("SELECT COUNT(*) FROM promo_offers")
    suspend fun countOffers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<PromoOfferEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: PromoOfferEntity)

    @Update
    suspend fun updateOffer(offer: PromoOfferEntity)

    @Delete
    suspend fun deleteOffer(offer: PromoOfferEntity)

    // Bookings
    @Query("SELECT * FROM bookings ORDER BY createdAtMillis DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    // Customer Profile
    @Query("SELECT * FROM customer_profile WHERE id = 1")
    fun observeProfile(): Flow<CustomerProfileEntity?>

    @Query("SELECT * FROM customer_profile WHERE id = 1")
    suspend fun getProfileOnce(): CustomerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: CustomerProfileEntity)

    // Saved Vehicles
    @Query("SELECT * FROM saved_vehicles ORDER BY id DESC")
    fun observeSavedVehicles(): Flow<List<SavedVehicleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: SavedVehicleEntity)

    @Delete
    suspend fun deleteVehicle(vehicle: SavedVehicleEntity)

    // Saved Addresses
    @Query("SELECT * FROM saved_addresses ORDER BY id DESC")
    fun observeSavedAddresses(): Flow<List<SavedAddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: SavedAddressEntity)

    @Delete
    suspend fun deleteAddress(address: SavedAddressEntity)

    // Notifications
    @Query("SELECT * FROM app_notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()
}
