package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.AppRole
import com.example.data.PmsDatabase
import com.example.data.PmsRepository
import com.example.ui.PmsViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.BookingsTrackingScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.CustomerProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkerDashboardScreen
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.PmsCarWashTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.util.AppStrings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = PmsDatabase.getInstance(applicationContext)
        val repository = PmsRepository(db.pmsDao())

        setContent {
            PmsCarWashTheme {
                val vm: PmsViewModel = viewModel(factory = PmsViewModel.factory(repository))
                PmsCarWashApp(vm)
            }
        }
    }
}

private data class CustomerNavItem(
    val tag: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun PmsCarWashApp(viewModel: PmsViewModel) {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    val services by viewModel.services.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val workers by viewModel.workers.collectAsStateWithLifecycle()
    val offers by viewModel.offers.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val savedVehicles by viewModel.savedVehicles.collectAsStateWithLifecycle()
    val savedAddresses by viewModel.savedAddresses.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val activeWorkerId by viewModel.activeWorkerId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val preselectedServiceId by viewModel.preselectedServiceId.collectAsStateWithLifecycle()
    val preselectedCouponCode by viewModel.preselectedCouponCode.collectAsStateWithLifecycle()
    val lastConfirmedBooking by viewModel.lastConfirmedBooking.collectAsStateWithLifecycle()

    val lang = AppLanguage.fromCode(profile.languageCode)

    when (currentRole) {
        AppRole.ADMIN -> {
            AdminDashboardScreen(
                bookings = bookings,
                services = services,
                areas = areas,
                offers = offers,
                workers = workers,
                onAssignWorker = viewModel::assignWorker,
                onUpdateBookingStatus = viewModel::updateBookingStatus,
                onUpdateService = viewModel::updateService,
                onAddService = viewModel::addService,
                onDeleteService = viewModel::deleteService,
                onAddArea = viewModel::addArea,
                onToggleArea = viewModel::toggleArea,
                onDeleteArea = viewModel::deleteArea,
                onAddOffer = viewModel::addOffer,
                onToggleOffer = viewModel::toggleOffer,
                onDeleteOffer = viewModel::deleteOffer,
                onAddWorker = viewModel::addWorker,
                onToggleWorkerAvailability = viewModel::toggleWorkerAvailability,
                onDeleteWorker = viewModel::deleteWorker,
                onExitAdmin = { viewModel.switchToRole(AppRole.CUSTOMER) }
            )
        }

        AppRole.WORKER -> {
            val activeWorker = workers.firstOrNull { it.id == activeWorkerId } ?: workers.firstOrNull()
            if (activeWorker != null) {
                WorkerDashboardScreen(
                    worker = activeWorker,
                    bookings = bookings,
                    onAcceptJob = { booking -> viewModel.assignWorker(booking, activeWorker) },
                    onUpdateStatus = viewModel::updateBookingStatus,
                    onLogoutWorker = { viewModel.switchToRole(AppRole.CUSTOMER) }
                )
            } else {
                viewModel.switchToRole(AppRole.CUSTOMER)
            }
        }

        AppRole.CUSTOMER -> {
            var selectedTab by rememberSaveable { mutableIntStateOf(0) }

            BackHandler(enabled = selectedTab != 0) {
                if (lastConfirmedBooking != null) {
                    viewModel.clearLastConfirmedBooking()
                }
                selectedTab = 0
            }

            val navItems = remember(lang) {
                listOf(
                    CustomerNavItem("nav_home", AppStrings.navHome(lang), Icons.Filled.Home, Icons.Outlined.Home),
                    CustomerNavItem("nav_book", AppStrings.navBook(lang), Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar),
                    CustomerNavItem("nav_bookings", AppStrings.navBookings(lang), Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
                    CustomerNavItem("nav_profile", AppStrings.navProfile(lang), Icons.Filled.Person, Icons.Outlined.Person)
                )
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 8.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEachIndexed { index, item ->
                            val selected = selectedTab == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (index != 1 && lastConfirmedBooking != null) {
                                        viewModel.clearLastConfirmedBooking()
                                    }
                                    selectedTab = index
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TealDeep,
                                    selectedTextColor = TealDeep,
                                    indicatorColor = AquaSurfaceTint,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                when (selectedTab) {
                    0 -> CustomerHomeScreen(
                        profile = profile,
                        services = services,
                        areas = areas,
                        offers = offers,
                        bookings = bookings,
                        notifications = notifications,
                        searchQuery = searchQuery,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onSelectArea = viewModel::selectArea,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onMarkNotificationsRead = viewModel::markNotificationsRead,
                        onBookService = { svc ->
                            viewModel.clearLastConfirmedBooking()
                            viewModel.selectServiceForBooking(svc.id)
                            selectedTab = 1
                        },
                        onApplyOfferAndBook = { offer ->
                            viewModel.clearLastConfirmedBooking()
                            val defaultSvc = services.firstOrNull { it.isAvailable }
                            if (defaultSvc != null) {
                                viewModel.selectServiceForBooking(defaultSvc.id, offer.code)
                            } else {
                                viewModel.applyCouponForBooking(offer.code)
                            }
                            selectedTab = 1
                        },
                        onOpenBookingsTab = { selectedTab = 2 },
                        modifier = Modifier.padding(innerPadding)
                    )

                    1 -> BookingScreen(
                        profile = profile,
                        services = services,
                        areas = areas,
                        offers = offers,
                        savedVehicles = savedVehicles,
                        savedAddresses = savedAddresses,
                        preselectedServiceId = preselectedServiceId,
                        preselectedCouponCode = preselectedCouponCode,
                        lastConfirmedBooking = lastConfirmedBooking,
                        calculateDiscount = viewModel::calculateDiscount,
                        onSubmitBooking = { service, vehicleType, reg, name, phone, area, address, date, slot, notes, offer, payment ->
                            viewModel.submitBooking(
                                service = service,
                                vehicleType = vehicleType,
                                vehicleRegNumber = reg,
                                customerName = name,
                                customerPhone = phone,
                                areaName = area,
                                doorstepAddress = address,
                                bookingDate = date,
                                timeSlot = slot,
                                specialInstructions = notes,
                                couponOffer = offer,
                                paymentMethod = payment,
                                onConfirmed = {}
                            )
                        },
                        onDismissConfirmation = viewModel::clearLastConfirmedBooking,
                        onGoToTracking = { selectedTab = 2 },
                        modifier = Modifier.padding(innerPadding)
                    )

                    2 -> BookingsTrackingScreen(
                        bookings = bookings,
                        language = lang,
                        onCancelBooking = viewModel::cancelBooking,
                        onSubmitReview = viewModel::submitReview,
                        onBookNowClick = {
                            viewModel.clearLastConfirmedBooking()
                            selectedTab = 1
                        },
                        modifier = Modifier.padding(innerPadding)
                    )

                    else -> CustomerProfileScreen(
                        profile = profile,
                        savedVehicles = savedVehicles,
                        savedAddresses = savedAddresses,
                        bookings = bookings,
                        areas = areas,
                        workers = workers,
                        onLogin = viewModel::loginCustomer,
                        onLogout = viewModel::logoutCustomer,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onAddVehicle = viewModel::addVehicle,
                        onDeleteVehicle = viewModel::deleteVehicle,
                        onAddAddress = viewModel::addAddress,
                        onDeleteAddress = viewModel::deleteAddress,
                        onOpenBookingsTab = { selectedTab = 2 },
                        onOpenAdminPortal = { viewModel.switchToRole(AppRole.ADMIN) },
                        onOpenWorkerPortal = { worker -> viewModel.switchToRole(AppRole.WORKER, worker.id) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
