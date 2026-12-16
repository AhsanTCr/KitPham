package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyanAzure
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.HeroBlueStart
import com.example.ui.theme.HeroGradientBrush
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.LuminousCanvasBackground
import com.example.ui.theme.OrchidLavender
import com.example.ui.theme.OutlinePastelBlue
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PrimaryAthleticButton
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.ui.theme.StatusPill
import kotlinx.coroutines.delay

@Composable
fun GlowingPillCircuitLogo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "kitpham_logo")
    val pulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circuit"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)

        // Luminous sky halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RoyalSkyBlue.copy(alpha = 0.24f * pulse),
                    CyanAzure.copy(alpha = 0.14f * pulse),
                    Color.Transparent
                ),
                center = center,
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = center
        )

        // Circuit traces around pill
        val traceColor = CyanAzure.copy(alpha = 0.75f + 0.25f * sweep)
        val violetTrace = OrchidLavender.copy(alpha = 0.75f + 0.25f * (1f - sweep))

        val leftPath = Path().apply {
            moveTo(w * 0.14f, h * 0.38f)
            lineTo(w * 0.26f, h * 0.38f)
            lineTo(w * 0.33f, h * 0.46f)
        }
        drawPath(leftPath, color = violetTrace, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawCircle(color = OrchidLavender, radius = 5.5f, center = Offset(w * 0.14f, h * 0.38f))

        val rightPath = Path().apply {
            moveTo(w * 0.86f, h * 0.62f)
            lineTo(w * 0.74f, h * 0.62f)
            lineTo(w * 0.67f, h * 0.54f)
        }
        drawPath(rightPath, color = traceColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawCircle(color = CyanAzure, radius = 5.5f, center = Offset(w * 0.86f, h * 0.62f))

        val topPath = Path().apply {
            moveTo(w * 0.52f, h * 0.13f)
            lineTo(w * 0.52f, h * 0.23f)
            lineTo(w * 0.59f, h * 0.29f)
        }
        drawPath(topPath, color = traceColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
        drawCircle(color = RoyalSkyBlue, radius = 4.5f, center = Offset(w * 0.52f, h * 0.13f))

        // Tilted capsule pill
        rotate(degrees = -38f, pivot = center) {
            val pillW = w * 0.54f
            val pillH = h * 0.25f
            val topLeft = Offset(center.x - pillW / 2f, center.y - pillH / 2f)

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(HeroBlueStart, RoyalSkyBlue, CyanAzure),
                    startX = topLeft.x,
                    endX = topLeft.x + pillW
                ),
                topLeft = topLeft,
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(pillH / 2f, pillH / 2f)
            )
            drawRoundRect(
                color = PureIceWhite.copy(alpha = 0.28f),
                topLeft = Offset(topLeft.x + pillH * 0.25f, topLeft.y + pillH * 0.16f),
                size = Size(pillW - pillH * 0.5f, pillH * 0.20f),
                cornerRadius = CornerRadius(pillH * 0.1f, pillH * 0.1f)
            )
            drawLine(
                color = PureIceWhite.copy(alpha = 0.85f),
                start = Offset(center.x, topLeft.y + 2f),
                end = Offset(center.x, topLeft.y + pillH - 2f),
                strokeWidth = 3f
            )
            val ecg = Path().apply {
                moveTo(topLeft.x + pillW * 0.16f, center.y)
                lineTo(topLeft.x + pillW * 0.34f, center.y)
                lineTo(topLeft.x + pillW * 0.42f, center.y - pillH * 0.22f)
                lineTo(topLeft.x + pillW * 0.52f, center.y + pillH * 0.22f)
                lineTo(topLeft.x + pillW * 0.62f, center.y)
                lineTo(topLeft.x + pillW * 0.84f, center.y)
            }
            drawPath(
                path = ecg,
                color = PureIceWhite.copy(alpha = 0.95f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun SplashScreen(
    strings: AppStrings,
    onFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1400L)
        onFinished()
    }

    LuminousCanvasBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlowingPillCircuitLogo(modifier = Modifier.size(164.dp))
            Spacer(Modifier.height(18.dp))
            Text(
                text = "KitPham",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepRoyalInk
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = RichSapphireInk,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            StatusPill(
                text = strings.offlineReadyBadge,
                foreground = InfoCyan,
                background = InfoCyanContainer
            )
        }
    }
}

private data class IntroSlide(
    val titleEn: String,
    val titleUr: String,
    val bodyEn: String,
    val bodyUr: String,
    val badge: String
)

@Composable
fun OnboardingIntroScreen(
    strings: AppStrings,
    onComplete: () -> Unit
) {
    val slides = remember {
        listOf(
            IntroSlide(
                titleEn = "210+ Pakistani Medicines, 100% Offline",
                titleUr = "+210 پاکستانی ادویات، مکمل آف لائن",
                bodyEn = "Search Panadol, Augmentin, Risek, Glucophage, Concor and 200+ local brands with doses, warnings, storage, and WhatsApp sharing—even with zero internet.",
                bodyUr = "پیناڈول، آگمینٹن، رائزک اور 200 سے زائد پاکستانی ادویات کی خوراک، احتیاط اور واٹس ایپ شیئرنگ انٹرنیٹ کے بغیر دیکھیں۔",
                badge = "OFFLINE PHARMA VAULT"
            ),
            IntroSlide(
                titleEn = "Interactions, Pediatric Dosing & AI Thinking",
                titleUr = "ادویات کا ٹکراؤ، خوراک اور اے آئی تجزیہ",
                bodyEn = "Check two-drug safety, calculate weight-based doses, analyze 5-medicine prescriptions, and invoke deep clinical AI reasoning for complex regimens.",
                bodyUr = "دو ادویات کا ٹکراؤ چیک کریں، وزن کے مطابق خوراک نکالیں اور پیچیدہ نسخوں کا اے آئی تجزیہ حاصل کریں۔",
                badge = "CLINICAL PRECISION"
            ),
            IntroSlide(
                titleEn = "Family Reminders & Pakistan Emergency Ready",
                titleUr = "فیملی دوا یاد دہانی اور ایمرجنسی نمبرز",
                bodyEn = "Manage separate medication schedules for Ammi, Abbu, and kids with push notifications, Urdu toggle, and instant Rescue 1122 / hospital access.",
                bodyUr = "والدین اور بچوں کے لیے الگ یاد دہانی، اردو زبان اور ریسکیو 1122 و بڑے ہسپتالوں کے نمبرز ہر وقت دستیاب۔",
                badge = "FAMILY CARE"
            )
        )
    }
    var page by remember { mutableIntStateOf(0) }
    val slide = slides[page]
    val slideIcon = when (page) {
        0 -> Icons.Default.Medication
        1 -> Icons.Default.HealthAndSafety
        else -> Icons.Default.NotificationsActive
    }

    LuminousCanvasBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = slide.badge,
                    foreground = RoyalSkyBlue,
                    background = PastelSkyCard
                )
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("skip_intro_button")
                ) {
                    Text(strings.skipIntro, color = RichSapphireInk)
                }
            }

            AnimatedContent(
                targetState = page,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "intro_slide"
            ) { idx ->
                val current = slides[idx]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GlowingPillCircuitLogo(modifier = Modifier.size(144.dp))
                    Spacer(Modifier.height(20.dp))
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(HeroGradientBrush, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = slideIcon,
                                    contentDescription = null,
                                    tint = PureIceWhite
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (strings.isUrdu) current.titleUr else current.titleEn,
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepRoyalInk,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (strings.isUrdu) current.bodyUr else current.bodyEn,
                                style = MaterialTheme.typography.bodyLarge,
                                color = RichSapphireInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    slides.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .width(if (i == page) 28.dp else 8.dp)
                                .height(8.dp)
                                .background(
                                    color = if (i == page) RoyalSkyBlue else OutlinePastelBlue,
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                PrimaryAthleticButton(
                    text = if (page < slides.lastIndex) strings.nextLabel else strings.getStartedLabel,
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("intro_continue_button"),
                    onClick = {
                        if (page < slides.lastIndex) page++ else onComplete()
                    }
                )
            }
        }
    }
}
