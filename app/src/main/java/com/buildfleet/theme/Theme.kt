package com.buildfleet.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = ConstructionYellow,
    onPrimary = DeepCharcoal,
    primaryContainer = ConstructionYellowSoft,
    onPrimaryContainer = DeepCharcoal,
    secondary = DeepCharcoal,
    onSecondary = PureWhite,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = PureWhite,
    tertiary = InfoBlue,
    onTertiary = PureWhite,
    background = WarmOffWhite,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = WarmOffWhite,
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder,
    outlineVariant = SoftBorder,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorRedBg,
    onErrorContainer = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = ConstructionYellow,
    onPrimary = DeepCharcoal,
    primaryContainer = ConstructionYellowDark,
    onPrimaryContainer = DeepCharcoal,
    secondary = PureWhite,
    onSecondary = DeepCharcoal,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = PureWhite,
    background = DeepCharcoal,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = DeepCharcoal,
    onSurfaceVariant = TextTertiary,
    outline = CharcoalSurface,
    error = ErrorRed,
    onError = PureWhite
)

private val BuildFleetShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BuildFleetTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BuildFleetTypography,
        shapes = BuildFleetShapes,
        content = content
    )
}
