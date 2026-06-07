package com.sieve.declutter.core.designsystem

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = OnSagePrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = OnSagePrimaryContainer,
    secondary = SageSecondary,
    onSecondary = OnSageSecondary,
    secondaryContainer = SageSecondaryContainer,
    onSecondaryContainer = OnSageSecondaryContainer,
    tertiary = SageTertiary,
    onTertiary = OnSageTertiary,
    tertiaryContainer = SageTertiaryContainer,
    onTertiaryContainer = OnSageTertiaryContainer,
    background = SieveBackground,
    onBackground = OnSieveBackground,
    surface = SieveSurface,
    onSurface = OnSieveSurface,
    surfaceVariant = SieveSurfaceVariant,
    onSurfaceVariant = OnSieveSurfaceVariant,
    outline = SieveOutline,
    outlineVariant = SieveOutlineVariant,
    error = SieveError,
    onError = OnSieveError,
    errorContainer = SieveErrorContainer,
    onErrorContainer = OnSieveErrorContainer,
    inversePrimary = SieveInversePrimary,
    inverseSurface = SieveInverseSurface,
    inverseOnSurface = SieveInverseOnSurface,
    surfaceTint = SieveSurfaceTint,
    surfaceContainerLowest = SieveSurfaceContainerLowest,
    surfaceContainerLow = SieveSurfaceContainerLow,
    surfaceContainer = SieveSurfaceContainer,
    surfaceContainerHigh = SieveSurfaceContainerHigh,
    surfaceContainerHighest = SieveSurfaceContainerHighest
)

private val DarkColorScheme = darkColorScheme(
    primary = SieveInversePrimary,
    onPrimary = Color(0xFF16342D),
    primaryContainer = SagePrimary,
    onPrimaryContainer = Color(0xFFCAE9DE),
    secondary = SecondaryFixedDim,
    onSecondary = Color(0xFF20333D),
    secondaryContainer = SageSecondary,
    onSecondaryContainer = Color(0xFFD1E6F2),
    tertiary = TertiaryFixedDim,
    onTertiary = Color(0xFF27312C),
    tertiaryContainer = SageTertiary,
    onTertiaryContainer = Color(0xFFDAE5DE),
    background = SieveInverseSurface,
    onBackground = SieveInverseOnSurface,
    surface = SieveInverseSurface,
    onSurface = SieveInverseOnSurface,
    surfaceVariant = Color(0xFF414845),
    onSurfaceVariant = SieveOutlineVariant,
    outline = SieveOutline,
    outlineVariant = Color(0xFF414845),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = SieveErrorContainer,
    inversePrimary = SagePrimary,
    inverseSurface = SieveSurface,
    inverseOnSurface = OnSieveSurface,
    surfaceTint = SieveSurfaceTint,
    surfaceContainerLowest = Color(0xFF1B1C1A),
    surfaceContainerLow = Color(0xFF232422),
    surfaceContainer = Color(0xFF2C2D2B),
    surfaceContainerHigh = Color(0xFF343533),
    surfaceContainerHighest = Color(0xFF3C3C3D)
)

@Composable
fun SieveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                val windowInsetsController = WindowCompat.getInsetsController(window, view)
                windowInsetsController.isAppearanceLightStatusBars = !darkTheme
                windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SieveTypography,
        shapes = SieveShapes,
        content = content
    )
}
