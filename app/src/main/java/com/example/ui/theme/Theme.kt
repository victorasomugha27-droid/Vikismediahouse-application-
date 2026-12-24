package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val VikisLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = IvoryBright,
    primaryContainer = ForestGreenSoft,
    onPrimaryContainer = Ivory,
    secondary = WarmGold,
    onSecondary = InkDark,
    secondaryContainer = WarmGoldSoft,
    onSecondaryContainer = ForestGreenDeep,
    tertiary = WarmGoldDeep,
    onTertiary = IvoryBright,
    background = Ivory,
    onBackground = InkDark,
    surface = Ivory,
    onSurface = InkDark,
    surfaceVariant = IvoryMuted,
    onSurfaceVariant = ForestGreenMuted,
    surfaceContainerLowest = IvoryBright,
    surfaceContainerLow = Color(0xFFF8F7F0),
    surfaceContainer = IvoryMuted,
    surfaceContainerHigh = Color(0xFFE0DFD1),
    surfaceContainerHighest = Color(0xFFD5D4C6),
    outline = IvoryBorder,
    outlineVariant = Color(0xFFE4E3D7),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonLight,
    onErrorContainer = AlertCrimson
)

private val VikisDarkColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = ForestGreenDeep,
    primaryContainer = WarmGoldDarkContainer,
    onPrimaryContainer = WarmGoldSoft,
    secondary = ForestGreenSoft,
    onSecondary = IvoryBright,
    secondaryContainer = PineCardElevatedDark,
    onSecondaryContainer = Ivory,
    tertiary = WarmGoldSoft,
    onTertiary = ForestGreenDeep,
    background = ForestGreenDeep,
    onBackground = Ivory,
    surface = ForestGreenDeep,
    onSurface = Ivory,
    surfaceVariant = PineCardDark,
    onSurfaceVariant = Color(0xFFB5C7BC),
    surfaceContainerLowest = Color(0xFF091B12),
    surfaceContainerLow = ForestGreen,
    surfaceContainer = PineCardDark,
    surfaceContainerHigh = PineCardElevatedDark,
    surfaceContainerHighest = Color(0xFF254D39),
    outline = PineOutlineDark,
    outlineVariant = Color(0xFF224232),
    error = Color(0xFFF28B82),
    onError = Color(0xFF490D0D),
    errorContainer = Color(0xFF5A1E1E),
    onErrorContainer = Color(0xFFFAD2CE)
)

val VikisShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VikisMediaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VikisDarkColorScheme else VikisLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = VikisShapes,
        content = content
    )
}
