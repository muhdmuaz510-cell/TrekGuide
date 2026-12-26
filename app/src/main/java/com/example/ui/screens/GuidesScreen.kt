package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BookingEntity
import com.example.data.GuideEntity
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.concurrent.TimeUnit

internal fun openGuideWhatsApp(
    context: android.content.Context,
    guide: GuideEntity,
    trailHint: String? = null,
    customMessage: String? = null
) {
    val digits = guide.phone.filter { it.isDigit() }
    val trailPart = if (!trailHint.isNullOrBlank()) " regarding $trailHint" else ""
    val body = customMessage ?: "Hi ${guide.name}, I found you on TrekGuide and would like to ask about guided hikes$trailPart."
    val msg = Uri.encode(body)
    val uri = Uri.parse("https://wa.me/$digits?text=$msg")
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}

internal fun guidePhotoRes(guideId: String): Int? = when (guideId) {
    "g_fitri" -> R.drawable.guide_g_fitri
    "g_hafiz" -> R.drawable.guide_g_hafiz
    "g_aisyah" -> R.drawable.guide_g_aisyah
    "g_weiming" -> R.drawable.guide_g_weiming
    "g_kavitha" -> R.drawable.guide_g_kavitha
    "g_daniel" -> R.drawable.guide_g_daniel
    "g_rizky" -> R.drawable.guide_g_rizky
    "g_putri" -> R.drawable.guide_g_putri
    "g_hendra" -> R.drawable.guide_g_hendra
    "g_somchai" -> R.drawable.guide_g_somchai
    "g_nattaporn" -> R.drawable.guide_g_nattaporn
    "g_rachel" -> R.drawable.guide_g_rachel
    "g_minh" -> R.drawable.guide_g_minh
    "g_linh" -> R.drawable.guide_g_linh
    "g_marco" -> R.drawable.guide_g_marco
    "g_elena" -> R.drawable.guide_g_elena
    else -> null
}

@Composable
internal fun GuidePortrait(guide: GuideEntity, sizeDp: Dp = 56.dp) {
    val photoRes = guidePhotoRes(guide.id)
    if (photoRes != null) {
        val previewPainter = if (LocalInspectionMode.current) painterResource(photoRes) else null
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(CircleShape)
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        ) {
            AvatarCircle(initials = guide.initials, bgColor = guideToneColor(guide.avatarTone), sizeDp = sizeDp.value.toInt())
            AsyncImage(
                model = photoRes,
                contentDescription = "${guide.name} portrait",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        AvatarCircle(initials = guide.initials, bgColor = guideToneColor(guide.avatarTone), sizeDp = sizeDp.value.toInt())
    }
}

@Composable
fun GuidesScreen(
    guides: List<GuideEntity>,
    bookings: List<BookingEntity>,
    trails: List<TrailEntity>,
    onBack: () -> Unit,
    onToggleFavorite: (GuideEntity) -> Unit,
    onBookGuide: (GuideEntity, String, Long, Int, String) -> Unit,
    onUpdateBookingStatus: (BookingEntity, String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Browse Guides, 1 = My Bookings
    var query by remember { mutableStateOf("") }
    var countryFilter by remember { mutableStateOf("All Countries") }
    var locationFilter by remember { mutableStateOf("All") }
    var specFilter by remember { mutableStateOf("All") }
    var maxPrice by remember { mutableFloatStateOf(400f) }
    var bookingGuide by remember { mutableStateOf<GuideEntity?>(null) }

    val countries = remember { StaticCatalogs.countries }
    val guidesInCountry = remember(guides, countryFilter) {
        if (countryFilter == "All Countries") guides
        else guides.filter { StaticCatalogs.countryForState(it.location) == countryFilter }
    }
    val locations = remember(guidesInCountry) { listOf("All") + guidesInCountry.map { it.location }.distinct() }
    val specs = remember(guides) { listOf("All") + guides.map { it.specialization }.distinct() }

    val filtered = remember(guidesInCountry, query, locationFilter, specFilter, maxPrice) {
        guidesInCountry.filter { g ->
            val q = query.trim().lowercase()
            val c = StaticCatalogs.countryForState(g.location)
            val mq = q.isEmpty() || g.name.lowercase().contains(q) || g.specialization.lowercase().contains(q) ||
                g.location.lowercase().contains(q) || c.lowercase().contains(q)
            val ml = locationFilter == "All" || g.location == locationFilter
            val ms = specFilter == "All" || g.specialization == specFilter
            val mp = g.pricePerDayRm <= maxPrice
            mq && ml && ms && mp
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Hiking Guides",
            subtitle = "Malaysia & Southeast Asia directory",
            onBack = onBack
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp)
            ) {
                listOf("Marketplace (${guides.size})", "My Bookings (${bookings.size})").forEachIndexed { idx, label ->
                    val active = tabIndex == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { tabIndex = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SimulationNoticeBanner(
                    text = "Sample Guide Listings: Fictional demonstration profiles across Malaysia & Southeast Asia."
                )
            }

            if (tabIndex == 0) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search guide name or specialty...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(countries) { c ->
                            val label = if (c == "All Countries") "All Countries" else "${StaticCatalogs.flagForCountry(c)} $c"
                            FilterChip(
                                selected = countryFilter == c,
                                onClick = {
                                    countryFilter = c
                                    locationFilter = "All"
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(locations) { loc ->
                            FilterChip(selected = locationFilter == loc, onClick = { locationFilter = loc }, label = { Text(loc) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(specs) { sp ->
                            FilterChip(selected = specFilter == sp, onClick = { specFilter = sp }, label = { Text(sp) })
                        }
                    }
                    Text("Max Price: RM${maxPrice.toInt()}/day", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(value = maxPrice, onValueChange = { maxPrice = it }, valueRange = 100f..400f)
                }

                items(filtered, key = { it.id }) { guide ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().testTag("guide_card_${guide.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GuidePortrait(guide = guide, sizeDp = 56.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    val gc = StaticCatalogs.countryForState(guide.location)
                                    val locDisplay = if (gc == guide.location) "${StaticCatalogs.flagForCountry(gc)} ${guide.location}" else "${StaticCatalogs.flagForCountry(gc)} ${guide.location}, $gc"
                                    Text(guide.name, style = MaterialTheme.typography.titleMedium)
                                    Text(guide.certification, style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                    Text("$locDisplay • ${guide.experienceYears} yrs exp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onToggleFavorite(guide) }) {
                                    Icon(
                                        if (guide.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favourite guide",
                                        tint = if (guide.isFavorite) Color(0xFFFF6B6B) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(guide.bio, style = MaterialTheme.typography.bodySmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RatingChip(guide.rating)
                                    Text("(${guide.reviewCount} reviews)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    "RM${guide.pricePerDayRm}/hiker",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text("Specialty: ${guide.specialization} • ${guide.languages}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            guide.phone,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = {
                                                val tel = guide.phone.filter { it.isDigit() || it == '+' }
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")))
                                                }
                                            },
                                            modifier = Modifier.testTag("call_guide_${guide.id}")
                                        ) {
                                            Text("Call")
                                        }
                                        FilledTonalButton(
                                            onClick = { openGuideWhatsApp(context, guide) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = Color(0xFFDCF8C6),
                                                contentColor = Color(0xFF075E54)
                                            ),
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("whatsapp_guide_${guide.id}")
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("WhatsApp", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                            Text(guide.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(
                                onClick = { bookingGuide = guide },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("book_guide_${guide.id}")
                            ) {
                                Text("Request Booking")
                            }
                        }
                    }
                }
            } else {
                if (bookings.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No bookings yet. Browse the marketplace to request a guide!")
                        }
                    }
                } else {
                    items(bookings, key = { it.id }) { booking ->
                        val (chipBg, chipFg) = when (booking.status) {
                            "Confirmed" -> NatureGreenContainer to ForestGreen
                            "Completed" -> LimeContainer to ForestGreenDeep
                            "Cancelled" -> SafetyRedContainer to SafetyRed
                            else -> WarningAmberContainer to WarningAmber
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(booking.trailName, style = MaterialTheme.typography.titleMedium)
                                    Surface(color = chipBg, shape = RoundedCornerShape(50)) {
                                        Text(
                                            booking.status,
                                            color = chipFg,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text("Guide: ${booking.guideName} • ${formatDate(booking.trekDateMillis)}", style = MaterialTheme.typography.bodySmall)
                                Text("${booking.participants} participants • Est. Total RM${booking.totalCostRm}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                if (booking.notes.isNotBlank()) {
                                    Text(booking.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (booking.status == "Pending" || booking.status == "Confirmed") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (booking.status == "Pending") {
                                            OutlinedButton(
                                                onClick = { onUpdateBookingStatus(booking, "Confirmed") },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Simulate Confirm") }
                                        }
                                        TextButton(
                                            onClick = { onUpdateBookingStatus(booking, "Cancelled") },
                                            colors = ButtonDefaults.textButtonColors(contentColor = SafetyRed)
                                        ) { Text("Cancel") }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }

    bookingGuide?.let { guide ->
        var selectedTrailName by remember { mutableStateOf(trails.firstOrNull()?.name ?: "Bukit Broga") }
        var participants by remember { mutableIntStateOf(2) }
        var daysAhead by remember { mutableFloatStateOf(7f) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { bookingGuide = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GuidePortrait(guide = guide, sizeDp = 48.dp)
                    Column {
                        Text("Book ${guide.name}", style = MaterialTheme.typography.titleMedium)
                        Text(guide.phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("RM${guide.pricePerDayRm}/hiker • Sample listing", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(trails.take(5)) { t ->
                            FilterChip(
                                selected = selectedTrailName == t.name,
                                onClick = { selectedTrailName = t.name },
                                label = { Text(t.name.substringBefore(" (")) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Participants", style = MaterialTheme.typography.labelLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (participants > 1) participants-- }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease participants")
                            }
                            Text("$participants", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { if (participants < 10) participants++ }) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase participants")
                            }
                        }
                    }
                    Text("Date: ${formatDate(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysAhead.toLong()))}", style = MaterialTheme.typography.labelMedium)
                    Slider(value = daysAhead, onValueChange = { daysAhead = it }, valueRange = 1f..60f)
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / Pace preference") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(color = LimeContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Estimated Total: RM${guide.pricePerDayRm * participants}",
                            style = MaterialTheme.typography.titleSmall,
                            color = ForestGreenDeep,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val dateMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysAhead.toLong())
                    onBookGuide(guide, selectedTrailName, dateMs, participants, notes)
                    bookingGuide = null
                    tabIndex = 1
                }) {
                    Text("Send Request")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { openGuideWhatsApp(context, guide, selectedTrailName) }
                    ) {
                        Text("WhatsApp", color = Color(0xFF075E54))
                    }
                    TextButton(onClick = { bookingGuide = null }) { Text("Cancel") }
                }
            }
        )
    }
}
