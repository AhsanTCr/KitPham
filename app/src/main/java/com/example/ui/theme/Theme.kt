package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LuminousLightColorScheme = lightColorScheme(
    primary = RoyalSkyBlue,
    onPrimary = PureIceWhite,
    primaryContainer = PastelSkyCard,
    onPrimaryContainer = DeepRoyalInk,
    secondary = CyanAzure,
    onSecondary = PureIceWhite,
    secondaryContainer = InfoCyanContainer,
    onSecondaryContainer = DeepRoyalInk,
    tertiary = OrchidLavender,
    onTertiary = PureIceWhite,
    tertiaryContainer = PastelSkyCard,
    onTertiaryContainer = DeepRoyalInk,
    background = SkyAzureCanvas,
    onBackground = DeepRoyalInk,
    surface = PastelSkySurface,
    onSurface = DeepRoyalInk,
    surfaceVariant = PastelSkyCard,
    onSurfaceVariant = RichSapphireInk,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = OutlinePastelBlue,
    outlineVariant = OutlinePastelBlue,
    error = AlertCoral,
    onError = PureIceWhite,
    errorContainer = AlertCoralContainer,
    onErrorContainer = AlertCoral
)

@Composable
fun KitPhamTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = LuminousLightColorScheme,
        typography = KitPhamTypography,
        shapes = KitPhamShapes,
        content = content
    )
}
