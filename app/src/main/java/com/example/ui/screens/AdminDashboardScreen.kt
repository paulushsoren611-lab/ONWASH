package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.PromoOfferEntity
import com.example.data.ServiceAreaEntity
import com.example.data.WashServiceEntity
import com.example.data.WorkerEntity
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.AquaLight
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.CoralError
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.util.ExternalIntents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    bookings: List<BookingEntity>,
    services: List<WashServiceEntity>,
    areas: List<ServiceAreaEntity>,
    offers: List<PromoOfferEntity>,
    workers: List<WorkerEntity>,
    onAssignWorker: (BookingEntity, WorkerEntity) -> Unit,
    onUpdateBookingStatus: (BookingEntity, BookingStatus) -> Unit,
    onUpdateService: (WashServiceEntity) -> Unit,
    onAddService: (WashServiceEntity) -> Unit,
    onDeleteService: (WashServiceEntity) -> Unit,
    onAddArea: (String) -> Unit,
    onToggleArea: (ServiceAreaEntity) -> Unit,
    onDeleteArea: (ServiceAreaEntity) -> Unit,
    onAddOffer: (PromoOfferEntity) -> Unit,
    onToggleOffer: (PromoOfferEntity) -> Unit,
    onDeleteOffer: (PromoOfferEntity) -> Unit,
    onAddWorker: (String, String, String) -> Unit,
    onToggleWorkerAvailability: (WorkerEntity) -> Unit,
    onDeleteWorker: (WorkerEntity) -> Unit,
    onExitAdmin: () -> Unit
) {
    BackHandler { onExitAdmin() }

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val todayLabel = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()) }

    val totalBookings = bookings.size
    val todaysBookings = bookings.count { it.bookingDate == todayLabel }
    val completedBookings = bookings.count { BookingStatus.fromName(it.bookingStatus) == BookingStatus.WASHING_COMPLETED }
    val pendingBookings = bookings.count {
        val st = BookingStatus.fromName(it.bookingStatus)
        st != BookingStatus.WASHING_COMPLETED && st != BookingStatus.CANCELLED
    }
    val totalRevenue = bookings
        .filter { BookingStatus.fromName(it.bookingStatus) != BookingStatus.CANCELLED }
        .sumOf { it.totalPriceInr }

    var editingService by remember { mutableStateOf<WashServiceEntity?>(null) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var showAddOfferDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var newAreaName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Admin Header + KPIs
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(TealDeep, TealPrimary)),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "PMS Car Wash Vijayawada Operations",
                            style = MaterialTheme.typography.bodySmall,
                            color = AquaLight
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onExitAdmin)
                            .testTag("admin_exit_button"),
                        color = PureWhite.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Exit Admin", tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exit", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { AdminKpiTile("Revenue", "₹$totalRevenue") }
                    item { AdminKpiTile("Total", "$totalBookings") }
                    item { AdminKpiTile("Today", "$todaysBookings") }
                    item { AdminKpiTile("Pending", "$pendingBookings") }
                    item { AdminKpiTile("Completed", "$completedBookings") }
                }

                Spacer(modifier = Modifier.height(14.dp))
                val tabs = listOf("Bookings", "Prices", "Areas & Offers", "Team")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.indices.toList()) { idx ->
                        val active = selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTab = idx }
                                .testTag("admin_tab_$idx"),
                            color = if (active) PureWhite else PureWhite.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tabs[idx],
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) TealDeep else PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> {
                // Bookings management
                if (bookings.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No customer bookings received yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bookings, key = { it.id }) { booking ->
                            AdminBookingCard(
                                booking = booking,
                                workers = workers,
                                onAssignWorker = { worker -> onAssignWorker(booking, worker) },
                                onChangeStatus = { status -> onUpdateBookingStatus(booking, status) },
                                onCallCustomer = { ExternalIntents.dialPhone(context, booking.customerPhone) }
                            )
                        }
                    }
                }
            }

            1 -> {
                // Services & Prices Management
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = { showAddServiceDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_add_service_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add New Wash Service")
                        }
                    }
                    items(services, key = { it.id }) { service ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(service.nameEn, style = MaterialTheme.typography.titleMedium, color = TealDeep)
                                        Text(
                                            text = "₹${service.priceInr} • ${service.durationMins} mins • ${service.category}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TealPrimary
                                        )
                                    }
                                    Switch(
                                        checked = service.isAvailable,
                                        onCheckedChange = { onUpdateService(service.copy(isAvailable = it)) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = TealPrimary)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { editingService = service },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit Price")
                                    }
                                    OutlinedButton(
                                        onClick = { onDeleteService(service) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CoralError),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = CoralError, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Remove", color = CoralError)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Vijayawada Areas & Promotional Offers
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Vijayawada Service Areas", style = MaterialTheme.typography.titleLarge, color = TealDeep)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newAreaName,
                                onValueChange = { newAreaName = it },
                                label = { Text("Add Vijayawada Area") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (newAreaName.isNotBlank()) {
                                        onAddArea(newAreaName)
                                        newAreaName = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Add")
                            }
                        }
                    }
                    items(areas, key = { it.id }) { area ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(area.name, style = MaterialTheme.typography.titleSmall, color = TealDeep, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = area.isActive,
                                    onCheckedChange = { onToggleArea(area) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = TealPrimary)
                                )
                                IconButton(onClick = { onDeleteArea(area) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove area", tint = CoralError)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Promotional Offers", style = MaterialTheme.typography.titleLarge, color = TealDeep)
                            Button(
                                onClick = { showAddOfferDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Offer")
                            }
                        }
                    }
                    items(offers, key = { it.id }) { offer ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${offer.code} • ${offer.title}", style = MaterialTheme.typography.titleSmall, color = TealDeep)
                                    Text(offer.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = offer.isActive,
                                    onCheckedChange = { onToggleOffer(offer) }
                                )
                                IconButton(onClick = { onDeleteOffer(offer) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete offer", tint = CoralError)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Workers, Customers & Payments
                val uniqueCustomers = remember(bookings) {
                    bookings.distinctBy { it.customerPhone }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Washing Workers (${workers.size})", style = MaterialTheme.typography.titleLarge, color = TealDeep)
                            Button(
                                onClick = { showAddWorkerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Worker")
                            }
                        }
                    }
                    items(workers, key = { it.id }) { worker ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(worker.name, style = MaterialTheme.typography.titleMedium, color = TealDeep)
                                    Text("+91 ${worker.phone} • ${worker.areaSpecialty}", style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = worker.isAvailable,
                                    onCheckedChange = { onToggleWorkerAvailability(worker) }
                                )
                                IconButton(onClick = { onDeleteWorker(worker) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete worker", tint = CoralError)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Customers (${uniqueCustomers.size})", style = MaterialTheme.typography.titleLarge, color = TealDeep)
                    }
                    if (uniqueCustomers.isEmpty()) {
                        item {
                            Text(
                                text = "Customers appear here once bookings are placed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(uniqueCustomers, key = { "cust_${it.customerPhone}" }) { b ->
                            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.customerName, style = MaterialTheme.typography.titleSmall, color = TealDeep)
                                        Text("+91 ${b.customerPhone} • ${b.areaName}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { ExternalIntents.dialPhone(context, b.customerPhone) }) {
                                        Icon(Icons.Default.Call, contentDescription = "Call customer", tint = TealPrimary)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Payment Records (${bookings.size})", style = MaterialTheme.typography.titleLarge, color = TealDeep)
                    }
                    items(bookings, key = { "pay_${it.id}" }) { b ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${b.bookingCode} • ${b.customerName}", style = MaterialTheme.typography.titleSmall, color = TealDeep)
                                    Text(PaymentMethod.fromName(b.paymentMethod).label, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("₹${b.totalPriceInr}", style = MaterialTheme.typography.titleSmall, color = TealPrimary)
                                    PaymentStatusBadge(PaymentStatus.fromName(b.paymentStatus))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingService?.let { svc ->
        EditServicePriceDialog(
            service = svc,
            onSave = { updated ->
                onUpdateService(updated)
                editingService = null
            },
            onDismiss = { editingService = null }
        )
    }

    if (showAddServiceDialog) {
        AddServiceDialog(
            onAdd = { newSvc ->
                onAddService(newSvc)
                showAddServiceDialog = false
            },
            onDismiss = { showAddServiceDialog = false }
        )
    }

    if (showAddOfferDialog) {
        AddOfferDialog(
            onAdd = { offer ->
                onAddOffer(offer)
                showAddOfferDialog = false
            },
            onDismiss = { showAddOfferDialog = false }
        )
    }

    if (showAddWorkerDialog) {
        AddWorkerDialog(
            onAdd = { name, phone, area ->
                onAddWorker(name, phone, area)
                showAddWorkerDialog = false
            },
            onDismiss = { showAddWorkerDialog = false }
        )
    }
}

@Composable
private fun AdminKpiTile(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = AquaLight)
        }
    }
}

@Composable
private fun AdminBookingCard(
    booking: BookingEntity,
    workers: List<WorkerEntity>,
    onAssignWorker: (WorkerEntity) -> Unit,
    onChangeStatus: (BookingStatus) -> Unit,
    onCallCustomer: () -> Unit
) {
    val currentStatus = BookingStatus.fromName(booking.bookingStatus)
    var showWorkerMenu by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${booking.bookingCode} • ₹${booking.totalPriceInr}", style = MaterialTheme.typography.titleMedium, color = TealDeep)
                StatusPill(currentStatus, AppLanguage.ENGLISH)
            }
            Text("${booking.serviceName} (${booking.vehicleType} • ${booking.vehicleRegNumber})", style = MaterialTheme.typography.bodyMedium)
            Text("${booking.customerName} • +91 ${booking.customerPhone}", style = MaterialTheme.typography.bodySmall, color = TealPrimary)
            Text("${booking.doorstepAddress}, ${booking.areaName}, Vijayawada", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Slot: ${booking.bookingDate} at ${booking.timeSlot}", style = MaterialTheme.typography.labelMedium)

            if (booking.assignedWorkerName.isNotBlank()) {
                Surface(color = AquaSurfaceTint, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "Assigned Worker: ${booking.assignedWorkerName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TealDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { showWorkerMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (booking.assignedWorkerName.isBlank()) "Assign Worker" else "Reassign")
                    }
                    DropdownMenu(expanded = showWorkerMenu, onDismissRequest = { showWorkerMenu = false }) {
                        workers.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("${w.name} (${w.areaSpecialty})") },
                                onClick = {
                                    onAssignWorker(w)
                                    showWorkerMenu = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = { showStatusMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update Status")
                    }
                    DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                        BookingStatus.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.labelEn) },
                                onClick = {
                                    onChangeStatus(st)
                                    showStatusMenu = false
                                }
                            )
                        }
                    }
                }

                IconButton(onClick = onCallCustomer) {
                    Icon(Icons.Default.Call, contentDescription = "Call customer", tint = TealPrimary)
                }
            }
        }
    }
}

@Composable
private fun EditServicePriceDialog(
    service: WashServiceEntity,
    onSave: (WashServiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(service.nameEn) }
    var price by remember { mutableStateOf(service.priceInr.toString()) }
    var duration by remember { mutableStateOf(service.durationMins.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Edit Service Price (₹)", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name") })
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { c -> c.isDigit() } },
                    label = { Text("Starting Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { c -> c.isDigit() } },
                    label = { Text("Duration (mins)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = price.toIntOrNull() ?: service.priceInr
                    val d = duration.toIntOrNull() ?: service.durationMins
                    onSave(service.copy(nameEn = name.ifBlank { service.nameEn }, priceInr = p, durationMins = d))
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) { Text("Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddServiceDialog(
    onAdd: (WashServiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("249") }
    var duration by remember { mutableStateOf("40") }
    var category by remember { mutableStateOf("CAR") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Add Wash Service", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name") })
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Short Description") })
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { c -> c.isDigit() } },
                    label = { Text("Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { c -> c.isDigit() } },
                    label = { Text("Duration (mins)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CAR", "BIKE").forEach { cat ->
                        OutlinedButton(onClick = { category = cat }) {
                            Text(if (category == cat) "✓ $cat" else cat)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            WashServiceEntity(
                                nameEn = name.trim(),
                                nameTe = name.trim(),
                                subtitleEn = subtitle.ifBlank { "Doorstep service in Vijayawada" },
                                subtitleTe = subtitle.ifBlank { "విజయవాడ డోర్‌స్టెప్ సేవ" },
                                descriptionEn = subtitle.ifBlank { "Professional doorstep wash." },
                                durationMins = duration.toIntOrNull() ?: 35,
                                priceInr = price.toIntOrNull() ?: 199,
                                category = category,
                                imageKey = if (category == "BIKE") "bike" else "exterior"
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) { Text("Add Service") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddOfferDialog(
    onAdd: (PromoOfferEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var flatDiscount by remember { mutableStateOf("50") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Create Promo Offer", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase().trim() }, label = { Text("Coupon Code (e.g., VJA50)") })
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Offer Title") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(
                    value = flatDiscount,
                    onValueChange = { flatDiscount = it.filter { c -> c.isDigit() } },
                    label = { Text("Flat Discount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank() && title.isNotBlank()) {
                        onAdd(
                            PromoOfferEntity(
                                code = code,
                                title = title.trim(),
                                description = desc.ifBlank { "Special Vijayawada doorstep discount." },
                                flatDiscountInr = flatDiscount.toIntOrNull() ?: 50,
                                badgeText = "SPECIAL"
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) { Text("Create Offer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddWorkerDialog(
    onAdd: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("Patamata & Labbipet") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Add Wash Technician", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Worker Name") })
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("10-Digit Mobile") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Vijayawada Areas Covered") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.length == 10) {
                        onAdd(name, phone, specialty)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) { Text("Add Worker") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
