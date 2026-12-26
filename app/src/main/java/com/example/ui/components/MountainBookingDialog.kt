package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GuideEntity
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.ui.screens.GuidePortrait
import com.example.ui.screens.openGuideWhatsApp
import com.example.ui.theme.*
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private data class PartyMemberDraft(
    val fullName: String = "",
    val idNumber: String = "",
    val phone: String = ""
)

private data class CompletedMountainBooking(
    val guide: GuideEntity,
    val trailName: String,
    val trekDateMillis: Long,
    val leadName: String,
    val nationalityLabel: String,
    val idLabel: String,
    val idNumber: String,
    val age: Int,
    val phone: String,
    val emergencyPhone: String,
    val members: List<PartyMemberDraft>,
    val totalHikers: Int,
    val totalCostRm: Int,
    val whatsAppMessage: String
)

@Composable
fun MountainBookingDialog(
    trail: TrailEntity,
    guides: List<GuideEntity>,
    defaultHikerName: String,
    onDismiss: () -> Unit,
    onCompleteBooking: (guide: GuideEntity, trailName: String, dateMillis: Long, participants: Int, notes: String) -> Unit,
    onViewBookings: () -> Unit
) {
    val context = LocalContext.current
    val trailCountry = remember(trail.state) { StaticCatalogs.countryForState(trail.state) }
    val localGuides = remember(guides, trailCountry) {
        guides.filter { StaticCatalogs.countryForState(it.location) == trailCountry }
    }
    val otherGuides = remember(guides, trailCountry) {
        guides.filter { StaticCatalogs.countryForState(it.location) != trailCountry }
    }

    // 1 = Select Guide, 2 = Individual & Party Details, 3 = Complete
    var step by remember { mutableIntStateOf(1) }
    var selectedGuide by remember { mutableStateOf<GuideEntity?>(null) }

    // Section 2 lead hiker form state
    var fullName by remember(defaultHikerName) { mutableStateOf(defaultHikerName) }
    var isForeigner by remember { mutableStateOf(false) }
    var foreignCountry by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var emergencyPhone by remember { mutableStateOf("") }
    var daysAhead by remember { mutableFloatStateOf(7f) }
    var memberCount by remember { mutableIntStateOf(0) }
    var members by remember { mutableStateOf<List<PartyMemberDraft>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var completed by remember { mutableStateOf<CompletedMountainBooking?>(null) }

    fun setPartyCount(newCount: Int) {
        val clamped = newCount.coerceIn(0, 10)
        memberCount = clamped
        members = when {
            clamped > members.size -> members + List(clamped - members.size) { PartyMemberDraft() }
            clamped < members.size -> members.take(clamped)
            else -> members
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(step) { scrollState.scrollTo(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 580.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Book Mountain Guide",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${StaticCatalogs.flagForCountry(trailCountry)} ${trail.name} • Guide Required",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("mbk_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close booking")
                    }
                }

                // Stepper indicator
                BookingStepperBar(currentStep = step)

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (step) {
                        1 -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NatureGreenContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "Mountains require a licensed guide. Select an available guide below to continue to your hiker details.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreenDeep
                                    )
                                }
                            }

                            if (guides.isEmpty()) {
                                Text(
                                    "No guides are currently listed. Check back later.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 24.dp)
                                )
                            } else {
                                if (localGuides.isNotEmpty()) {
                                    Text(
                                        "${StaticCatalogs.flagForCountry(trailCountry)} Available in $trailCountry (${localGuides.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen
                                    )
                                    localGuides.forEach { guide ->
                                        GuidePickCard(
                                            guide = guide,
                                            onSelect = {
                                                selectedGuide = guide
                                                errorMsg = null
                                                step = 2
                                            }
                                        )
                                    }
                                }
                                if (otherGuides.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Other Regional Guides (${otherGuides.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    otherGuides.forEach { guide ->
                                        GuidePickCard(
                                            guide = guide,
                                            onSelect = {
                                                selectedGuide = guide
                                                errorMsg = null
                                                step = 2
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            val guide = selectedGuide
                            if (guide == null) {
                                step = 1
                            } else {
                                val totalHikers = 1 + memberCount
                                val totalCost = guide.pricePerDayRm * totalHikers
                                val trekDateMillis = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysAhead.roundToInt().toLong())
                                val idLabel = if (isForeigner) "Passport Number" else "IC Number (MyKad)"

                                // Selected guide summary strip
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = NatureGreenContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GuidePortrait(guide = guide, sizeDp = 44.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(guide.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "RM${guide.pricePerDayRm}/hiker • ${guide.phone}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ForestGreenDeep
                                            )
                                        }
                                        TextButton(
                                            onClick = { step = 1 },
                                            modifier = Modifier.testTag("mbk_change_guide_button")
                                        ) {
                                            Text("Change")
                                        }
                                    }
                                }

                                // Lead hiker section
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("Lead Hiker Details", style = MaterialTheme.typography.titleSmall)

                                        OutlinedTextField(
                                            value = fullName,
                                            onValueChange = { fullName = it; errorMsg = null },
                                            label = { Text("Full Name *") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("mbk_lead_name")
                                        )

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                "Nationality / Status *",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                FilterChip(
                                                    selected = !isForeigner,
                                                    onClick = { isForeigner = false; errorMsg = null },
                                                    label = { Text("Malaysian (Local)") },
                                                    modifier = Modifier.testTag("mbk_nat_local")
                                                )
                                                FilterChip(
                                                    selected = isForeigner,
                                                    onClick = { isForeigner = true; errorMsg = null },
                                                    label = { Text("Foreigner") },
                                                    modifier = Modifier.testTag("mbk_nat_foreign")
                                                )
                                            }
                                        }

                                        if (isForeigner) {
                                            OutlinedTextField(
                                                value = foreignCountry,
                                                onValueChange = { foreignCountry = it; errorMsg = null },
                                                label = { Text("Country / Nationality *") },
                                                placeholder = { Text("e.g. Singapore, Indonesia, UK") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth().testTag("mbk_foreign_country")
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = idNumber,
                                                onValueChange = { idNumber = it; errorMsg = null },
                                                label = { Text("$idLabel *") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1.6f).testTag("mbk_lead_id")
                                            )
                                            OutlinedTextField(
                                                value = ageText,
                                                onValueChange = { input ->
                                                    ageText = input.filter { it.isDigit() }.take(3)
                                                    errorMsg = null
                                                },
                                                label = { Text("Age *") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(0.8f).testTag("mbk_lead_age")
                                            )
                                        }

                                        OutlinedTextField(
                                            value = phone,
                                            onValueChange = { phone = it; errorMsg = null },
                                            label = { Text("Phone Number *") },
                                            placeholder = { Text("+60 12-345 6789") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            modifier = Modifier.fillMaxWidth().testTag("mbk_lead_phone")
                                        )

                                        OutlinedTextField(
                                            value = emergencyPhone,
                                            onValueChange = { emergencyPhone = it; errorMsg = null },
                                            label = { Text("Emergency Phone Number *") },
                                            placeholder = { Text("Next of kin / emergency contact") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            modifier = Modifier.fillMaxWidth().testTag("mbk_lead_emergency_phone")
                                        )

                                        Column {
                                            Text(
                                                "Trek Date: ${formatDate(trekDateMillis)} (+${daysAhead.roundToInt()} days)",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Slider(
                                                value = daysAhead,
                                                onValueChange = { daysAhead = it },
                                                valueRange = 1f..60f
                                            )
                                        }
                                    }
                                }

                                // Party Members Section
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Additional Party Members", style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    if (memberCount == 0) "Solo lead hiker (1 total)" else "Lead + $memberCount member${if (memberCount > 1) "s" else ""} ($totalHikers total)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { setPartyCount(memberCount - 1) },
                                                    enabled = memberCount > 0,
                                                    modifier = Modifier.testTag("mbk_member_dec")
                                                ) {
                                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Remove party member")
                                                }
                                                Text(
                                                    "$memberCount",
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                )
                                                IconButton(
                                                    onClick = { setPartyCount(memberCount + 1) },
                                                    enabled = memberCount < 10,
                                                    modifier = Modifier.testTag("mbk_member_inc")
                                                ) {
                                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Add party member")
                                                }
                                            }
                                        }

                                        members.forEachIndexed { idx, member ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        "Party Member #${idx + 1}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = ForestGreen
                                                    )
                                                    OutlinedTextField(
                                                        value = member.fullName,
                                                        onValueChange = { v ->
                                                            members = members.toMutableList().also { it[idx] = member.copy(fullName = v) }
                                                            errorMsg = null
                                                        },
                                                        label = { Text("Full Name *") },
                                                        singleLine = true,
                                                        modifier = Modifier.fillMaxWidth().testTag("mbk_member_name_$idx")
                                                    )
                                                    OutlinedTextField(
                                                        value = member.idNumber,
                                                        onValueChange = { v ->
                                                            members = members.toMutableList().also { it[idx] = member.copy(idNumber = v) }
                                                            errorMsg = null
                                                        },
                                                        label = { Text("IC / Passport Number *") },
                                                        singleLine = true,
                                                        modifier = Modifier.fillMaxWidth().testTag("mbk_member_id_$idx")
                                                    )
                                                    OutlinedTextField(
                                                        value = member.phone,
                                                        onValueChange = { v ->
                                                            members = members.toMutableList().also { it[idx] = member.copy(phone = v) }
                                                            errorMsg = null
                                                        },
                                                        label = { Text("Phone Number *") },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                        modifier = Modifier.fillMaxWidth().testTag("mbk_member_phone_$idx")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Total bar
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = LimeContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Estimated Total ($totalHikers hiker${if (totalHikers > 1) "s" else ""})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ForestGreenDeep
                                        )
                                        Text(
                                            "RM$totalCost",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = ForestGreenDeep
                                        )
                                    }
                                }

                                errorMsg?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SafetyRedContainer,
                                        border = BorderStroke(1.dp, SafetyRed.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = SafetyRed, modifier = Modifier.size(18.dp))
                                            Text(err, style = MaterialTheme.typography.bodySmall, color = SafetyRed)
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            val info = completed
                            if (info != null) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(NatureGreenContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Booking complete",
                                            tint = ForestGreen,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                    Text("Booking Request Complete!", style = MaterialTheme.typography.headlineSmall)
                                    Text(
                                        "Saved to My Bookings. Contact your guide via WhatsApp or phone to confirm permits and meeting time.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SummaryRow("Mountain", info.trailName)
                                        SummaryRow("Guide", "${info.guide.name} (${info.guide.phone})")
                                        SummaryRow("Date", formatDate(info.trekDateMillis))
                                        SummaryRow("Party Size", "${info.totalHikers} hiker${if (info.totalHikers > 1) "s" else ""}")
                                        SummaryRow("Estimated Total", "RM${info.totalCostRm}")
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Text("Lead Hiker", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                        SummaryRow("Name", info.leadName)
                                        SummaryRow("Nationality", info.nationalityLabel)
                                        SummaryRow(info.idLabel, info.idNumber)
                                        SummaryRow("Age", "${info.age}")
                                        SummaryRow("Phone", info.phone)
                                        SummaryRow("Emergency Phone", info.emergencyPhone)

                                        if (info.members.isNotEmpty()) {
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                            Text("Party Members (${info.members.size})", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                            info.members.forEachIndexed { idx, m ->
                                                Text(
                                                    "${idx + 1}. ${m.fullName} • IC/Passport: ${m.idNumber} • Tel: ${m.phone}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            openGuideWhatsApp(context, info.guide, info.trailName, info.whatsAppMessage)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color(0xFFDCF8C6),
                                            contentColor = Color(0xFF075E54)
                                        ),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("mbk_whatsapp_summary")
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("WhatsApp Guide")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val tel = info.guide.phone.filter { it.isDigit() || it == '+' }
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")))
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(0.85f).heightIn(min = 48.dp).testTag("mbk_call_guide")
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Call")
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer action bar for Steps 2 and 3
                if (step == 2 || step == 3) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (step == 2) {
                            OutlinedButton(
                                onClick = { step = 1; errorMsg = null },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.75f).heightIn(min = 48.dp)
                            ) {
                                Text("Back")
                            }
                            Button(
                                onClick = {
                                    val guide = selectedGuide ?: return@Button
                                    val cleanName = fullName.trim()
                                    val cleanId = idNumber.trim()
                                    val cleanCountry = foreignCountry.trim()
                                    val age = ageText.toIntOrNull()
                                    val cleanPhone = phone.trim()
                                    val cleanEmerg = emergencyPhone.trim()

                                    val validationError = when {
                                        cleanName.isEmpty() -> "Please enter the lead hiker's full name."
                                        isForeigner && cleanCountry.isEmpty() -> "Please enter your country / nationality."
                                        cleanId.isEmpty() -> "Please enter your ${if (isForeigner) "Passport" else "IC"} number."
                                        age == null || age < 5 || age > 110 -> "Please enter a valid age (5–110)."
                                        cleanPhone.length < 7 -> "Please enter a valid phone number."
                                        cleanEmerg.length < 7 -> "Please enter a valid emergency phone number."
                                        else -> {
                                            val badIdx = members.indexOfFirst {
                                                it.fullName.isBlank() || it.idNumber.isBlank() || it.phone.trim().length < 7
                                            }
                                            if (badIdx >= 0) {
                                                "Please complete Name, IC/Passport, and Phone for Party Member #${badIdx + 1}."
                                            } else null
                                        }
                                    }
                                    if (validationError != null) {
                                        errorMsg = validationError
                                        return@Button
                                    }

                                    val totalHikers = 1 + members.size
                                    val totalCost = guide.pricePerDayRm * totalHikers
                                    val trekDateMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysAhead.roundToInt().toLong())
                                    val natLabel = if (isForeigner) "Foreigner ($cleanCountry)" else "Malaysian (Local)"
                                    val idLabel = if (isForeigner) "Passport" else "IC (MyKad)"
                                    val cleanedMembers = members.map {
                                        PartyMemberDraft(it.fullName.trim(), it.idNumber.trim(), it.phone.trim())
                                    }

                                    val notes = buildString {
                                        append("Lead: $cleanName | $natLabel | $idLabel: $cleanId | Age: $age | Tel: $cleanPhone | Emergency: $cleanEmerg")
                                        if (cleanedMembers.isNotEmpty()) {
                                            append("\nMembers (${cleanedMembers.size}): ")
                                            append(
                                                cleanedMembers.mapIndexed { idx, m ->
                                                    "#${idx + 1} ${m.fullName} (IC/PP: ${m.idNumber}, Tel: ${m.phone})"
                                                }.joinToString("; ")
                                            )
                                        }
                                    }

                                    val waSummary = buildString {
                                        append("Hi ${guide.name}, I would like to book a guided mountain trek via TrekGuide:\n")
                                        append("• Mountain: ${trail.name}\n")
                                        append("• Date: ${formatDate(trekDateMs)}\n")
                                        append("• Total Hikers: $totalHikers (Est. RM$totalCost)\n")
                                        append("• Lead: $cleanName ($natLabel), $idLabel: $cleanId, Age: $age\n")
                                        append("• Phone: $cleanPhone | Emergency: $cleanEmerg")
                                        if (cleanedMembers.isNotEmpty()) {
                                            append("\n• Party Members:")
                                            cleanedMembers.forEachIndexed { idx, m ->
                                                append("\n  ${idx + 1}. ${m.fullName} | ${m.idNumber} | ${m.phone}")
                                            }
                                        }
                                    }

                                    onCompleteBooking(guide, trail.name, trekDateMs, totalHikers, notes)
                                    completed = CompletedMountainBooking(
                                        guide = guide,
                                        trailName = trail.name,
                                        trekDateMillis = trekDateMs,
                                        leadName = cleanName,
                                        nationalityLabel = natLabel,
                                        idLabel = idLabel,
                                        idNumber = cleanId,
                                        age = age ?: 0,
                                        phone = cleanPhone,
                                        emergencyPhone = cleanEmerg,
                                        members = cleanedMembers,
                                        totalHikers = totalHikers,
                                        totalCostRm = totalCost,
                                        whatsAppMessage = waSummary
                                    )
                                    errorMsg = null
                                    step = 3
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.3f).heightIn(min = 48.dp).testTag("mbk_submit_button")
                            ) {
                                Text("Complete Booking")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onViewBookings()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("mbk_view_bookings_button")
                            ) {
                                Text("View My Bookings")
                            }
                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.8f).heightIn(min = 48.dp).testTag("mbk_done_button")
                            ) {
                                Text("Done")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingStepperBar(currentStep: Int) {
    val steps = listOf(1 to "Guide", 2 to "Details", 3 to "Complete")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEachIndexed { idx, (num, label) ->
            val done = currentStep > num
            val active = currentStep == num
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done || active -> ForestGreen
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else {
                        Text(
                            "$num",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (active || done) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (idx < steps.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = if (currentStep > num) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

@Composable
private fun GuidePickCard(
    guide: GuideEntity,
    onSelect: () -> Unit
) {
    val gc = StaticCatalogs.countryForState(guide.location)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GuidePortrait(guide = guide, sizeDp = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(guide.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${StaticCatalogs.flagForCountry(gc)} ${guide.location} • ${guide.experienceYears} yrs • ${guide.specialization}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RatingChip(guide.rating)
                        Text(
                            guide.phone,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "RM${guide.pricePerDayRm}/hiker",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onSelect,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mbk_choose_guide_${guide.id}")
                ) {
                    Text("Choose Guide")
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
