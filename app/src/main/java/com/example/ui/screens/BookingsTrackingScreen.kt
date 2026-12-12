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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.ui.components.InvoiceDialog
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaLight
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.util.ExternalIntents

@Composable
fun BookingsTrackingScreen(
    bookings: List<BookingEntity>,
    language: AppLanguage,
    onCancelBooking: (BookingEntity) -> Unit,
    onSubmitReview: (BookingEntity, Int, String) -> Unit,
    onBookNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Upcoming, 1 = History
    var invoiceBooking by remember { mutableStateOf<BookingEntity?>(null) }
    var cancelBookingTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var reviewBookingTarget by remember { mutableStateOf<BookingEntity?>(null) }

    val upcoming = remember(bookings) {
        bookings.filter {
            val st = BookingStatus.fromName(it.bookingStatus)
            st != BookingStatus.WASHING_COMPLETED && st != BookingStatus.CANCELLED
        }
    }
    val history = remember(bookings) {
        bookings.filter {
            val st = BookingStatus.fromName(it.bookingStatus)
            st == BookingStatus.WASHING_COMPLETED || st == BookingStatus.CANCELLED
        }
    }
    val displayed = if (selectedTab == 0) upcoming else history

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Teal Header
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
                    text = "My Bookings & Tracking",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Track doorstep wash progress live in Vijayawada",
                    style = MaterialTheme.typography.bodySmall,
                    color = AquaLight
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite.copy(alpha = 0.16f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Upcoming (${upcoming.size})", "History (${history.size})").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = idx }
                                .testTag("bookings_tab_$idx"),
                            color = if (active) PureWhite else PureWhite.copy(alpha = 0f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) TealDeep else PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        if (displayed.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(AquaSurfaceTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (selectedTab == 0) "No Upcoming Washes" else "No Past Bookings Yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = TealDeep
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Schedule a doorstep car or bike wash anywhere in Vijayawada in under 1 minute.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onBookNowClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier.testTag("empty_bookings_cta")
                    ) {
                        Text("Book a Wash Now")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(displayed, key = { it.id }) { booking ->
                    val status = BookingStatus.fromName(booking.bookingStatus)
                    val paymentMethod = PaymentMethod.fromName(booking.paymentMethod)
                    val paymentStatus = PaymentStatus.fromName(booking.paymentStatus)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_tracking_card_${booking.bookingCode}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.14f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = booking.serviceName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TealDeep
                                    )
                                    Text(
                                        text = "${booking.bookingCode} • ${booking.vehicleRegNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TealPrimary
                                    )
                                }
                                StatusPill(status, language)
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${booking.bookingDate} at ${booking.timeSlot}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${booking.doorstepAddress}, ${booking.areaName}, Vijayawada",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "₹${booking.totalPriceInr} • ${paymentMethod.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TealDeep
                                )
                                PaymentStatusBadge(paymentStatus, language)
                            }

                            // 5-Step Live Status Stepper (for non-cancelled bookings)
                            if (status != BookingStatus.CANCELLED) {
                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))
                                BookingProgressStepper(currentStatus = status, language = language)
                            }

                            // Assigned Worker Info
                            if (booking.assignedWorkerName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    color = AquaSurfaceTint,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(TealPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = PureWhite)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Assigned Specialist: ${booking.assignedWorkerName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TealDeep
                                            )
                                            Text(
                                                text = "+91 ${booking.assignedWorkerPhone}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { ExternalIntents.dialPhone(context, booking.assignedWorkerPhone) }
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "Call worker", tint = TealPrimary)
                                        }
                                    }
                                }
                            }

                            // Existing customer review display
                            if (booking.rating > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    repeat(booking.rating) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = AmberGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = booking.reviewComment.ifBlank { "Rated ${booking.rating}/5" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TealDeep
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { invoiceBooking = booking },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Invoice")
                                }

                                if (status == BookingStatus.BOOKING_CONFIRMED || status == BookingStatus.WORKER_ASSIGNED) {
                                    OutlinedButton(
                                        onClick = { cancelBookingTarget = booking },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, CoralError),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = CoralError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Cancel", color = CoralError)
                                    }
                                }

                                if (status == BookingStatus.WASHING_COMPLETED && booking.rating == 0) {
                                    Button(
                                        onClick = { reviewBookingTarget = booking },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Rate Wash")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    invoiceBooking?.let { booking ->
        InvoiceDialog(booking = booking, onDismiss = { invoiceBooking = null })
    }

    cancelBookingTarget?.let { booking ->
        AlertDialog(
            onDismissRequest = { cancelBookingTarget = null },
            containerColor = PureWhite,
            title = { Text("Cancel Booking?", color = TealDeep) },
            text = {
                Text("Are you sure you want to cancel ${booking.serviceName} (${booking.bookingCode})?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(booking)
                        cancelBookingTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError)
                ) {
                    Text("Yes, Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelBookingTarget = null }) { Text("Keep Booking") }
            }
        )
    }

    reviewBookingTarget?.let { booking ->
        ReviewDialog(
            booking = booking,
            onSubmit = { stars, comment ->
                onSubmitReview(booking, stars, comment)
                reviewBookingTarget = null
            },
            onDismiss = { reviewBookingTarget = null }
        )
    }
}

@Composable
private fun BookingProgressStepper(
    currentStatus: BookingStatus,
    language: AppLanguage
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BookingStatus.activeTimeline.forEach { step ->
            val reached = currentStatus.stepIndex >= step.stepIndex
            val isCurrent = currentStatus == step
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                reached -> EmeraldSuccess
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (reached) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = step.label(language),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isCurrent) FontWeight.ExtraBold else if (reached) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (reached) TealDeep else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReviewDialog(
    booking: BookingEntity,
    onSubmit: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Rate Your Doorstep Wash", color = TealDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${booking.serviceName} (${booking.bookingCode})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    for (i in 1..5) {
                        IconButton(onClick = { stars = i }) {
                            Icon(
                                imageVector = if (i <= stars) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$i stars",
                                tint = AmberGold,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Share feedback (Optional)") },
                    placeholder = { Text("Great foam wash and punctual technician!") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(stars, comment) },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
