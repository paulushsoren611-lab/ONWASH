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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.WorkerEntity
import com.example.ui.components.StatusPill
import com.example.ui.theme.AquaLight
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.util.ExternalIntents

@Composable
fun WorkerDashboardScreen(
    worker: WorkerEntity,
    bookings: List<BookingEntity>,
    onAcceptJob: (BookingEntity) -> Unit,
    onUpdateStatus: (BookingEntity, BookingStatus) -> Unit,
    onLogoutWorker: () -> Unit
) {
    BackHandler { onLogoutWorker() }

    val context = LocalContext.current
    val assignedJobs = remember(bookings, worker.id) {
        bookings.filter {
            it.assignedWorkerId == worker.id &&
                BookingStatus.fromName(it.bookingStatus) != BookingStatus.CANCELLED
        }
    }
    val openJobs = remember(bookings) {
        bookings.filter {
            it.assignedWorkerId == null &&
                BookingStatus.fromName(it.bookingStatus) == BookingStatus.BOOKING_CONFIRMED
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Worker Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(TealDeep, TealPrimary)),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Worker Dashboard",
                        style = MaterialTheme.typography.labelMedium,
                        color = AquaLight
                    )
                    Text(
                        text = worker.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Text(
                        text = "${worker.areaSpecialty} • ★ ${worker.rating}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onLogoutWorker)
                        .testTag("worker_logout_button"),
                    color = PureWhite.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = PureWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exit", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "My Assigned Jobs (${assignedJobs.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TealDeep
                )
            }

            if (assignedJobs.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite)
                    ) {
                        Text(
                            text = "No jobs assigned to you yet. Accept an open Vijayawada booking below or wait for Admin assignment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(assignedJobs, key = { "assigned_${it.id}" }) { job ->
                    WorkerJobCard(
                        booking = job,
                        isOpenJob = false,
                        onCallCustomer = { ExternalIntents.dialPhone(context, job.customerPhone) },
                        onNavigateMap = { ExternalIntents.openGoogleMapsLocation(context, job.areaName, job.doorstepAddress) },
                        onAcceptJob = { onAcceptJob(job) },
                        onAdvanceStatus = { next -> onUpdateStatus(job, next) }
                    )
                }
            }

            if (openJobs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Open Vijayawada Bookings (${openJobs.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = TealDeep
                    )
                }
                items(openJobs, key = { "open_${it.id}" }) { job ->
                    WorkerJobCard(
                        booking = job,
                        isOpenJob = true,
                        onCallCustomer = { ExternalIntents.dialPhone(context, job.customerPhone) },
                        onNavigateMap = { ExternalIntents.openGoogleMapsLocation(context, job.areaName, job.doorstepAddress) },
                        onAcceptJob = { onAcceptJob(job) },
                        onAdvanceStatus = { next -> onUpdateStatus(job, next) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkerJobCard(
    booking: BookingEntity,
    isOpenJob: Boolean,
    onCallCustomer: () -> Unit,
    onNavigateMap: () -> Unit,
    onAcceptJob: () -> Unit,
    onAdvanceStatus: (BookingStatus) -> Unit
) {
    val status = BookingStatus.fromName(booking.bookingStatus)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.serviceName, style = MaterialTheme.typography.titleMedium, color = TealDeep)
                    Text("${booking.bookingCode} • ₹${booking.totalPriceInr}", style = MaterialTheme.typography.labelMedium, color = TealPrimary)
                }
                StatusPill(status, AppLanguage.ENGLISH)
            }

            Surface(color = AquaSurfaceTint, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Customer: ${booking.customerName} (+91 ${booking.customerPhone})",
                        style = MaterialTheme.typography.titleSmall,
                        color = TealDeep
                    )
                    Text(
                        text = "Address: ${booking.doorstepAddress}, ${booking.areaName}, Vijayawada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Vehicle: ${booking.vehicleType} • ${booking.vehicleRegNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TealPrimary
                    )
                    Text(
                        text = "Schedule: ${booking.bookingDate} at ${booking.timeSlot}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    if (booking.specialInstructions.isNotBlank()) {
                        Text(
                            text = "Note: ${booking.specialInstructions}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealDeep
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCallCustomer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call")
                }
                OutlinedButton(
                    onClick = onNavigateMap,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Maps")
                }
            }

            HorizontalDivider()

            if (isOpenJob) {
                Button(
                    onClick = onAcceptJob,
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Accept Job")
                }
            } else {
                when (status) {
                    BookingStatus.BOOKING_CONFIRMED, BookingStatus.WORKER_ASSIGNED -> {
                        Button(
                            onClick = { onAdvanceStatus(BookingStatus.WORKER_ON_THE_WAY) },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark On The Way")
                        }
                    }
                    BookingStatus.WORKER_ON_THE_WAY -> {
                        Button(
                            onClick = { onAdvanceStatus(BookingStatus.WASHING_STARTED) },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Washing")
                        }
                    }
                    BookingStatus.WASHING_STARTED -> {
                        Button(
                            onClick = { onAdvanceStatus(BookingStatus.WASHING_COMPLETED) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark Washing Completed")
                        }
                    }
                    BookingStatus.WASHING_COMPLETED -> {
                        Text(
                            text = "✓ Wash completed successfully",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldSuccess
                        )
                    }
                    BookingStatus.CANCELLED -> Unit
                }
            }
        }
    }
}
