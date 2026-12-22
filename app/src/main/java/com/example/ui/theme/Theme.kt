package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TrekLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = ForestGreenDeep,
    secondary = NatureGreen,
    onSecondary = Color.White,
    secondaryContainer = NatureGreenContainer,
    onSecondaryContainer = ForestGreenDeep,
    tertiary = LimeAccentMuted,
    onTertiary = CharcoalText,
    tertiaryContainer = LimeContainer,
    onTertiaryContainer = ForestGreenDeep,
    background = OffWhite,
    onBackground = CharcoalText,
    surface = SurfaceWhite,
    onSurface = CharcoalText,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = MutedTextLight,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = OffWhite,
    surfaceContainer = SurfaceCream,
    surfaceContainerHigh = SurfaceVariantLight,
    surfaceContainerHighest = Color(0xFFDCE3D3),
    outline = OutlineLight,
    outlineVariant = Color(0xFFDDE4D6),
    error = SafetyRed,
    onError = Color.White,
    errorContainer = SafetyRedContainer,
    onErrorContainer = SafetyRedDeep
)

private val TrekDarkColorScheme = darkColorScheme(
    primary = LimeAccent,
    onPrimary = ForestGreenDeep,
    primaryContainer = ForestGreen,
    onPrimaryContainer = LimeContainer,
    secondary = Color(0xFF7CB888),
    onSecondary = ForestGreenDeep,
    secondaryContainer = Color(0xFF21402E),
    onSecondaryContainer = Color(0xFFD3EBD8),
    tertiary = LimeAccentMuted,
    onTertiary = ForestGreenDeep,
    tertiaryContainer = Color(0xFF2C4220),
    onTertiaryContainer = LimeAccent,
    background = NightBg,
    onBackground = SageText,
    surface = NightSurface,
    onSurface = SageText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLowest = Color(0xFF0A120E),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceElevated,
    surfaceContainerHigh = NightSurfaceVariant,
    surfaceContainerHighest = Color(0xFF2D493B),
    outline = OutlineDark,
    outlineVariant = Color(0xFF294135),
    error = Color(0xFFFF6B61),
    onError = Color(0xFF420D09),
    errorContainer = SafetyRedDarkContainer,
    onErrorContainer = Color(0xFFFFDAD6)
)

val TrekShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TrekGuideTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TrekDarkColorScheme else TrekLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TrekTypography,
        shapes = TrekShapes,
        content = content
    )
}
