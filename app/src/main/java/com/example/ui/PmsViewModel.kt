package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppNotificationEntity
import com.example.data.AppRole
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.CustomerProfileEntity
import com.example.data.PaymentMethod
import com.example.data.PmsRepository
import com.example.data.PromoOfferEntity
import com.example.data.SavedAddressEntity
import com.example.data.SavedVehicleEntity
import com.example.data.ServiceAreaEntity
import com.example.data.VehicleType
import com.example.data.WashServiceEntity
import com.example.data.WorkerEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PmsViewModel(private val repository: PmsRepository) : ViewModel() {

    val services: StateFlow<List<WashServiceEntity>> = repository.services
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val areas: StateFlow<List<ServiceAreaEntity>> = repository.areas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val workers: StateFlow<List<WorkerEntity>> = repository.workers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val offers: StateFlow<List<PromoOfferEntity>> = repository.offers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookings: StateFlow<List<BookingEntity>> = repository.bookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profile: StateFlow<CustomerProfileEntity> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomerProfileEntity())

    val savedVehicles: StateFlow<List<SavedVehicleEntity>> = repository.savedVehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedAddresses: StateFlow<List<SavedAddressEntity>> = repository.savedAddresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notifications: StateFlow<List<AppNotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _currentRole = MutableStateFlow(AppRole.CUSTOMER)
    val currentRole: StateFlow<AppRole> = _currentRole.asStateFlow()

    private val _activeWorkerId = MutableStateFlow<Int?>(null)
    val activeWorkerId: StateFlow<Int?> = _activeWorkerId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _preselectedServiceId = MutableStateFlow<Int?>(null)
    val preselectedServiceId: StateFlow<Int?> = _preselectedServiceId.asStateFlow()

    private val _preselectedCouponCode = MutableStateFlow("")
    val preselectedCouponCode: StateFlow<String> = _preselectedCouponCode.asStateFlow()

    private val _lastConfirmedBooking = MutableStateFlow<BookingEntity?>(null)
    val lastConfirmedBooking: StateFlow<BookingEntity?> = _lastConfirmedBooking.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectServiceForBooking(serviceId: Int, couponCode: String = "") {
        _preselectedServiceId.value = serviceId
        if (couponCode.isNotBlank()) {
            _preselectedCouponCode.value = couponCode
        }
    }

    fun applyCouponForBooking(couponCode: String) {
        _preselectedCouponCode.value = couponCode
    }

    fun clearLastConfirmedBooking() {
        _lastConfirmedBooking.value = null
    }

    fun switchToRole(role: AppRole, workerId: Int? = null) {
        _currentRole.value = role
        _activeWorkerId.value = workerId
    }

    fun selectArea(areaName: String) {
        viewModelScope.launch { repository.updateSelectedArea(areaName) }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val current = AppLanguage.fromCode(profile.value.languageCode)
            val next = if (current == AppLanguage.ENGLISH) AppLanguage.TELUGU else AppLanguage.ENGLISH
            repository.updateLanguage(next)
        }
    }

    fun loginCustomer(name: String, phone: String) {
        viewModelScope.launch { repository.saveCustomerLogin(name, phone) }
    }

    fun logoutCustomer() {
        viewModelScope.launch { repository.logoutCustomer() }
    }

    fun addVehicle(label: String, type: VehicleType, regNo: String) {
        viewModelScope.launch { repository.addVehicle(label, type, regNo) }
    }

    fun deleteVehicle(vehicle: SavedVehicleEntity) {
        viewModelScope.launch { repository.deleteVehicle(vehicle) }
    }

    fun addAddress(label: String, areaName: String, fullAddress: String) {
        viewModelScope.launch { repository.addAddress(label, areaName, fullAddress) }
    }

    fun deleteAddress(address: SavedAddressEntity) {
        viewModelScope.launch { repository.deleteAddress(address) }
    }

    fun submitBooking(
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
        paymentMethod: PaymentMethod,
        onConfirmed: (BookingEntity) -> Unit
    ) {
        viewModelScope.launch {
            val booking = repository.createBooking(
                service = service,
                vehicleType = vehicleType,
                vehicleRegNumber = vehicleRegNumber,
                customerName = customerName,
                customerPhone = customerPhone,
                areaName = areaName,
                doorstepAddress = doorstepAddress,
                bookingDate = bookingDate,
                timeSlot = timeSlot,
                specialInstructions = specialInstructions,
                couponOffer = couponOffer,
                paymentMethod = paymentMethod
            )
            _lastConfirmedBooking.value = booking
            _preselectedCouponCode.value = ""
            onConfirmed(booking)
        }
    }

    fun calculateDiscount(basePrice: Int, offer: PromoOfferEntity?): Int =
        repository.calculateDiscount(basePrice, offer)

    fun cancelBooking(booking: BookingEntity) {
        viewModelScope.launch { repository.cancelBooking(booking) }
    }

    fun submitReview(booking: BookingEntity, rating: Int, comment: String) {
        viewModelScope.launch { repository.submitReview(booking, rating, comment) }
    }

    fun markNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    // Admin & Worker actions
    fun assignWorker(booking: BookingEntity, worker: WorkerEntity) {
        viewModelScope.launch { repository.assignWorkerToBooking(booking, worker) }
    }

    fun updateBookingStatus(booking: BookingEntity, status: BookingStatus) {
        viewModelScope.launch { repository.updateBookingStatus(booking, status) }
    }

    fun updateService(service: WashServiceEntity) {
        viewModelScope.launch { repository.updateService(service) }
    }

    fun addService(service: WashServiceEntity) {
        viewModelScope.launch { repository.addService(service) }
    }

    fun deleteService(service: WashServiceEntity) {
        viewModelScope.launch { repository.deleteService(service) }
    }

    fun addArea(name: String) {
        viewModelScope.launch { repository.addArea(name) }
    }

    fun toggleArea(area: ServiceAreaEntity) {
        viewModelScope.launch { repository.toggleArea(area) }
    }

    fun deleteArea(area: ServiceAreaEntity) {
        viewModelScope.launch { repository.deleteArea(area) }
    }

    fun addWorker(name: String, phone: String, areaSpecialty: String) {
        viewModelScope.launch { repository.addWorker(name, phone, areaSpecialty) }
    }

    fun toggleWorkerAvailability(worker: WorkerEntity) {
        viewModelScope.launch { repository.toggleWorkerAvailability(worker) }
    }

    fun deleteWorker(worker: WorkerEntity) {
        viewModelScope.launch { repository.deleteWorker(worker) }
    }

    fun addOffer(offer: PromoOfferEntity) {
        viewModelScope.launch { repository.addOffer(offer) }
    }

    fun toggleOffer(offer: PromoOfferEntity) {
        viewModelScope.launch { repository.toggleOffer(offer) }
    }

    fun deleteOffer(offer: PromoOfferEntity) {
        viewModelScope.launch { repository.deleteOffer(offer) }
    }

    companion object {
        fun factory(repository: PmsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PmsViewModel(repository) as T
                }
            }
    }
}
