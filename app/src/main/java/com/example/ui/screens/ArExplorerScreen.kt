package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.NatureEntry
import com.example.data.StaticCatalogs
import com.example.ui.ArIdUiState
import com.example.ui.components.ScenicTrailArtwork
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*

@Composable
fun ArExplorerScreen(
    arUiState: ArIdUiState,
    onIdentifyBitmap: (Bitmap) -> Unit,
    onIdentifyUri: (Uri) -> Unit,
    onClearResult: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedCountry by remember { mutableStateOf("All Countries") }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCatalogEntry by remember { mutableStateOf<NatureEntry?>(null) }

    val isScanning = arUiState is ArIdUiState.Loading

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            capturedBitmap = bmp
            pickedUri = null
            selectedCatalogEntry = null
            onIdentifyBitmap(bmp)
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            capturedBitmap = null
            selectedCatalogEntry = null
            onIdentifyUri(uri)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scanline")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanY"
    )

    val filteredCatalog = remember(selectedCategory, selectedCountry) {
        StaticCatalogs.arNatureCatalog.filter { entry ->
            (selectedCategory == "All" || entry.category == selectedCategory) &&
                (selectedCountry == "All Countries" || entry.country == selectedCountry)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "AI Nature Explorer",
            subtitle = "Live Gemini flora, wildlife & landmark ID",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NatureGreenContainer.copy(alpha = 0.7f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Text(
                            "Powered by live Gemini AI vision. Snap or upload any flower, leaf, tree, wildlife, or mountain landmark to identify it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreenDeep
                        )
                    }
                }
            }

            // AR Viewfinder Canvas
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.dp, LimeAccent.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                ) {
                    when {
                        capturedBitmap != null -> {
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "Captured nature photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        pickedUri != null -> {
                            AsyncImage(
                                model = pickedUri,
                                contentDescription = "Uploaded nature photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            ScenicTrailArtwork(
                                theme = selectedCatalogEntry?.artTheme ?: "mossy",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // AR Targeting Corners Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(140.dp)
                            .border(2.dp, LimeAccent, RoundedCornerShape(18.dp))
                    ) {
                        if (isScanning) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .offset(y = (scanY * 132).dp)
                                    .background(LimeAccent)
                            )
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                    ) {
                        val badgeText = when {
                            isScanning -> "Identifying with Gemini AI..."
                            arUiState is ArIdUiState.Success -> "${arUiState.result.commonName} (${arUiState.result.confidence}% match)"
                            arUiState is ArIdUiState.Error -> "Identification failed • Retry below"
                            selectedCatalogEntry != null -> "Catalog: ${selectedCatalogEntry!!.name}"
                            else -> "Take or upload a photo to scan"
                        }
                        Text(
                            text = badgeText,
                            color = if (arUiState is ArIdUiState.Error) Color(0xFFFFB4AB) else LimeAccent,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Capture / Upload Controls
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (granted) cameraLauncher.launch(null)
                            else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                        },
                        enabled = !isScanning,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("ar_camera_button")
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera Scan")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isScanning,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("ar_upload_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Upload Photo")
                    }
                }
            }

            // Live Gemini Loading / Error / Result Card
            item {
                AnimatedVisibility(visible = isScanning) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                            Column {
                                Text("Analyzing photo with Gemini AI...", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Checking Southeast Asian flora, wildlife, and geological markers.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = arUiState is ArIdUiState.Error) {
                    val errMsg = (arUiState as? ArIdUiState.Error)?.message.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SafetyRedContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SafetyRed.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = SafetyRed)
                                Text("Could Not Identify Photo", style = MaterialTheme.typography.titleSmall, color = SafetyRed)
                            }
                            Text(errMsg, style = MaterialTheme.typography.bodySmall, color = CharcoalText)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (capturedBitmap != null || pickedUri != null) {
                                    Button(
                                        onClick = {
                                            capturedBitmap?.let(onIdentifyBitmap) ?: pickedUri?.let(onIdentifyUri)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Retry")
                                    }
                                }
                                TextButton(onClick = onClearResult) { Text("Dismiss") }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = arUiState is ArIdUiState.Success) {
                    val res = (arUiState as? ArIdUiState.Success)?.result
                    if (res != null) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, ForestGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().testTag("ar_ai_result_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${res.category.uppercase()} • ${res.regionNote.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ForestGreen
                                        )
                                        Text(res.commonName, style = MaterialTheme.typography.headlineSmall)
                                        Text(
                                            res.scientificName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(color = LimeContainer, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "${res.confidence}% AI",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ForestGreenDeep,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider()
                                if (res.description.isNotBlank()) Text(res.description, style = MaterialTheme.typography.bodyMedium)
                                if (res.habitat.isNotBlank()) DetailLine("Habitat", res.habitat)
                                if (res.interestingFact.isNotBlank()) DetailLine("Interesting Fact", res.interestingFact)
                                if (res.conservationNote.isNotBlank()) DetailLine("Safety & Conservation", res.conservationNote)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = arUiState is ArIdUiState.Idle && selectedCatalogEntry != null) {
                    selectedCatalogEntry?.let { entry ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${entry.category.uppercase()} • ${StaticCatalogs.flagForCountry(entry.country)} ${entry.country.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ForestGreen
                                        )
                                        Text(entry.name, style = MaterialTheme.typography.headlineSmall)
                                        Text(
                                            entry.scientificName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "Field Guide",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider()
                                Text(entry.description, style = MaterialTheme.typography.bodyMedium)
                                DetailLine("Habitat", entry.habitat)
                                DetailLine("Interesting Facts", entry.facts)
                                DetailLine("Environmental Importance", entry.ecoImportance)
                            }
                        }
                    }
                }
            }

            // Category Filter & Discovery Catalog
            item {
                Text(
                    "ASEAN Field Guide (${filteredCatalog.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Plants", "Animals", "Landmarks")) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StaticCatalogs.countries) { c ->
                        val label = if (c == "All Countries") "All Countries" else "${StaticCatalogs.flagForCountry(c)} $c"
                        FilterChip(
                            selected = selectedCountry == c,
                            onClick = { selectedCountry = c },
                            label = { Text(label) }
                        )
                    }
                }
            }

            items(filteredCatalog, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedCatalogEntry = item
                            capturedBitmap = null
                            pickedUri = null
                            onClearResult()
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))) {
                            ScenicTrailArtwork(theme = item.artTheme, modifier = Modifier.fillMaxSize(), showBottomScrim = false)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall)
                            Text("${item.category} • ${StaticCatalogs.flagForCountry(item.country)} ${item.country}", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                            Text(item.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }
}

@Composable
private fun DetailLine(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = ForestGreen)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
