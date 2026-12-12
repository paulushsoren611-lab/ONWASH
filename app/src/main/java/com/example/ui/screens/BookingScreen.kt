package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BookingEntity
import com.example.data.CustomerProfileEntity
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.PromoOfferEntity
import com.example.data.SavedAddressEntity
import com.example.data.SavedVehicleEntity
import com.example.data.ServiceAreaEntity
import com.example.data.VehicleType
import com.example.data.WashServiceEntity
import com.example.ui.components.InvoiceDialog
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.VijayawadaAreaPickerSheet
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaLight
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealMedium
import com.example.ui.theme.TealPrimary
import com.example.util.AppStrings
import com.example.util.ExternalIntents
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun BookingScreen(
    profile: CustomerProfileEntity,
    services: List<WashServiceEntity>,
    areas: List<ServiceAreaEntity>,
    offers: List<PromoOfferEntity>,
    savedVehicles: List<SavedVehicleEntity>,
    savedAddresses: List<SavedAddressEntity>,
    preselectedServiceId: Int?,
    preselectedCouponCode: String,
    lastConfirmedBooking: BookingEntity?,
    calculateDiscount: (Int, PromoOfferEntity?) -> Int,
    onSubmitBooking: (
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
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    onGoToTracking: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (lastConfirmedBooking != null) {
        BookingConfirmationView(
            booking = lastConfirmedBooking,
            language = AppLanguage.fromCode(profile.languageCode),
            onBookAnother = onDismissConfirmation,
            onTrackBooking = {
                onDismissConfirmation()
                onGoToTracking()
            },
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val lang = AppLanguage.fromCode(profile.languageCode)
    val activeServices = remember(services) { services.filter { it.isAvailable } }
    val activeAreas = remember(areas) { areas.filter { it.isActive } }
    val activeOffers = remember(offers) { offers.filter { it.isActive } }

    val dateOptions = remember {
        val fmt = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        List(7) { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            val label = when (offset) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> fmt.format(cal.time)
            }
            label to fmt.format(cal.time)
        }
    }
    val timeSlots = remember {
        listOf("07:00 AM", "09:00 AM", "11:00 AM", "02:00 PM", "04:00 PM", "06:00 PM")
    }

    var selectedServiceId by remember(preselectedServiceId, activeServices) {
        mutableStateOf(preselectedServiceId ?: activeServices.firstOrNull()?.id ?: 0)
    }
    val selectedService = activeServices.firstOrNull { it.id == selectedServiceId } ?: activeServices.firstOrNull()

    var selectedVehicleType by remember { mutableStateOf(VehicleType.SEDAN) }
    LaunchedEffect(selectedService?.category) {
        if (selectedService?.category == "BIKE") {
            selectedVehicleType = VehicleType.BIKE
        } else if (selectedVehicleType == VehicleType.BIKE) {
            selectedVehicleType = VehicleType.SEDAN
        }
    }

    var vehicleRegNumber by remember { mutableStateOf(savedVehicles.firstOrNull()?.registrationNumber ?: "") }
    var customerName by remember(profile.name) { mutableStateOf(profile.name) }
    var customerPhone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var selectedAreaName by remember(profile.selectedArea, activeAreas) {
        val valid = activeAreas.any { it.name.equals(profile.selectedArea, ignoreCase = true) }
        mutableStateOf(if (valid) profile.selectedArea else activeAreas.firstOrNull()?.name ?: "")
    }
    var doorstepAddress by remember { mutableStateOf(savedAddresses.firstOrNull()?.fullAddress ?: "") }
    var selectedDate by remember { mutableStateOf(dateOptions.first().second) }
    var selectedTimeSlot by remember { mutableStateOf(timeSlots[1]) }
    var specialInstructions by remember { mutableStateOf("") }
    var couponInput by remember(preselectedCouponCode) { mutableStateOf(preselectedCouponCode) }
    var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.CASH_ON_SERVICE) }
    var showAreaSheet by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val matchedOffer = remember(couponInput, activeOffers) {
        activeOffers.firstOrNull { it.code.equals(couponInput.trim(), ignoreCase = true) }
    }
    val basePrice = selectedService?.priceInr ?: 0
    val discount = calculateDiscount(basePrice, matchedOffer)
    val totalPrice = (basePrice - discount).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(TealDeep, TealPrimary)),
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    Text(
                        text = "Book Doorstep Wash",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = AppStrings.vijayawadaOnlyBadge(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = AquaLight
                    )
                }
            }
        }

        // 1. Service selection
        item {
            BookingSectionCard(title = "1. Select Wash Service") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(activeServices, key = { it.id }) { svc ->
                        val isSelected = svc.id == selectedService?.id
                        Surface(
                            modifier = Modifier
                                .width(168.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedServiceId = svc.id }
                                .testTag("booking_service_option_${svc.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) TealPrimary else AquaSurfaceTint,
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) TealDeep else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = svc.displayName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) PureWhite else TealDeep,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "₹${svc.priceInr}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) AquaLight else TealPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${svc.durationMins}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) PureWhite.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Vehicle details
        item {
            BookingSectionCard(title = "2. Vehicle Details") {
                if (savedVehicles.isNotEmpty()) {
                    Text(
                        text = "Quick Pick Saved Vehicle",
                        style = MaterialTheme.typography.labelSmall,
                        color = TealMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedVehicles, key = { it.id }) { v ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedVehicleType = VehicleType.fromName(v.vehicleType)
                                        vehicleRegNumber = v.registrationNumber
                                    },
                                color = AquaSurfaceTint,
                                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = "${v.label} (${v.registrationNumber})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TealDeep,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VehicleType.entries) { vt ->
                        val isSelected = vt == selectedVehicleType
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedVehicleType = vt }
                                .testTag("vehicle_type_${vt.name.lowercase()}"),
                            color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (isSelected) TealPrimary else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = if (isSelected) PureWhite else TealPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = vt.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) PureWhite else TealDeep
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = vehicleRegNumber,
                    onValueChange = {
                        vehicleRegNumber = it.uppercase().take(15)
                        validationError = null
                    },
                    label = { Text("Vehicle Registration Number") },
                    placeholder = { Text("e.g., AP 16 AB 1234") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_vehicle_reg_input")
                )
            }
        }

        // 3. Customer Details & Vijayawada Doorstep Address
        item {
            BookingSectionCard(title = "3. Customer & Vijayawada Address") {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = {
                        customerName = it
                        validationError = null
                    },
                    label = { Text("Customer Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = {
                        customerPhone = it.filter { ch -> ch.isDigit() }.take(10)
                        validationError = null
                    },
                    label = { Text("Mobile Number (10 digits)") },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_phone_input")
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Vijayawada Area Selector (Strict)
                Text(
                    text = "Vijayawada Service Location (Required)",
                    style = MaterialTheme.typography.labelMedium,
                    color = TealDeep
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showAreaSheet = true }
                        .testTag("booking_area_selector"),
                    shape = RoundedCornerShape(14.dp),
                    color = AquaSurfaceTint,
                    border = BorderStroke(1.dp, TealPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = TealPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedAreaName.ifBlank { "Select Vijayawada Area" },
                                style = MaterialTheme.typography.titleMedium,
                                color = TealDeep
                            )
                            Text(
                                text = "Only listed Vijayawada city service areas accepted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select area", tint = TealPrimary)
                    }
                }

                if (savedAddresses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedAddresses, key = { it.id }) { addr ->
                            val isActiveArea = activeAreas.any { it.name.equals(addr.areaName, ignoreCase = true) }
                            if (isActiveArea) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedAreaName = addr.areaName
                                            doorstepAddress = addr.fullAddress
                                        },
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "${addr.label} • ${addr.areaName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TealDeep,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = doorstepAddress,
                    onValueChange = {
                        doorstepAddress = it
                        validationError = null
                    },
                    label = { Text("Complete Doorstep Address") },
                    placeholder = { Text("Flat/Door No, Apartment, Street, Landmark") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_address_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        ExternalIntents.openGoogleMapsLocation(context, selectedAreaName, doorstepAddress)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TealPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check Location on Google Maps", color = TealPrimary)
                }
            }
        }

        // 4. Date & Time Slot
        item {
            BookingSectionCard(title = "4. Schedule Date & Time Slot") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateOptions) { (shortLabel, fullDate) ->
                        val selected = selectedDate == fullDate
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedDate = fullDate },
                            color = if (selected) TealPrimary else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (selected) TealPrimary else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PureWhite else TealDeep,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = fullDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) AquaLight else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timeSlots.take(3).forEach { slot ->
                        TimeSlotChip(
                            slot = slot,
                            selected = selectedTimeSlot == slot,
                            onClick = { selectedTimeSlot = slot },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timeSlots.drop(3).forEach { slot ->
                        TimeSlotChip(
                            slot = slot,
                            selected = selectedTimeSlot == slot,
                            onClick = { selectedTimeSlot = slot },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = specialInstructions,
                    onValueChange = { specialInstructions = it },
                    label = { Text("Special Instructions (Optional)") },
                    placeholder = { Text("Water tap available / basement parking / call on arrival") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 5. Coupon & Payment Method
        item {
            BookingSectionCard(title = "5. Offers & Payment Method") {
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = { couponInput = it.uppercase().trim() },
                    label = { Text("Coupon Code (Optional)") },
                    placeholder = { Text("e.g., PMSFIRST, REFER100, VIJAYAWADA20") },
                    leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = null, tint = TealPrimary) },
                    trailingIcon = {
                        if (matchedOffer != null) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Applied", tint = EmeraldSuccess)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_coupon_input")
                )
                if (activeOffers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeOffers, key = { it.id }) { offer ->
                            val applied = matchedOffer?.id == offer.id
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { couponInput = offer.code },
                                color = if (applied) EmeraldContainer else AquaSurfaceTint,
                                border = BorderStroke(1.dp, if (applied) EmeraldSuccess else TealPrimary.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = if (applied) "✓ ${offer.code} Applied" else "Apply ${offer.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (applied) EmeraldSuccess else TealDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Select Payment Method",
                    style = MaterialTheme.typography.titleSmall,
                    color = TealDeep
                )
                Spacer(modifier = Modifier.height(6.dp))
                PaymentMethod.entries.forEach { method ->
                    val isSelected = selectedPaymentMethod == method
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedPaymentMethod = method }
                            .testTag("payment_method_${method.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) AquaSurfaceTint else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) TealPrimary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedPaymentMethod = method },
                                colors = RadioButtonDefaults.colors(selectedColor = TealPrimary)
                            )
                            Icon(
                                imageVector = if (method.isUpi) Icons.Default.AccountBalanceWallet else Icons.Default.Payments,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = method.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TealDeep
                                )
                                Text(
                                    text = if (method.isUpi) {
                                        "Opens UPI app • Verified by provider"
                                    } else {
                                        "Pay in cash after doorstep wash completion"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (selectedPaymentMethod.isUpi) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = AmberContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Online UPI payment will remain Pending Verification until confirmed by your payment provider.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                }
            }
        }

        // 6. Price Summary & Confirm CTA
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.5.dp, TealPrimary)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Price Summary",
                        style = MaterialTheme.typography.titleLarge,
                        color = TealDeep
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(selectedService?.nameEn ?: "Selected Service", style = MaterialTheme.typography.bodyMedium)
                        Text("₹$basePrice", style = MaterialTheme.typography.titleSmall)
                    }
                    if (discount > 0 && matchedOffer != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Coupon (${matchedOffer.code})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldSuccess
                            )
                            Text(
                                text = "- ₹$discount",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldSuccess
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Amount", style = MaterialTheme.typography.titleMedium, color = TealDeep)
                        Text(
                            text = "₹$totalPrice",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TealPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralError,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val svc = selectedService
                            val areaValid = activeAreas.any { it.name.equals(selectedAreaName, ignoreCase = true) }
                            when {
                                svc == null -> validationError = "Please select an available washing service."
                                vehicleRegNumber.trim().length < 5 -> validationError = "Please enter a valid vehicle registration number (e.g., AP 16 AB 1234)."
                                customerName.trim().length < 2 -> validationError = "Please enter customer name."
                                customerPhone.length != 10 -> validationError = "Please enter a valid 10-digit mobile number."
                                !areaValid -> validationError = "Bookings are strictly accepted only in active Vijayawada service areas."
                                doorstepAddress.trim().length < 8 -> validationError = "Please enter your complete doorstep address in Vijayawada."
                                else -> {
                                    validationError = null
                                    onSubmitBooking(
                                        svc,
                                        selectedVehicleType,
                                        vehicleRegNumber,
                                        customerName,
                                        customerPhone,
                                        selectedAreaName,
                                        doorstepAddress,
                                        selectedDate,
                                        selectedTimeSlot,
                                        specialInstructions,
                                        matchedOffer,
                                        selectedPaymentMethod
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_booking_button")
                    ) {
                        Text(
                            text = "${AppStrings.confirmBooking(lang)} • ₹$totalPrice",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }

    if (showAreaSheet) {
        VijayawadaAreaPickerSheet(
            areas = areas,
            selectedArea = selectedAreaName,
            onSelectArea = { selectedAreaName = it },
            onDismiss = { showAreaSheet = false }
        )
    }
}

@Composable
private fun BookingConfirmationView(
    booking: BookingEntity,
    language: AppLanguage,
    onBookAnother: () -> Unit,
    onTrackBooking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val paymentMethod = PaymentMethod.fromName(booking.paymentMethod)
    val paymentStatus = PaymentStatus.fromName(booking.paymentStatus)
    var showInvoice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(TealDeep, TealPrimary)),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .statusBarsPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Booking Confirmed",
                            tint = AquaLight,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Booking Confirmed!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Booking ID: ${booking.bookingCode}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TealDeep,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(booking.serviceName, style = MaterialTheme.typography.titleLarge, color = TealDeep)
                        Text("₹${booking.totalPriceInr}", style = MaterialTheme.typography.headlineSmall, color = TealPrimary)
                    }
                    HorizontalDivider()
                    SummaryDetailRow("Vehicle", "${booking.vehicleType} • ${booking.vehicleRegNumber}")
                    SummaryDetailRow("Customer", "${booking.customerName} (+91 ${booking.customerPhone})")
                    SummaryDetailRow("Vijayawada Area", booking.areaName)
                    SummaryDetailRow("Doorstep Address", booking.doorstepAddress)
                    SummaryDetailRow("Schedule", "${booking.bookingDate} at ${booking.timeSlot}")
                    SummaryDetailRow("Payment Method", paymentMethod.label)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payment Status",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PaymentStatusBadge(paymentStatus, language)
                    }

                    if (paymentMethod.isUpi) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                ExternalIntents.launchUpiPaymentApp(
                                    context = context,
                                    amountInr = booking.totalPriceInr,
                                    bookingCode = booking.bookingCode,
                                    preferredAppName = paymentMethod.label
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("launch_upi_payment_button")
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = TealDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open ${paymentMethod.label} to Pay ₹${booking.totalPriceInr}",
                                color = TealDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Note: Payment status updates only after real payment provider confirmation.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTrackBooking,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("track_confirmed_booking_button")
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Track Booking Live")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showInvoice = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Invoice")
                    }
                    OutlinedButton(
                        onClick = {
                            ExternalIntents.openWhatsAppSupport(
                                context,
                                "Hi PMS Car Wash Vijayawada! My booking ID is ${booking.bookingCode} for ${booking.serviceName} in ${booking.areaName} on ${booking.bookingDate} at ${booking.timeSlot}."
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }

                OutlinedButton(
                    onClick = onBookAnother,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Book Another Wash")
                }
            }
        }
    }

    if (showInvoice) {
        InvoiceDialog(booking = booking, onDismiss = { showInvoice = false })
    }
}

@Composable
private fun BookingSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TealDeep,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun TimeSlotChip(
    slot: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) TealPrimary else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (selected) TealPrimary else MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = slot,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) PureWhite else TealDeep,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SummaryDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.62f)
        )
    }
}
