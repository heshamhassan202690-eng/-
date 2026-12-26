package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MedicoreDarkColorScheme = darkColorScheme(
    primary = SkyButton,
    onPrimary = OnSkyButton,
    primaryContainer = PanelSurfaceTop,
    onPrimaryContainer = SkyLight,
    secondary = IndigoSecondary,
    onSecondary = NavyBackground,
    secondaryContainer = SecondaryButtonSurface,
    onSecondaryContainer = TextSecondary,
    tertiary = EmeraldSuccess,
    onTertiary = NavyBackground,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = PanelSurface,
    onSurface = TextPrimary,
    surfaceVariant = SecondaryButtonSurface,
    onSurfaceVariant = TextMuted,
    outline = BorderLine,
    outlineVariant = FieldBorder,
    error = RoseError,
    onError = NavyBackground,
    errorContainer = RoseSurface,
    onErrorContainer = RoseError
)

private val MedicoreShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MedicoreTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MedicoreDarkColorScheme,
        typography = MedicoreTypography,
        shapes = MedicoreShapes,
        content = content
    )
}
