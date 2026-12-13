package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.core.model.AppThemeStyle

private val SafinehShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

@Composable
fun SafinehTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.COSMIC_TEAL,
    content: @Composable () -> Unit
) {
    val primary = Color(themeStyle.primaryHex)
    val secondary = Color(themeStyle.secondaryHex)
    val tertiary = Color(themeStyle.accentHex)
    val background = Color(themeStyle.spaceDeepHex)

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF061024),
        primaryContainer = primary.copy(alpha = 0.24f),
        onPrimaryContainer = WarmWhite,
        secondary = secondary,
        onSecondary = Color(0xFF061024),
        secondaryContainer = secondary.copy(alpha = 0.22f),
        onSecondaryContainer = WarmWhite,
        tertiary = tertiary,
        onTertiary = Color(0xFF1A1100),
        background = background,
        onBackground = WarmWhite,
        surface = SpaceCardSurface,
        onSurface = WarmWhite,
        surfaceVariant = SpaceCardElevated,
        onSurfaceVariant = MutedSky,
        error = SoftCoral,
        onError = Color(0xFF280505)
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SafinehTypography,
            shapes = SafinehShapes,
            content = content
        )
    }
}
