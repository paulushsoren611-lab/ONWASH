package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class PmsRepository(private val dao: PmsDao) {

    val services: Flow<List<WashServiceEntity>> = dao.observeAllServices()
    val areas: Flow<List<ServiceAreaEntity>> = dao.observeAllAreas()
    val workers: Flow<List<WorkerEntity>> = dao.observeAllWorkers()
    val offers: Flow<List<PromoOfferEntity>> = dao.observeAllOffers()
    val bookings: Flow<List<BookingEntity>> = dao.observeAllBookings()
    val profile: Flow<CustomerProfileEntity> = dao.observeProfile().map { it ?: CustomerProfileEntity() }
    val savedVehicles: Flow<List<SavedVehicleEntity>> = dao.observeSavedVehicles()
    val savedAddresses: Flow<List<SavedAddressEntity>> = dao.observeSavedAddresses()
    val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()

    suspend fun ensureSeeded() {
        if (dao.countServices() == 0) {
            dao.insertServices(defaultServices())
        }
        if (dao.countAreas() == 0) {
            dao.insertAreas(defaultVijayawadaAreas())
        }
        if (dao.countWorkers() == 0) {
            dao.insertWorkers(defaultWorkers())
        }
        if (dao.countOffers() == 0) {
            dao.insertOffers(defaultOffers())
        }
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(CustomerProfileEntity())
        }
    }

    // Customer profile & language
    suspend fun updateSelectedArea(area: String) {
        val current = dao.getProfileOnce() ?: CustomerProfileEntity()
        dao.upsertProfile(current.copy(selectedArea = area))
    }

    suspend fun updateLanguage(language: AppLanguage) {
        val current = dao.getProfileOnce() ?: CustomerProfileEntity()
        dao.upsertProfile(current.copy(languageCode = language.code))
    }

    suspend fun saveCustomerLogin(name: String, phone: String) {
        val current = dao.getProfileOnce() ?: CustomerProfileEntity()
        dao.upsertProfile(
            current.copy(
                name = name.trim(),
                phone = phone.trim(),
                isLoggedIn = true
            )
        )
    }

    suspend fun logoutCustomer() {
        val current = dao.getProfileOnce() ?: CustomerProfileEntity()
        dao.upsertProfile(current.copy(isLoggedIn = false))
    }

    // Saved vehicles & addresses
    suspend fun addVehicle(label: String, vehicleType: VehicleType, regNo: String) {
        dao.insertVehicle(
            SavedVehicleEntity(
                label = label.trim(),
                vehicleType = vehicleType.name,
                registrationNumber = regNo.trim().uppercase()
            )
        )
    }

    suspend fun deleteVehicle(vehicle: SavedVehicleEntity) = dao.deleteVehicle(vehicle)

    suspend fun addAddress(label: String, areaName: String, fullAddress: String) {
        dao.insertAddress(
            SavedAddressEntity(
                label = label.trim(),
                areaName = areaName.trim(),
                fullAddress = fullAddress.trim()
            )
        )
    }

    suspend fun deleteAddress(address: SavedAddressEntity) = dao.deleteAddress(address)

    // Bookings
    suspend fun createBooking(
        service: WashServiceEntity,
        vehicleType: VehicleType,
        vehicleRegNumber: String,
        customerName: String,
        customerPhone: String,
        areaName: String,
        doorstepAddress: String,
        bookingDate: String,
        timeSlot: String,
        specialInstructions: String,
        couponOffer: PromoOfferEntity?,
        paymentMethod: PaymentMethod
    ): BookingEntity {
        val discount = calculateDiscount(service.priceInr, couponOffer)
        val total = (service.priceInr - discount).coerceAtLeast(0)
        val bookingCode = generateBookingCode()
        val initialPaymentStatus = if (paymentMethod == PaymentMethod.CASH_ON_SERVICE) {
            PaymentStatus.PAY_ON_SERVICE
        } else {
            PaymentStatus.AWAITING_PROVIDER_CONFIRMATION
        }

        val booking = BookingEntity(
            bookingCode = bookingCode,
            serviceId = service.id,
            serviceName = service.nameEn,
            vehicleType = vehicleType.name,
            vehicleRegNumber = vehicleRegNumber.trim().uppercase(),
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            areaName = areaName.trim(),
            doorstepAddress = doorstepAddress.trim(),
            bookingDate = bookingDate,
            timeSlot = timeSlot,
            specialInstructions = specialInstructions.trim(),
            basePriceInr = service.priceInr,
            discountInr = discount,
            couponCode = couponOffer?.code ?: "",
            totalPriceInr = total,
            paymentMethod = paymentMethod.name,
            paymentStatus = initialPaymentStatus.name,
            bookingStatus = BookingStatus.BOOKING_CONFIRMED.name
        )

        val id = dao.insertBooking(booking).toInt()
        val saved = booking.copy(id = id)

        // Update customer profile info automatically if blank
        val currentProfile = dao.getProfileOnce() ?: CustomerProfileEntity()
        if (currentProfile.name.isBlank() || currentProfile.phone.isBlank()) {
            dao.upsertProfile(
                currentProfile.copy(
                    name = currentProfile.name.ifBlank { customerName.trim() },
                    phone = currentProfile.phone.ifBlank { customerPhone.trim() },
                    selectedArea = areaName
                )
            )
        }

        dao.insertNotification(
            AppNotificationEntity(
                title = "Booking Confirmed • $bookingCode",
                message = "${service.nameEn} scheduled for $bookingDate at $timeSlot in $areaName, Vijayawada. Total: ₹$total.",
                bookingCode = bookingCode
            )
        )
        return saved
    }

    suspend fun cancelBooking(booking: BookingEntity) {
        dao.updateBooking(
            booking.copy(
                bookingStatus = BookingStatus.CANCELLED.name,
                paymentStatus = PaymentStatus.CANCELLED.name
            )
        )
        dao.insertNotification(
            AppNotificationEntity(
                title = "Booking Cancelled • ${booking.bookingCode}",
                message = "Your ${booking.serviceName} booking for ${booking.bookingDate} has been cancelled.",
                bookingCode = booking.bookingCode
            )
        )
    }

    suspend fun submitReview(booking: BookingEntity, rating: Int, comment: String) {
        dao.updateBooking(
            booking.copy(
                rating = rating.coerceIn(1, 5),
                reviewComment = comment.trim()
            )
        )
    }

    // Admin & Worker booking operations
    suspend fun assignWorkerToBooking(booking: BookingEntity, worker: WorkerEntity) {
        val nextStatus = if (BookingStatus.fromName(booking.bookingStatus) == BookingStatus.BOOKING_CONFIRMED) {
            BookingStatus.WORKER_ASSIGNED.name
        } else {
            booking.bookingStatus
        }
        dao.updateBooking(
            booking.copy(
                assignedWorkerId = worker.id,
                assignedWorkerName = worker.name,
                assignedWorkerPhone = worker.phone,
                bookingStatus = nextStatus
            )
        )
        dao.insertNotification(
            AppNotificationEntity(
                title = "Worker Assigned • ${booking.bookingCode}",
                message = "${worker.name} (${worker.phone}) has been assigned to your doorstep wash in ${booking.areaName}.",
                bookingCode = booking.bookingCode
            )
        )
    }

    suspend fun updateBookingStatus(booking: BookingEntity, newStatus: BookingStatus) {
        val updatedPayment = if (
            newStatus == BookingStatus.WASHING_COMPLETED &&
            PaymentMethod.fromName(booking.paymentMethod) == PaymentMethod.CASH_ON_SERVICE
        ) {
            PaymentStatus.COLLECTED_AT_DOORSTEP.name
        } else if (newStatus == BookingStatus.CANCELLED) {
            PaymentStatus.CANCELLED.name
        } else {
            booking.paymentStatus
        }

        dao.updateBooking(
            booking.copy(
                bookingStatus = newStatus.name,
                paymentStatus = updatedPayment
            )
        )
        dao.insertNotification(
            AppNotificationEntity(
                title = "${newStatus.labelEn} • ${booking.bookingCode}",
                message = "Status updated for ${booking.serviceName} (${booking.vehicleRegNumber}).",
                bookingCode = booking.bookingCode
            )
        )
    }

    // Admin Service CRUD
    suspend fun updateService(service: WashServiceEntity) = dao.updateService(service)
    suspend fun addService(service: WashServiceEntity) = dao.insertService(service)
    suspend fun deleteService(service: WashServiceEntity) = dao.deleteService(service)

    // Admin Area CRUD
    suspend fun addArea(name: String) {
        if (name.isNotBlank()) {
            dao.insertArea(ServiceAreaEntity(name = name.trim(), isActive = true))
        }
    }

    suspend fun toggleArea(area: ServiceAreaEntity) = dao.updateArea(area.copy(isActive = !area.isActive))
    suspend fun deleteArea(area: ServiceAreaEntity) = dao.deleteArea(area)

    // Admin Worker CRUD
    suspend fun addWorker(name: String, phone: String, areaSpecialty: String) {
        dao.insertWorker(
            WorkerEntity(
                name = name.trim(),
                phone = phone.trim(),
                areaSpecialty = areaSpecialty.trim(),
                rating = 4.8,
                completedJobs = 0,
                isAvailable = true
            )
        )
    }

    suspend fun toggleWorkerAvailability(worker: WorkerEntity) =
        dao.updateWorker(worker.copy(isAvailable = !worker.isAvailable))

    suspend fun deleteWorker(worker: WorkerEntity) = dao.deleteWorker(worker)

    // Admin Offer CRUD
    suspend fun addOffer(offer: PromoOfferEntity) = dao.insertOffer(offer)
    suspend fun toggleOffer(offer: PromoOfferEntity) = dao.updateOffer(offer.copy(isActive = !offer.isActive))
    suspend fun deleteOffer(offer: PromoOfferEntity) = dao.deleteOffer(offer)

    // Notifications
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    fun calculateDiscount(basePrice: Int, offer: PromoOfferEntity?): Int {
        if (offer == null || !offer.isActive) return 0
        return if (offer.flatDiscountInr > 0) {
            offer.flatDiscountInr.coerceAtMost(basePrice)
        } else if (offer.discountPercent > 0) {
            val pct = (basePrice * offer.discountPercent) / 100
            if (offer.maxDiscountInr > 0) pct.coerceAtMost(offer.maxDiscountInr) else pct
        } else {
            0
        }
    }

    private fun generateBookingCode(): String {
        val num = Random.nextInt(1000, 9999)
        return "PMS-VJA-$num"
    }

    companion object {
        fun defaultServices(): List<WashServiceEntity> = listOf(
            WashServiceEntity(
                nameEn = "Exterior Car Wash",
                nameTe = "ఎక్స్‌టీరియర్ కార్ వాష్",
                subtitleEn = "Snow foam wash, alloy clean & tyre polish",
                subtitleTe = "స్నో ఫోమ్ వాష్, అలాయ్ క్లీన్ & టైర్ పాలిష్",
                descriptionEn = "High-pressure doorstep rinse, pH-neutral snow foam wash, microfiber dry, windshield shine, and tyre dressing.",
                durationMins = 30,
                priceInr = 199,
                category = "CAR",
                imageKey = "exterior",
                isPopular = true,
                isAvailable = true
            ),
            WashServiceEntity(
                nameEn = "Interior Car Cleaning",
                nameTe = "ఇంటీరియర్ కార్ క్లీనింగ్",
                subtitleEn = "Deep vacuuming, dashboard polish & sanitization",
                subtitleTe = "డీప్ వాక్యూమింగ్, డాష్‌బోర్డ్ పాలిష్ & శానిటైజేషన్",
                descriptionEn = "Complete cabin vacuuming, floor mat wash, AC vent dusting, leather/fabric wipe-down, and fresh odor neutralizer.",
                durationMins = 45,
                priceInr = 299,
                category = "CAR",
                imageKey = "interior",
                isPopular = true,
                isAvailable = true
            ),
            WashServiceEntity(
                nameEn = "Complete Car Wash",
                nameTe = "కంప్లీట్ కార్ వాష్",
                subtitleEn = "Full exterior foam wash + interior deep clean",
                subtitleTe = "పూర్తి ఎక్స్‌టీరియర్ ఫోమ్ వాష్ + ఇంటీరియర్ డీప్ క్లీన్",
                descriptionEn = "Our bestseller across Vijayawada! Combines Exterior Snow Foam Wash with full Interior Vacuuming, Dashboard Polish & Glass Shine.",
                durationMins = 60,
                priceInr = 399,
                category = "CAR",
                imageKey = "complete",
                isPopular = true,
                isAvailable = true
            ),
            WashServiceEntity(
                nameEn = "Premium Car Detailing",
                nameTe = "ప్రీమియం కార్ డీటైలింగ్",
                subtitleEn = "Wax polish, clay bar, deep stain & engine bay",
                subtitleTe = "వాక్స్ పాలిష్, డీప్ స్టెయిన్ రిమూవల్ & ఇంజిన్ బే",
                descriptionEn = "Showroom-grade doorstep detailing: exterior rubbing & carnauba wax coat, upholstery shampoo, trim restoration, and chrome polish.",
                durationMins = 120,
                priceInr = 999,
                category = "CAR",
                imageKey = "detailing",
                isPopular = true,
                isAvailable = true
            ),
            WashServiceEntity(
                nameEn = "Bike Washing",
                nameTe = "బైక్ వాషింగ్",
                subtitleEn = "Foam wash, chain area clean & matte/gloss polish",
                subtitleTe = "ఫోమ్ వాష్, చైన్ క్లీనింగ్ & బాడీ పాలిష్",
                descriptionEn = "Gentle pressure wash for bikes and scooters, degreaser rinse, microfiber wipe, seat shine, and protective body polish.",
                durationMins = 20,
                priceInr = 99,
                category = "BIKE",
                imageKey = "bike",
                isPopular = true,
                isAvailable = true
            )
        )

        fun defaultVijayawadaAreas(): List<ServiceAreaEntity> = listOf(
            "Patamata",
            "Benz Circle",
            "Auto Nagar",
            "Moghalrajpuram",
            "Governorpet",
            "Labbipet",
            "Bhavanipuram",
            "Kanuru",
            "Poranki",
            "Ramavarappadu",
            "Gunadala",
            "Enikepadu"
        ).map { ServiceAreaEntity(name = it, isActive = true) }

        fun defaultWorkers(): List<WorkerEntity> = listOf(
            WorkerEntity(
                name = "Ravi Kumar",
                phone = "9848011223",
                areaSpecialty = "Patamata & Benz Circle",
                rating = 4.9,
                completedJobs = 148,
                isAvailable = true
            ),
            WorkerEntity(
                name = "Suresh Babu",
                phone = "9848044556",
                areaSpecialty = "Labbipet & Moghalrajpuram",
                rating = 4.8,
                completedJobs = 112,
                isAvailable = true
            ),
            WorkerEntity(
                name = "Venkatesh Rao",
                phone = "9848077889",
                areaSpecialty = "Kanuru, Poranki & Auto Nagar",
                rating = 4.9,
                completedJobs = 96,
                isAvailable = true
            )
        )

        fun defaultOffers(): List<PromoOfferEntity> = listOf(
            PromoOfferEntity(
                code = "PMSFIRST",
                title = "First Wash Welcome Offer",
                description = "Flat ₹50 OFF on your first doorstep car wash in Vijayawada!",
                flatDiscountInr = 50,
                badgeText = "FIRST BOOKING",
                isActive = true
            ),
            PromoOfferEntity(
                code = "REFER100",
                title = "Refer a Friend Bonus",
                description = "Save ₹100 when you refer a Vijayawada neighbour to PMS Car Wash.",
                flatDiscountInr = 100,
                badgeText = "REFER & EARN",
                isActive = true
            ),
            PromoOfferEntity(
                code = "VIJAYAWADA20",
                title = "Vijayawada Festival Shine",
                description = "20% OFF up to ₹200 on Complete Wash & Premium Detailing.",
                discountPercent = 20,
                maxDiscountInr = 200,
                badgeText = "FESTIVAL",
                isActive = true
            )
        )
    }
}
