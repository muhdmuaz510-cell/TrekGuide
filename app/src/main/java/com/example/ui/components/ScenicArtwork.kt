package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NatureGreen

/** Maps each trail artwork theme to its bundled real mountain or hill photograph. */
private fun trailPhotoRes(theme: String): Int? = when (theme) {
    "kinabalu" -> R.drawable.trail_mount_kinabalu
    "broga" -> R.drawable.trail_bukit_broga
    "gasing" -> R.drawable.trail_bukit_gasing
    "datuk" -> R.drawable.trail_gunung_datuk
    "mossy" -> R.drawable.trail_cameron_mossy
    "tabur" -> R.drawable.trail_bukit_tabur
    "frim" -> R.drawable.trail_frim_kepong
    "angsi" -> R.drawable.trail_gunung_angsi
    "penang" -> R.drawable.trail_penang_hill
    "ledang" -> R.drawable.trail_gunung_ledang
    "rinjani" -> R.drawable.trail_mount_rinjani
    "bromo" -> R.drawable.trail_mount_bromo
    "ijen" -> R.drawable.trail_kawah_ijen
    "inthanon" -> R.drawable.trail_doi_inthanon
    "kradueng" -> R.drawable.trail_phu_kradueng
    "krabi" -> R.drawable.trail_khao_ngon_nak
    "bukit_timah" -> R.drawable.trail_bukit_timah
    "macritchie" -> R.drawable.trail_macritchie_treetop
    "fansipan" -> R.drawable.trail_fansipan
    "langbiang" -> R.drawable.trail_langbiang
    "pulag" -> R.drawable.trail_mount_pulag
    "apo" -> R.drawable.trail_mount_apo
    else -> null
}

/**
 * Procedural atmospheric Malaysian mountain & rainforest artwork crafted with layered Canvas shapes.
 * Renders crisply at any DPI, offline, with unique color harmonies per trail or nature subject.
 */
@Composable
fun ScenicTrailArtwork(
    theme: String,
    modifier: Modifier = Modifier,
    showBottomScrim: Boolean = true
) {
    val palette = when (theme) {
        "kinabalu" -> listOf(Color(0xFF1A3A4A), Color(0xFF3E6E7C), Color(0xFFD9C6A3), Color(0xFF123027), Color(0xFF0A1F19))
        "broga" -> listOf(Color(0xFF284D3D), Color(0xFF6B8E56), Color(0xFFE7D080), Color(0xFF2D593D), Color(0xFF173828))
        "mossy" -> listOf(Color(0xFF0E2C23), Color(0xFF2A5E47), Color(0xFF8EB889), Color(0xFF1A4332), Color(0xFF0C2319))
        "tabur" -> listOf(Color(0xFF223640), Color(0xFF5A746E), Color(0xFFCFC8B4), Color(0xFF2F4A3E), Color(0xFF162820))
        "datuk" -> listOf(Color(0xFF163D32), Color(0xFF3E755B), Color(0xFFCBE08B), Color(0xFF234D39), Color(0xFF0F2B1F))
        "angsi" -> listOf(Color(0xFF194235), Color(0xFF427A58), Color(0xFFA7CB85), Color(0xFF1F4E3A), Color(0xFF102D20))
        "penang" -> listOf(Color(0xFF1B4B59), Color(0xFF4D8A82), Color(0xFFE8DEB3), Color(0xFF2B604A), Color(0xFF123426))
        "ledang" -> listOf(Color(0xFF1F3834), Color(0xFF4C6E58), Color(0xFFBFD48E), Color(0xFF224234), Color(0xFF0E241C))
        "hibiscus" -> listOf(Color(0xFF3D1D24), Color(0xFF8A2E3B), Color(0xFFF29B7E), Color(0xFF1B4B35), Color(0xFF0E2C1F))
        "rafflesia" -> listOf(Color(0xFF2B1917), Color(0xFF6B2D24), Color(0xFFD9875D), Color(0xFF174430), Color(0xFF0D2419))
        "frim" -> listOf(Color(0xFF11392B), Color(0xFF34734E), Color(0xFFB7D879), Color(0xFF1B4B35), Color(0xFF0D291E))
        "rinjani" -> listOf(Color(0xFF1A374D), Color(0xFF406882), Color(0xFF6998AB), Color(0xFF144552), Color(0xFF0B252E))
        "bromo" -> listOf(Color(0xFF3B2820), Color(0xFF8C5332), Color(0xFFE9B384), Color(0xFF4A3125), Color(0xFF211612))
        "ijen" -> listOf(Color(0xFF102A38), Color(0xFF1F6E78), Color(0xFF7BE3D6), Color(0xFF133A42), Color(0xFF0A1E24))
        "inthanon" -> listOf(Color(0xFF283C4F), Color(0xFF608294), Color(0xFFF1E3CB), Color(0xFF2B4C41), Color(0xFF162A24))
        "kradueng" -> listOf(Color(0xFF4A2525), Color(0xFF9C4D3B), Color(0xFFE8B07C), Color(0xFF2C4532), Color(0xFF16241B))
        "krabi" -> listOf(Color(0xFF0E4D5C), Color(0xFF2E8A99), Color(0xFFBCE6D9), Color(0xFF1B5B4A), Color(0xFF0E3328))
        "bukit_timah" -> listOf(Color(0xFF124734), Color(0xFF3E8E63), Color(0xFFC6E59F), Color(0xFF1B5139), Color(0xFF0E2C1F))
        "macritchie" -> listOf(Color(0xFF16484E), Color(0xFF3A837B), Color(0xFFB5DFCA), Color(0xFF194B3E), Color(0xFF0B2922))
        "fansipan" -> listOf(Color(0xFF22304A), Color(0xFF4B6684), Color(0xFFDCE5EB), Color(0xFF253C45), Color(0xFF122126))
        "langbiang" -> listOf(Color(0xFF233B34), Color(0xFF4F7A61), Color(0xFFD9E3B8), Color(0xFF264739), Color(0xFF13261F))
        "pulag" -> listOf(Color(0xFF27264D), Color(0xFF6E5773), Color(0xFFF2C6A0), Color(0xFF2A3B47), Color(0xFF131F26))
        "apo" -> listOf(Color(0xFF2D2B24), Color(0xFF6C6348), Color(0xFFD5C47C), Color(0xFF2D3F2A), Color(0xFF152115))
        else -> listOf(Color(0xFF174B35), Color(0xFF4F8B5B), Color(0xFFB7D879), Color(0xFF1C4E37), Color(0xFF0D281D))
    }

    val photoRes = trailPhotoRes(theme)
    if (photoRes != null) {
        Box(modifier = modifier) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (showBottomScrim) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
            }
        }
        return
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Atmospheric sky gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(palette[0], palette[1], palette[2]),
                    startY = 0f,
                    endY = h * 0.75f
                )
            )

            // Sun / glowing morning mist orb
            val sunCenter = Offset(w * 0.74f, h * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.55f), palette[2].copy(alpha = 0.25f), Color.Transparent),
                    center = sunCenter,
                    radius = h * 0.42f
                ),
                radius = h * 0.42f,
                center = sunCenter
            )
            drawCircle(
                color = Color(0xFFFFF8DC).copy(alpha = 0.72f),
                radius = (minOf(w, h) * 0.085f),
                center = sunCenter
            )

            // Subtle topographic contour lines in sky
            for (i in 0..3) {
                val yBase = h * (0.14f + i * 0.08f)
                val arcPath = Path().apply {
                    moveTo(0f, yBase)
                    cubicTo(w * 0.3f, yBase - h * 0.05f, w * 0.65f, yBase + h * 0.06f, w, yBase - h * 0.02f)
                }
                drawPath(arcPath, color = Color.White.copy(alpha = 0.09f), style = Stroke(width = 1.5f))
            }

            // Distant misty range
            val farRange = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.58f)
                lineTo(w * 0.16f, h * 0.44f)
                lineTo(w * 0.34f, h * 0.52f)
                lineTo(w * 0.54f, h * 0.32f)
                lineTo(w * 0.72f, h * 0.47f)
                lineTo(w * 0.88f, h * 0.38f)
                lineTo(w, h * 0.50f)
                lineTo(w, h)
                close()
            }
            drawPath(farRange, color = palette[1].copy(alpha = 0.65f))

            // Mid mountain ridge
            val midRange = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.68f)
                lineTo(w * 0.18f, h * 0.54f)
                lineTo(w * 0.38f, h * 0.63f)
                lineTo(w * 0.60f, h * 0.44f)
                lineTo(w * 0.82f, h * 0.59f)
                lineTo(w, h * 0.54f)
                lineTo(w, h)
                close()
            }
            drawPath(midRange, color = palette[3].copy(alpha = 0.88f))

            // Foreground ridge & winding trail highlight
            val foreRange = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.78f)
                cubicTo(w * 0.25f, h * 0.65f, w * 0.52f, h * 0.84f, w * 0.78f, h * 0.66f)
                cubicTo(w * 0.90f, h * 0.60f, w * 0.96f, h * 0.70f, w, h * 0.68f)
                lineTo(w, h)
                close()
            }
            drawPath(foreRange, color = palette[4])

            // Delicate lime trail ribbon winding down foreground
            val trailRibbon = Path().apply {
                moveTo(w * 0.60f, h * 0.46f)
                cubicTo(w * 0.56f, h * 0.56f, w * 0.68f, h * 0.62f, w * 0.54f, h * 0.72f)
                cubicTo(w * 0.43f, h * 0.80f, w * 0.60f, h * 0.88f, w * 0.48f, h)
            }
            drawPath(trailRibbon, color = LimeAccent.copy(alpha = 0.52f), style = Stroke(width = 3.2f))

            // Stylized tropical pine/canopy silhouettes on left corner
            for (k in 0..4) {
                val tx = w * (0.04f + k * 0.055f)
                val ty = h * (0.76f + (k % 2) * 0.03f)
                val th = h * (0.14f + (k % 3) * 0.03f)
                val tree = Path().apply {
                    moveTo(tx, ty - th)
                    lineTo(tx - w * 0.035f, ty)
                    lineTo(tx + w * 0.035f, ty)
                    close()
                }
                drawPath(tree, color = palette[4].copy(alpha = 0.9f))
            }

            if (showBottomScrim) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.62f)),
                        startY = h * 0.35f,
                        endY = h
                    )
                )
            }
        }
    }
}

@Composable
fun TopographicBackgroundOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lineColor = LimeAccent.copy(alpha = 0.10f)
        for (i in 0..7) {
            val y = h * (i / 7f)
            val path = Path().apply {
                moveTo(0f, y)
                cubicTo(w * 0.30f, y - 36f, w * 0.62f, y + 44f, w, y - 16f)
            }
            drawPath(path, color = lineColor, style = Stroke(width = 1.6f))
        }
    }
}

@Composable
fun TrekGuideEmblem(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.background(
            brush = Brush.linearGradient(listOf(ForestGreen, ForestGreenDeep)),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
        )
    ) {
        val w = size.width
        val h = size.height
        drawCircle(color = LimeAccent, radius = w * 0.12f, center = Offset(w * 0.66f, h * 0.30f))
        val backPeak = Path().apply {
            moveTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.66f, h * 0.34f)
            lineTo(w * 0.86f, h * 0.74f)
            close()
        }
        drawPath(backPeak, color = NatureGreen)
        val mainPeak = Path().apply {
            moveTo(w * 0.16f, h * 0.74f)
            lineTo(w * 0.45f, h * 0.24f)
            lineTo(w * 0.74f, h * 0.74f)
            close()
        }
        drawPath(mainPeak, color = Color(0xFFF7F8F2))
        val trail = Path().apply {
            moveTo(w * 0.45f, h * 0.36f)
            cubicTo(w * 0.40f, h * 0.48f, w * 0.56f, h * 0.52f, w * 0.43f, h * 0.74f)
        }
        drawPath(trail, color = ForestGreen, style = Stroke(width = w * 0.06f))
    }
}
