package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppNotificationEntity
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.ServiceAreaEntity
import com.example.data.WorkerEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PmsLogoBadge(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(14.dp),
        color = TealPrimary,
        shadowElevation = 2.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_pms_logo_1797056528491),
            contentDescription = "PMS Car Wash Vijayawada logo",
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun StatusPill(
    status: BookingStatus,
    language: AppLanguage = AppLanguage.ENGLISH,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        BookingStatus.WASHING_COMPLETED -> EmeraldContainer to EmeraldSuccess
        BookingStatus.CANCELLED -> CoralContainer to CoralError
        BookingStatus.WASHING_STARTED, BookingStatus.WORKER_ON_THE_WAY -> AmberContainer to Color(0xFFB45309)
        else -> MaterialTheme.colorScheme.primaryContainer to TealDeep
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status.label(language),
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PaymentStatusBadge(
    paymentStatus: PaymentStatus,
    language: AppLanguage = AppLanguage.ENGLISH
) {
    val (bg, fg) = when (paymentStatus) {
        PaymentStatus.COLLECTED_AT_DOORSTEP -> EmeraldContainer to EmeraldSuccess
        PaymentStatus.CANCELLED -> CoralContainer to CoralError
        PaymentStatus.AWAITING_PROVIDER_CONFIRMATION -> AmberContainer to Color(0xFFB45309)
        PaymentStatus.PAY_ON_SERVICE -> MaterialTheme.colorScheme.primaryContainer to TealDeep
    }
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = paymentStatus.label(language),
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VijayawadaAreaPickerSheet(
    areas: List<ServiceAreaEntity>,
    selectedArea: String,
    onSelectArea: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val activeAreas = areas.filter { it.isActive }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vijayawada Service Areas",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TealDeep
                    )
                    Text(
                        text = "Doorstep car & bike wash exclusively within Vijayawada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close area selector")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(360.dp)
            ) {
                items(activeAreas, key = { it.id }) { area ->
                    val isSelected = area.name.equals(selectedArea, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectArea(area.name)
                                onDismiss()
                            }
                            .testTag("area_option_${area.name.lowercase().replace(" ", "_")}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) TealPrimary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = area.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) TealDeep else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Vijayawada, Andhra Pradesh",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected area",
                                    tint = TealPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    notifications: List<AppNotificationEntity>,
    onDismiss: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = TealPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Booking Updates & Reminders",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TealDeep
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close notifications")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No booking notifications yet. Book a doorstep wash to get live alerts here!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (notif.isRead) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TealDeep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatter.format(Date(notif.createdAtMillis)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceDialog(
    booking: BookingEntity,
    onDismiss: () -> Unit
) {
    val paymentMethod = PaymentMethod.fromName(booking.paymentMethod)
    val paymentStatus = PaymentStatus.fromName(booking.paymentStatus)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = TealPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "PMS Car Wash Invoice",
                        style = MaterialTheme.typography.titleLarge,
                        color = TealDeep
                    )
                    Text(
                        text = booking.bookingCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = TealPrimary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PMS Car Wash Vijayawada • Doorstep Care",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()
                InvoiceRow("Customer", booking.customerName)
                InvoiceRow("Mobile", "+91 ${booking.customerPhone}")
                InvoiceRow("Service", booking.serviceName)
                InvoiceRow("Vehicle", "${booking.vehicleType} • ${booking.vehicleRegNumber}")
                InvoiceRow("Location", "${booking.areaName}, Vijayawada")
                InvoiceRow("Address", booking.doorstepAddress)
                InvoiceRow("Schedule", "${booking.bookingDate} • ${booking.timeSlot}")
                HorizontalDivider()
                InvoiceRow("Service Charge", "₹${booking.basePriceInr}")
                if (booking.discountInr > 0) {
                    InvoiceRow("Discount (${booking.couponCode})", "- ₹${booking.discountInr}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Payable", style = MaterialTheme.typography.titleMedium, color = TealDeep)
                    Text("₹${booking.totalPriceInr}", style = MaterialTheme.typography.titleLarge, color = TealPrimary)
                }
                HorizontalDivider()
                InvoiceRow("Payment Method", paymentMethod.label)
                InvoiceRow("Payment Status", paymentStatus.labelEn)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("Close Invoice")
            }
        }
    )
}

@Composable
private fun InvoiceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
fun AdminPinDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = TealPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Admin Portal Access", color = TealDeep)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter the PMS Admin PIN to open the Vijayawada Operations Dashboard. (Default PIN: 1234)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it.filter { ch -> ch.isDigit() }.take(4)
                        error = false
                    },
                    label = { Text("4-Digit Admin PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = error,
                    supportingText = if (error) {
                        { Text("Invalid PIN. Use 1234.") }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin == "1234") {
                        onSuccess()
                    } else {
                        error = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier.testTag("admin_pin_submit")
            ) {
                Text("Unlock Admin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WorkerLoginDialog(
    workers: List<WorkerEntity>,
    onWorkerSelected: (WorkerEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedWorker by remember(workers) { mutableStateOf(workers.firstOrNull()) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Worker Portal Login", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select your technician profile and enter Worker PIN (Default PIN: 1111).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                workers.forEach { worker ->
                    val isSelected = selectedWorker?.id == worker.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedWorker = worker },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (isSelected) TealPrimary else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(TealPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = worker.name.take(1).uppercase(),
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(worker.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    worker.areaSpecialty,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it.filter { ch -> ch.isDigit() }.take(4)
                        error = false
                    },
                    label = { Text("Worker PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = error,
                    supportingText = if (error) {
                        { Text("Invalid Worker PIN. Use 1111.") }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_pin_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val worker = selectedWorker
                    if (pin == "1111" && worker != null) {
                        onWorkerSelected(worker)
                    } else {
                        error = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier.testTag("worker_login_submit")
            ) {
                Text("Login as Worker")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
