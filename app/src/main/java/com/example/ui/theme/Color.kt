package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Luminous White Light-First Design System Tokens
val SkyAzureCanvas = Color(0xFFF1F5FF)
val PastelSkySurface = Color(0xFFFFFFFF)
val PureIceWhite = Color(0xFFFFFFFF)
val PastelSkyCard = Color(0xFFE7F0FF)
val SurfaceContainerLow = Color(0xFFF7FAFF)
val SurfaceContainer = Color(0xFFF0F5FF)
val SurfaceContainerHigh = Color(0xFFFFFFFF)

// Brand & Accent Tokens
val RoyalSkyBlue = Color(0xFF2F66F5)
val CyanAzure = Color(0xFF0EA5E9)
val OrchidLavender = Color(0xFF6246F6)

// Ink & Border Tokens
val DeepRoyalInk = Color(0xFF142B5E)
val RichSapphireInk = Color(0xFF475E8E)
val SoftSlateInk = Color(0xFF647AA6)
val OutlinePastelBlue = Color(0xFFC5DAFF)

// Semantic Status Pairs (Foreground / Container)
val ActiveGreen = Color(0xFF16A34A)
val ActiveGreenContainer = Color(0xFFDCFCE7)

val WarningAmber = Color(0xFFD97706)
val WarningAmberContainer = Color(0xFFFEF3C7)

val AlertCoral = Color(0xFFDC2626)
val AlertCoralContainer = Color(0xFFFEE2E2)

val InfoCyan = Color(0xFF0284C7)
val InfoCyanContainer = Color(0xFFE0F2FE)

// WhatsApp Brand Semantic Pair
val WhatsAppGreen = Color(0xFF16A34A)
val WhatsAppContainer = Color(0xFFDCFCE7)

// Hero Gradient (#2251D1 -> #0EA5E9)
val HeroBlueStart = Color(0xFF2251D1)
val HeroCyanEnd = Color(0xFF0EA5E9)

val HeroGradientBrush = Brush.verticalGradient(
    colors = listOf(HeroBlueStart, HeroCyanEnd)
)

val PrimaryGradientBrush = Brush.horizontalGradient(
    colors = listOf(RoyalSkyBlue, CyanAzure)
)
