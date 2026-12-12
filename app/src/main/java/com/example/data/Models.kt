package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "EN"),
    TELUGU("te", "తెలుగు");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class AppRole {
    CUSTOMER,
    ADMIN,
    WORKER
}

enum class VehicleType(val label: String, val multiplierNote: String) {
    HATCHBACK("Hatchback", "Standard"),
    SEDAN("Sedan", "Standard"),
    SUV("SUV / MUV", "Large Cabin"),
    LUXURY("Luxury Car", "Premium Care"),
    BIKE("Bike / Scooter", "Two-Wheeler");

    companion object {
        fun fromName(name: String): VehicleType =
            entries.firstOrNull { it.name == name } ?: HATCHBACK
    }
}

enum class BookingStatus(val stepIndex: Int, val labelEn: String, val labelTe: String) {
    BOOKING_CONFIRMED(0, "Booking Confirmed", "బుకింగ్ నిర్ధారించబడింది"),
    WORKER_ASSIGNED(1, "Worker Assigned", "వర్కర్ కేటాయించబడ్డారు"),
    WORKER_ON_THE_WAY(2, "Worker On The Way", "వర్కర్ దారిలో ఉన్నారు"),
    WASHING_STARTED(3, "Washing Started", "వాషింగ్ ప్రారంభమైంది"),
    WASHING_COMPLETED(4, "Washing Completed", "వాషింగ్ పూర్తయింది"),
    CANCELLED(-1, "Cancelled", "రద్దు చేయబడింది");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.TELUGU) labelTe else labelEn

    companion object {
        val activeTimeline = listOf(
            BOOKING_CONFIRMED,
            WORKER_ASSIGNED,
            WORKER_ON_THE_WAY,
            WASHING_STARTED,
            WASHING_COMPLETED
        )

        fun fromName(name: String): BookingStatus =
            entries.firstOrNull { it.name == name } ?: BOOKING_CONFIRMED
    }
}

enum class PaymentMethod(val label: String, val isUpi: Boolean) {
    UPI("UPI Payment", true),
    GOOGLE_PAY("Google Pay", true),
    PHONEPE("PhonePe", true),
    PAYTM("Paytm", true),
    CASH_ON_SERVICE("Cash on Service", false);

    companion object {
        fun fromName(name: String): PaymentMethod =
            entries.firstOrNull { it.name == name } ?: CASH_ON_SERVICE
    }
}

enum class PaymentStatus(val labelEn: String, val labelTe: String) {
    PAY_ON_SERVICE("Pay on Service", "సర్వీస్ సమయంలో చెల్లింపు"),
    AWAITING_PROVIDER_CONFIRMATION("Awaiting Payment Confirmation", "చెల్లింపు నిర్ధారణ వేచి ఉంది"),
    COLLECTED_AT_DOORSTEP("Collected at Doorstep", "డోర్‌స్టెప్‌లో స్వీకరించబడింది"),
    CANCELLED("Cancelled", "రద్దు చేయబడింది");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.TELUGU) labelTe else labelEn

    companion object {
        fun fromName(name: String): PaymentStatus =
            entries.firstOrNull { it.name == name } ?: PAY_ON_SERVICE
    }
}

@Entity(tableName = "wash_services")
data class WashServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameEn: String,
    val nameTe: String,
    val subtitleEn: String,
    val subtitleTe: String,
    val descriptionEn: String,
    val durationMins: Int,
    val priceInr: Int,
    val category: String, // "CAR" or "BIKE"
    val imageKey: String, // "exterior", "interior", "complete", "detailing", "bike"
    val isPopular: Boolean = true,
    val isAvailable: Boolean = true
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU && nameTe.isNotBlank()) nameTe else nameEn

    fun displaySubtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.TELUGU && subtitleTe.isNotBlank()) subtitleTe else subtitleEn
}

@Entity(tableName = "service_areas")
data class ServiceAreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isActive: Boolean = true
)

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val areaSpecialty: String,
    val rating: Double = 4.8,
    val completedJobs: Int = 0,
    val isAvailable: Boolean = true
)

@Entity(tableName = "promo_offers")
data class PromoOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val title: String,
    val description: String,
    val flatDiscountInr: Int = 0,
    val discountPercent: Int = 0,
    val maxDiscountInr: Int = 0,
    val badgeText: String = "OFFER",
    val isActive: Boolean = true
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingCode: String,
    val serviceId: Int,
    val serviceName: String,
    val vehicleType: String,
    val vehicleRegNumber: String,
    val customerName: String,
    val customerPhone: String,
    val areaName: String,
    val doorstepAddress: String,
    val bookingDate: String,
    val timeSlot: String,
    val specialInstructions: String,
    val basePriceInr: Int,
    val discountInr: Int,
    val couponCode: String,
    val totalPriceInr: Int,
    val paymentMethod: String,
    val paymentStatus: String,
    val bookingStatus: String,
    val assignedWorkerId: Int? = null,
    val assignedWorkerName: String = "",
    val assignedWorkerPhone: String = "",
    val rating: Int = 0,
    val reviewComment: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_profile")
data class CustomerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val phone: String = "",
    val isLoggedIn: Boolean = false,
    val languageCode: String = AppLanguage.ENGLISH.code,
    val selectedArea: String = "Patamata"
)

@Entity(tableName = "saved_vehicles")
data class SavedVehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val vehicleType: String,
    val registrationNumber: String
)

@Entity(tableName = "saved_addresses")
data class SavedAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val areaName: String,
    val fullAddress: String
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val bookingCode: String = "",
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
