package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppNotificationEntity
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.CustomerProfileEntity
import com.example.data.PromoOfferEntity
import com.example.data.ServiceAreaEntity
import com.example.data.WashServiceEntity
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.PmsLogoBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.VijayawadaAreaPickerSheet
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaAccent
import com.example.ui.theme.AquaLight
import com.example.ui.theme.AquaSurfaceTint
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealMedium
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealVivid
import com.example.util.AppStrings
import com.example.util.ExternalIntents

@Composable
fun CustomerHomeScreen(
    profile: CustomerProfileEntity,
    services: List<WashServiceEntity>,
    areas: List<ServiceAreaEntity>,
    offers: List<PromoOfferEntity>,
    bookings: List<BookingEntity>,
    notifications: List<AppNotificationEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectArea: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onBookService: (WashServiceEntity) -> Unit,
    onApplyOfferAndBook: (PromoOfferEntity) -> Unit,
    onOpenBookingsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = AppLanguage.fromCode(profile.languageCode)
    var showAreaPicker by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("ALL") }

    val availableServices = remember(services, searchQuery, selectedCategory) {
        services.filter { service ->
            service.isAvailable &&
                (selectedCategory == "ALL" || service.category.equals(selectedCategory, ignoreCase = true)) &&
                (searchQuery.isBlank() ||
                    service.nameEn.contains(searchQuery, ignoreCase = true) ||
                    service.nameTe.contains(searchQuery, ignoreCase = true) ||
                    service.subtitleEn.contains(searchQuery, ignoreCase = true))
        }
    }

    val upcomingBookings = remember(bookings) {
        bookings.filter {
            val st = BookingStatus.fromName(it.bookingStatus)
            st != BookingStatus.WASHING_COMPLETED && st != BookingStatus.CANCELLED
        }
    }
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val activeOffers = remember(offers) { offers.filter { it.isActive } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Premium Teal Top Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(TealDeep, TealPrimary, TealMedium)
                        ),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Column {
                    // Brand row + Location + Language + Notification
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PmsLogoBadge(size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showAreaPicker = true }
                                .padding(vertical = 2.dp)
                                .testTag("location_selector_button")
                        ) {
                            Text(
                                text = "PMS Car Wash",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Service location",
                                    tint = AquaLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${profile.selectedArea}, Vijayawada",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AquaLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Change Vijayawada area",
                                    tint = AquaLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Language Toggle EN / తెలుగు
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onToggleLanguage)
                                .testTag("language_toggle_button"),
                            color = PureWhite.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = "Switch language",
                                    tint = PureWhite,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (lang == AppLanguage.ENGLISH) "తెలుగు" else "EN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = {
                                onMarkNotificationsRead()
                                showNotifications = true
                            },
                            modifier = Modifier.testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = AmberGold) {
                                            Text(unreadCount.toString(), color = TealDeep)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = PureWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Welcome message
                    Text(
                        text = AppStrings.welcomeTitle(lang, profile.name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Text(
                        text = AppStrings.welcomeSubtitle(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = AppStrings.searchHint(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search services",
                                tint = TealPrimary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = AquaAccent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                }
            }
        }

        // 2. Hero Promotional Banner
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(178.dp)
                    .clickable {
                        val heroOffer = activeOffers.firstOrNull()
                        if (heroOffer != null) {
                            onApplyOfferAndBook(heroOffer)
                        } else {
                            services.firstOrNull { it.isAvailable }?.let(onBookService)
                        }
                    }
                    .testTag("hero_promo_banner"),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_carwash_1797056525024),
                        contentDescription = "Doorstep car wash in Vijayawada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        TealDeep.copy(alpha = 0.92f),
                                        TealPrimary.copy(alpha = 0.72f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = AmberGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "VIJAYAWADA DOORSTEP SPECIAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealDeep,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Showroom Shine\nAt Your Home",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Starts ₹99 • Use code PMSFIRST for ₹50 OFF",
                                style = MaterialTheme.typography.bodySmall,
                                color = AquaLight,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 3. Upcoming Bookings (if any)
        if (upcomingBookings.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.upcomingBookings(lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = TealDeep
                    )
                    TextButton(onClick = onOpenBookingsTab) {
                        Text("View All", color = TealPrimary)
                    }
                }
                val latest = upcomingBookings.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenBookingsTab)
                        .testTag("home_upcoming_booking_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AquaSurfaceTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = TealPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = latest.serviceName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TealDeep
                                )
                                StatusPill(BookingStatus.fromName(latest.bookingStatus), lang)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${latest.bookingDate} • ${latest.timeSlot} • ${latest.areaName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "ID: ${latest.bookingCode} • ${latest.vehicleRegNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Track booking",
                            tint = TealPrimary
                        )
                    }
                }
            }
        }

        // 4. Offers & Promotions Strip
        if (activeOffers.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = AppStrings.offersTitle(lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = TealDeep,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(activeOffers, key = { it.id }) { offer ->
                        Surface(
                            modifier = Modifier
                                .width(268.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onApplyOfferAndBook(offer) }
                                .testTag("offer_card_${offer.code}"),
                            shape = RoundedCornerShape(18.dp),
                            color = TealPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(TealDeep, TealMedium)
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = PureWhite.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = offer.badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AquaLight,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocalOffer,
                                            contentDescription = null,
                                            tint = AmberGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = offer.code,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberGold,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = offer.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.86f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Services Section Header + Filter Chips
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.popularServices(lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = TealDeep
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "All", "CAR" to "Cars", "BIKE" to "Bikes").forEach { (key, label) ->
                        val selected = selectedCategory == key
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedCategory = key }
                                .testTag("category_chip_${key.lowercase()}"),
                            color = if (selected) TealPrimary else PureWhite,
                            border = BorderStroke(1.dp, if (selected) TealPrimary else MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) PureWhite else TealDeep,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // 6. Teal-Themed Service Cards
        if (availableServices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No matching services found",
                            style = MaterialTheme.typography.titleMedium,
                            color = TealDeep
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try clearing your search filter to see all Vijayawada doorstep wash services.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(availableServices, key = { it.id }) { service ->
                TealServiceCard(
                    service = service,
                    language = lang,
                    onBookClick = { onBookService(service) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }

        // 7. Vijayawada Trust & WhatsApp Support Footer Card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AquaSurfaceTint),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(EmeraldSuccess),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp Support",
                            tint = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Need Help? Chat on WhatsApp",
                            style = MaterialTheme.typography.titleMedium,
                            color = TealDeep
                        )
                        Text(
                            text = "${AppStrings.vijayawadaOnlyBadge(lang)} • 7 AM – 8 PM",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { ExternalIntents.openWhatsAppSupport(context) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier.testTag("home_whatsapp_support_button")
                    ) {
                        Text("Chat")
                    }
                }
            }
        }
    }

    if (showAreaPicker) {
        VijayawadaAreaPickerSheet(
            areas = areas,
            selectedArea = profile.selectedArea,
            onSelectArea = onSelectArea,
            onDismiss = { showAreaPicker = false }
        )
    }

    if (showNotifications) {
        NotificationsBottomSheet(
            notifications = notifications,
            onDismiss = { showNotifications = false }
        )
    }
}

@Composable
private fun TealServiceCard(
    service: WashServiceEntity,
    language: AppLanguage,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onBookClick)
            .testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.14f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            ) {
                Image(
                    painter = painterResource(id = ExternalIntents.serviceImageRes(service.imageKey)),
                    contentDescription = service.nameEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    TealDeep.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                // Top pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = TealPrimary.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${service.durationMins} mins • Doorstep",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = PureWhite.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "4.9",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                // Service title overlaid nicely at bottom of photo
                Text(
                    text = service.displayName(language),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // Teal-accented bottom details strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AquaSurfaceTint.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = service.displaySubtitle(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${AppStrings.startingAt(language)} ",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealMedium
                        )
                        Text(
                            text = "₹${service.priceInr}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TealDeep,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("book_service_btn_${service.id}")
                ) {
                    Text(
                        text = AppStrings.bookNow(language),
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }
        }
    }
}
