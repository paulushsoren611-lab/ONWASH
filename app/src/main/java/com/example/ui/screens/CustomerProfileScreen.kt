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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Translate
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BookingEntity
import com.example.data.CustomerProfileEntity
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.SavedAddressEntity
import com.example.data.SavedVehicleEntity
import com.example.data.ServiceAreaEntity
import com.example.data.VehicleType
import com.example.data.WorkerEntity
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.WorkerLoginDialog
import com.example.ui.theme.AquaLight
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.util.ExternalIntents

@Composable
fun CustomerProfileScreen(
    profile: CustomerProfileEntity,
    savedVehicles: List<SavedVehicleEntity>,
    savedAddresses: List<SavedAddressEntity>,
    bookings: List<BookingEntity>,
    areas: List<ServiceAreaEntity>,
    workers: List<WorkerEntity>,
    onLogin: (String, String) -> Unit,
    onLogout: () -> Unit,
    onToggleLanguage: () -> Unit,
    onAddVehicle: (String, VehicleType, String) -> Unit,
    onDeleteVehicle: (SavedVehicleEntity) -> Unit,
    onAddAddress: (String, String, String) -> Unit,
    onDeleteAddress: (SavedAddressEntity) -> Unit,
    onOpenBookingsTab: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    onOpenWorkerPortal: (WorkerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = AppLanguage.fromCode(profile.languageCode)
    var showLoginDialog by remember { mutableStateOf(false) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showWorkerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Header Profile Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(TealDeep, TealPrimary)),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .statusBarsPadding()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Customer Profile",
                            tint = PureWhite,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profile.isLoggedIn && profile.name.isNotBlank()) profile.name else "PMS Vijayawada Guest",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        Text(
                            text = if (profile.isLoggedIn && profile.phone.isNotBlank()) "+91 ${profile.phone}" else "Sign in with mobile number to save details",
                            style = MaterialTheme.typography.bodySmall,
                            color = AquaLight
                        )
                    }
                    if (profile.isLoggedIn) {
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier.testTag("profile_logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                tint = PureWhite
                            )
                        }
                    } else {
                        Button(
                            onClick = { showLoginDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("profile_login_button")
                        ) {
                            Text("Login", color = TealDeep, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Stats Row
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileMetricCard(
                    title = "My Bookings",
                    value = bookings.size.toString(),
                    onClick = onOpenBookingsTab,
                    modifier = Modifier.weight(1f)
                )
                ProfileMetricCard(
                    title = "My Vehicles",
                    value = savedVehicles.size.toString(),
                    onClick = { showAddVehicleDialog = true },
                    modifier = Modifier.weight(1f)
                )
                ProfileMetricCard(
                    title = "Language",
                    value = if (lang == AppLanguage.TELUGU) "తెలుగు" else "English",
                    onClick = onToggleLanguage,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // My Vehicles Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            ProfileSectionCard(
                title = "My Vehicles",
                actionLabel = "Add",
                onAction = { showAddVehicleDialog = true }
            ) {
                if (savedVehicles.isEmpty()) {
                    Text(
                        text = "Save your car or bike registration numbers for 1-tap booking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    savedVehicles.forEachIndexed { idx, vehicle ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vehicle.label, style = MaterialTheme.typography.titleSmall, color = TealDeep)
                                Text(
                                    text = "${vehicle.vehicleType} • ${vehicle.registrationNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteVehicle(vehicle) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove vehicle", tint = CoralError)
                            }
                        }
                    }
                }
            }
        }

        // Saved Vijayawada Addresses Section
        item {
            Spacer(modifier = Modifier.height(12.dp))
            ProfileSectionCard(
                title = "Saved Vijayawada Addresses",
                actionLabel = "Add",
                onAction = { showAddAddressDialog = true }
            ) {
                if (savedAddresses.isEmpty()) {
                    Text(
                        text = "Add your Home or Office doorstep address in Vijayawada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    savedAddresses.forEachIndexed { idx, addr ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${addr.label} • ${addr.areaName}", style = MaterialTheme.typography.titleSmall, color = TealDeep)
                                Text(
                                    text = addr.fullAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteAddress(addr) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove address", tint = CoralError)
                            }
                        }
                    }
                }
            }
        }

        // Payment History Section
        item {
            Spacer(modifier = Modifier.height(12.dp))
            ProfileSectionCard(title = "Payment History") {
                if (bookings.isEmpty()) {
                    Text(
                        text = "No payment records yet. Your wash invoices and payment statuses appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    bookings.take(5).forEachIndexed { idx, b ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${b.serviceName} (${b.bookingCode})", style = MaterialTheme.typography.titleSmall, color = TealDeep)
                                Text(
                                    text = "${PaymentMethod.fromName(b.paymentMethod).label} • ${b.bookingDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${b.totalPriceInr}", style = MaterialTheme.typography.titleSmall, color = TealPrimary)
                                PaymentStatusBadge(PaymentStatus.fromName(b.paymentStatus), lang)
                            }
                        }
                    }
                }
            }
        }

        // Help & Support
        item {
            Spacer(modifier = Modifier.height(12.dp))
            ProfileSectionCard(title = "Help, Language & Support") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { ExternalIntents.openWhatsAppSupport(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                    OutlinedButton(
                        onClick = { ExternalIntents.dialPhone(context, "+919848012345") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Desk")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (lang == AppLanguage.ENGLISH) "Switch App Language to తెలుగు (Telugu)" else "Switch App Language to English")
                }
            }
        }

        // Role-Based Staff Portals (Admin & Worker)
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AquaSurfaceTint),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PMS Operations Portals",
                        style = MaterialTheme.typography.titleMedium,
                        color = TealDeep,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Switch securely to Admin or Washing Specialist dashboard",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showAdminDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealDeep),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_admin_portal_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Admin Panel")
                        }
                        OutlinedButton(
                            onClick = { showWorkerDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, TealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_worker_portal_button")
                        ) {
                            Icon(Icons.Default.Engineering, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Worker App", color = TealDeep)
                        }
                    }
                }
            }
        }
    }

    if (showLoginDialog) {
        CustomerMobileLoginDialog(
            initialName = profile.name,
            initialPhone = profile.phone,
            onSuccess = { name, phone ->
                onLogin(name, phone)
                showLoginDialog = false
            },
            onDismiss = { showLoginDialog = false }
        )
    }

    if (showAddVehicleDialog) {
        AddVehicleDialog(
            onAdd = { label, type, reg ->
                onAddVehicle(label, type, reg)
                showAddVehicleDialog = false
            },
            onDismiss = { showAddVehicleDialog = false }
        )
    }

    if (showAddAddressDialog) {
        AddAddressDialog(
            areas = areas.filter { it.isActive },
            onAdd = { label, area, full ->
                onAddAddress(label, area, full)
                showAddAddressDialog = false
            },
            onDismiss = { showAddAddressDialog = false }
        )
    }

    if (showAdminDialog) {
        AdminPinDialog(
            onSuccess = {
                showAdminDialog = false
                onOpenAdminPortal()
            },
            onDismiss = { showAdminDialog = false }
        )
    }

    if (showWorkerDialog) {
        WorkerLoginDialog(
            workers = workers,
            onWorkerSelected = { worker ->
                showWorkerDialog = false
                onOpenWorkerPortal(worker)
            },
            onDismiss = { showWorkerDialog = false }
        )
    }
}

@Composable
private fun ProfileMetricCard(
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = TealPrimary, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TealDeep, fontWeight = FontWeight.Bold)
                if (actionLabel != null && onAction != null) {
                    TextButton(onClick = onAction) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(actionLabel)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun CustomerMobileLoginDialog(
    initialName: String,
    initialPhone: String,
    onSuccess: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Customer Sign In", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Save your Vijayawada customer profile on this device for faster doorstep booking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10); error = null },
                    label = { Text("10-Digit Mobile Number") },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = CoralError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        name.trim().length < 2 -> error = "Please enter your name."
                        phone.length != 10 -> error = "Enter a valid 10-digit mobile number."
                        else -> onSuccess(name, phone)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("Save & Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddVehicleDialog(
    onAdd: (String, VehicleType, String) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(VehicleType.SEDAN) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Add Vehicle", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Vehicle Name (e.g., Hyundai Creta)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Type: ${selectedType.label}")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        VehicleType.entries.forEach { vt ->
                            DropdownMenuItem(
                                text = { Text(vt.label) },
                                onClick = {
                                    selectedType = vt
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = regNo,
                    onValueChange = { regNo = it.uppercase().take(15) },
                    label = { Text("Registration No (e.g., AP 16 AB 1234)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (label.isNotBlank() && regNo.trim().length >= 5) {
                        onAdd(label, selectedType, regNo)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("Save Vehicle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddAddressDialog(
    areas: List<ServiceAreaEntity>,
    onAdd: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf("Home") }
    var selectedArea by remember(areas) { mutableStateOf(areas.firstOrNull()?.name ?: "Patamata") }
    var fullAddress by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Save Vijayawada Address", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (Home / Office)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Vijayawada Area: $selectedArea")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        areas.forEach { area ->
                            DropdownMenuItem(
                                text = { Text(area.name) },
                                onClick = {
                                    selectedArea = area.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = fullAddress,
                    onValueChange = { fullAddress = it },
                    label = { Text("Complete Doorstep Address") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (label.isNotBlank() && fullAddress.trim().length >= 6) {
                        onAdd(label, selectedArea, fullAddress)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("Save Address")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
