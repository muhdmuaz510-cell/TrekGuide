package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TrailEntity
import com.example.data.TrailMapSpec
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.math.sin

data class ElevationSample(
    val label: String,
    val distanceKm: Double,
    val elevationM: Int,
    val fraction: Float,
    val kind: String
)

/**
 * Builds a realistic checkpoint-by-checkpoint elevation profile from the trail's
 * metadata and map checkpoints so both Trail Details and Live Navigation share
 * a consistent altitude curve.
 */
fun buildElevationSamples(trail: TrailEntity, spec: TrailMapSpec): List<ElevationSample> {
    val cps = spec.checkpoints
    val peak = trail.elevationM.coerceAtLeast(100)
    val base = (peak * 0.24).roundToInt().coerceAtLeast(20)
    val span = (peak - base).coerceAtLeast(40)
    val n = cps.size.coerceAtLeast(2)

    val summitIndex = cps.indexOfFirst { it.kind == "summit" }.takeIf { it >= 0 } ?: (n - 1)
    return cps.mapIndexed { idx, cp ->
        val frac = idx.toFloat() / (n - 1).toFloat()
        val elev = when {
            idx == 0 -> base
            idx == summitIndex -> peak
            idx < summitIndex -> {
                val climb = idx.toFloat() / summitIndex.coerceAtLeast(1).toFloat()
                val undulation = sin(climb * Math.PI * 2.5) * 0.055
                (base + span * (climb * climb * 0.28 + climb * 0.72 + undulation)).roundToInt()
            }
            else -> {
                val descent = (idx - summitIndex).toFloat() / (n - 1 - summitIndex).coerceAtLeast(1).toFloat()
                val drop = if (cp.kind == "exit") 0.86f else 0.45f
                (peak - span * descent * drop).roundToInt()
            }
        }.coerceIn(base, peak)

        ElevationSample(
            label = cp.label,
            distanceKm = trail.distanceKm * frac,
            elevationM = elev,
            fraction = frac,
            kind = cp.kind
        )
    }
}

@Composable
fun ElevationProfileCard(
    trail: TrailEntity,
    mapSpec: TrailMapSpec,
    modifier: Modifier = Modifier,
    progressFraction: Float? = null,
    title: String = "Elevation Profile"
) {
    val samples = remember(trail.id, trail.elevationM, trail.distanceKm, mapSpec) {
        buildElevationSamples(trail, mapSpec)
    }
    val minElev = remember(samples) { samples.minOfOrNull { it.elevationM } ?: 0 }
    val maxElev = remember(samples) { samples.maxOfOrNull { it.elevationM } ?: trail.elevationM }
    val gainM = (maxElev - minElev).coerceAtLeast(0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NatureGreenContainer
                ) {
                    Text(
                        "+${gainM}m gain",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        RoundedCornerShape(14.dp)
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val padTop = 14f
                    val padBottom = 14f
                    val padX = 12f
                    val chartH = (h - padTop - padBottom).coerceAtLeast(1f)
                    val chartW = (w - padX * 2).coerceAtLeast(1f)
                    val range = (maxElev - minElev).coerceAtLeast(10).toFloat()

                    fun toOffset(sample: ElevationSample): Offset {
                        val x = padX + sample.fraction * chartW
                        val normY = (sample.elevationM - minElev).toFloat() / range
                        val y = padTop + chartH * (1f - normY)
                        return Offset(x, y)
                    }

                    // Dashed gridlines
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    for (i in 0..2) {
                        val gy = padTop + chartH * (i / 2f)
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.25f),
                            start = Offset(padX, gy),
                            end = Offset(w - padX, gy),
                            strokeWidth = 1.5f,
                            pathEffect = dash
                        )
                    }

                    val pts = samples.map(::toOffset)
                    if (pts.size >= 2) {
                        val linePath = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                val prev = pts[i - 1]
                                val curr = pts[i]
                                val cx = (prev.x + curr.x) / 2f
                                cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(pts.last().x, h - padBottom)
                            lineTo(pts.first().x, h - padBottom)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    ForestGreen.copy(alpha = 0.42f),
                                    LimeAccent.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                startY = padTop,
                                endY = h - padBottom
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = ForestGreen,
                            style = Stroke(
                                width = 5f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Checkpoint nodes
                    pts.forEachIndexed { idx, pt ->
                        val kind = samples[idx].kind
                        val dotColor = when (kind) {
                            "start" -> ForestGreen
                            "summit" -> SafetyRed
                            "water" -> InfoTeal
                            "rest" -> WarningAmber
                            else -> NatureGreen
                        }
                        drawCircle(color = Color.White, radius = 8f, center = pt)
                        drawCircle(color = dotColor, radius = 5f, center = pt)
                    }

                    // Live hiker progress marker when navigating
                    if (progressFraction != null) {
                        val pf = progressFraction.coerceIn(0f, 1f)
                        val segCount = (pts.size - 1).coerceAtLeast(1)
                        val scaled = pf * segCount
                        val idx = scaled.toInt().coerceAtMost(segCount - 1)
                        val localT = scaled - idx
                        val p0 = pts[idx]
                        val p1 = pts[(idx + 1).coerceAtMost(pts.lastIndex)]
                        val hx = p0.x + (p1.x - p0.x) * localT
                        val hy = p0.y + (p1.y - p0.y) * localT
                        drawLine(
                            color = Color(0xFF1F66FF).copy(alpha = 0.55f),
                            start = Offset(hx, padTop),
                            end = Offset(hx, h - padBottom),
                            strokeWidth = 2.5f,
                            pathEffect = dash
                        )
                        drawCircle(color = Color.White, radius = 10f, center = Offset(hx, hy))
                        drawCircle(color = Color(0xFF1F66FF), radius = 6.5f, center = Offset(hx, hy))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Start: ${minElev}m",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Peak: ${maxElev}m",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SafetyRed
                )
                Text(
                    "Dist: ${trail.distanceKm} km",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
