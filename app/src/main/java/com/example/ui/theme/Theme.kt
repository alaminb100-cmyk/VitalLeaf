package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkOnSagePrimary,
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = DarkOnForestContainer,
    secondary = DarkMossSecondary,
    onSecondary = DarkOnMossSecondary,
    secondaryContainer = DarkMossContainer,
    onSecondaryContainer = DarkOnMossContainer,
    tertiary = DarkTerracottaTertiary,
    onTertiary = DarkOnTerracottaTertiary,
    tertiaryContainer = DarkApricotContainer,
    onTertiaryContainer = DarkOnApricotContainer,
    background = PineBackground,
    onBackground = IvoryOnBackground,
    surface = PineSurface,
    onSurface = IvoryOnBackground,
    surfaceVariant = PineSurfaceVariant,
    onSurfaceVariant = MutedSageOnSurfaceVariant,
    surfaceContainerLowest = PineSurfaceContainerLowest,
    surfaceContainerLow = PineSurfaceContainerLow,
    surfaceContainer = PineSurfaceContainer,
    surfaceContainerHigh = PineSurfaceContainerHigh,
    outline = PineOutline,
    outlineVariant = PineOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = OnForestPrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = OnSagePrimaryContainer,
    secondary = MossSecondary,
    onSecondary = OnMossSecondary,
    secondaryContainer = SoftMossContainer,
    onSecondaryContainer = OnSoftMossContainer,
    tertiary = TerracottaTertiary,
    onTertiary = OnTerracottaTertiary,
    tertiaryContainer = ApricotContainer,
    onTertiaryContainer = OnApricotContainer,
    background = LinenBackground,
    onBackground = EspressoOnBackground,
    surface = CreamSurface,
    onSurface = EspressoOnBackground,
    surfaceVariant = OatSurfaceVariant,
    onSurfaceVariant = SlateGreenOnSurfaceVariant,
    surfaceContainerLowest = OatSurfaceContainerLowest,
    surfaceContainerLow = OatSurfaceContainerLow,
    surfaceContainer = OatSurfaceContainer,
    surfaceContainerHigh = OatSurfaceContainerHigh,
    outline = LinenOutline,
    outlineVariant = LinenOutlineVariant,
)

val VitalLeafShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VitalLeafTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VitalLeafShapes,
        content = content,
    )
}
