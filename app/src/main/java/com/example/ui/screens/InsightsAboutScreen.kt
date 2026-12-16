package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.MedicineEntity
import com.example.data.remote.AuthManager
import com.example.data.remote.authStateFlow
import com.example.localization.AppStrings
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ActiveGreenContainer
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.AthleticPullToRefreshBox
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyanAzure
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.LuxurySectionHeader
import com.example.ui.theme.NumericBadgeTextStyle
import com.example.ui.theme.OrchidLavender
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PrimaryAthleticButton
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.ui.theme.SecondaryAthleticButton
import com.example.ui.theme.SoftSlateInk
import com.example.ui.theme.StatusPill
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.updater.AppConfig
import com.example.updater.UpdateUiState
import com.example.utils.WhatsAppHelper
import com.example.viewmodel.KitPhamStats
import com.example.viewmodel.KitPhamViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private val PIE_PALETTE = listOf(
    RoyalSkyBlue,
    CyanAzure,
    OrchidLavender,
    ActiveGreen,
    WarningAmber,
    AlertCoral,
    InfoCyan
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsAboutScreen(
    stats: KitPhamStats,
    syncMessage: String?,
    updateState: UpdateUiState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    strings: AppStrings,
    viewModel: KitPhamViewModel,
    onOpenMedicine: (MedicineEntity) -> Unit,
    onOpenEmergencyModal: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    AthleticPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                LuxurySectionHeader(
                    title = "${strings.insightsTitle} (${stats.totalMedicines})",
                    accentColor = RoyalSkyBlue
                )
            }

            // KPI Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        label = strings.totalMedicinesLabel,
                        value = "${stats.totalMedicines}",
                        accent = RoyalSkyBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        label = "Rx Only",
                        value = "${stats.rxCount}",
                        accent = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        label = "OTC Safe",
                        value = "${stats.otcCount}",
                        accent = ActiveGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Prescription vs Non-Prescription Donut Chart
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.rxVsOtcLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DeepRoyalInk
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val total = (stats.rxCount + stats.otcCount).coerceAtLeast(1)
                            val rxSweep = (stats.rxCount.toFloat() / total) * 360f
                            val otcSweep = 360f - rxSweep
                            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                val stroke = Stroke(width = 24f, cap = StrokeCap.Butt)
                                drawArc(
                                    color = WarningAmber,
                                    startAngle = -90f,
                                    sweepAngle = rxSweep,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    color = ActiveGreen,
                                    startAngle = -90f + rxSweep,
                                    sweepAngle = otcSweep,
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${stats.totalMedicines}",
                                    style = NumericBadgeTextStyle,
                                    color = DeepRoyalInk
                                )
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftSlateInk
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val total = stats.totalMedicines.coerceAtLeast(1)
                            val rxPct = (stats.rxCount * 100) / total
                            val otcPct = 100 - rxPct
                            LegendDotRow(
                                color = WarningAmber,
                                label = "Prescription (Rx)",
                                value = "${stats.rxCount} ($rxPct%)"
                            )
                            LegendDotRow(
                                color = ActiveGreen,
                                label = "Non-Prescription (OTC)",
                                value = "${stats.otcCount} ($otcPct%)"
                            )
                        }
                    }
                }
            }

            // Category Distribution Pie Chart
            if (stats.categoryCounts.isNotEmpty()) {
                item {
                    val topCategories = remember(stats.categoryCounts) {
                        val top6 = stats.categoryCounts.take(6)
                        val restSum = stats.categoryCounts.drop(6).sumOf { it.second }
                        if (restSum > 0) top6 + ("Others" to restSum) else top6
                    }
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.categoryDistLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepRoyalInk
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Canvas(modifier = Modifier.size(136.dp).padding(6.dp)) {
                                val total = topCategories.sumOf { it.second }.coerceAtLeast(1).toFloat()
                                var start = -90f
                                topCategories.forEachIndexed { idx, (_, count) ->
                                    val sweep = (count / total) * 360f
                                    drawArc(
                                        color = PIE_PALETTE[idx % PIE_PALETTE.size],
                                        startAngle = start,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = Offset.Zero,
                                        size = Size(size.width, size.height)
                                    )
                                    start += sweep
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                topCategories.forEachIndexed { idx, (cat, count) ->
                                    LegendDotRow(
                                        color = PIE_PALETTE[idx % PIE_PALETTE.size],
                                        label = cat,
                                        value = "$count"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Most Searched Medicines Ranking
            if (stats.mostSearched.isNotEmpty()) {
                item {
                    val maxSearches = stats.mostSearched.first().searchCount.coerceAtLeast(1).toFloat()
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.mostSearchedTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepRoyalInk
                        )
                        Spacer(Modifier.height(10.dp))
                        stats.mostSearched.take(6).forEachIndexed { idx, med ->
                            Column(
                                modifier = Modifier.padding(bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${med.brandNames.substringBefore(",")} (${med.genericName})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepRoyalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${med.searchCount}",
                                        style = NumericBadgeTextStyle,
                                        color = RoyalSkyBlue
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (med.searchCount / maxSearches).coerceIn(0.05f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = RoyalSkyBlue,
                                    trackColor = PastelSkyCard
                                )
                            }
                        }
                    }
                }
            }

            // Most Dangerous Medicines (Highest Warning Counts)
            if (stats.highestWarningMedicines.isNotEmpty()) {
                item {
                    LuxurySectionHeader(title = strings.dangerousMedsLabel, accentColor = AlertCoral)
                }
                item {
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            stats.highestWarningMedicines.take(6).forEach { med ->
                                CyberCard(
                                    onClick = { onOpenMedicine(med) },
                                    contentPadding = PaddingValues(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = AlertCoral,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "${med.brandNames.substringBefore(",")} • ${med.genericName}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = DeepRoyalInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = med.warningList.firstOrNull().orEmpty(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = RichSapphireInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        StatusPill(
                                            text = "${med.warningCount} Warn",
                                            foreground = AlertCoral,
                                            background = AlertCoralContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Play-Compliant GitHub Releases Updater Card
            item {
                CyberCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = RoyalSkyBlue)
                            Text(
                                text = "App Updates",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepRoyalInk
                            )
                        }
                        StatusPill(
                            text = "v${AppConfig.INSTALLED_VERSION} (${AppConfig.INSTALLED_BUILD_NUMBER})",
                            foreground = InfoCyan,
                            background = InfoCyanContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Checks ${AppConfig.GITHUB_RELEASES_REPO} releases securely and opens updates in your browser.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RichSapphireInk
                    )

                    when (updateState) {
                        is UpdateUiState.Checking -> {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Checking GitHub Releases...", style = MaterialTheme.typography.bodySmall, color = RoyalSkyBlue)
                            }
                        }
                        is UpdateUiState.UpToDate -> {
                            Spacer(Modifier.height(8.dp))
                            Text(updateState.message, style = MaterialTheme.typography.bodySmall, color = ActiveGreen)
                        }
                        is UpdateUiState.UpdateAvailable -> {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "New version v${updateState.release.versionName} available!",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = WarningAmber
                            )
                        }
                        is UpdateUiState.Error -> {
                            Spacer(Modifier.height(8.dp))
                            Text(updateState.message, style = MaterialTheme.typography.bodySmall, color = AlertCoral)
                        }
                        UpdateUiState.Idle -> Unit
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryAthleticButton(
                            text = "Check for Updates",
                            icon = Icons.Default.SystemUpdate,
                            enabled = updateState !is UpdateUiState.Checking,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("check_updates_button"),
                            onClick = { viewModel.checkUpdatesManually() }
                        )
                        SecondaryAthleticButton(
                            text = "Releases",
                            icon = Icons.AutoMirrored.Filled.OpenInNew,
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("open_releases_browser_button"),
                            onClick = { viewModel.openExternalUpdateBrowser(context) }
                        )
                    }
                }
            }

            // Optional Google Sign-In & Cloud Backup
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (currentUser != null) Icons.Default.CloudDone else Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = if (currentUser != null) ActiveGreen else RoyalSkyBlue
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.optionalSyncTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepRoyalInk
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (currentUser != null) {
                            "Signed in as ${currentUser?.displayName ?: currentUser?.email ?: "Google User"}. Reminders & ratings can sync securely."
                        } else {
                            "Core offline features work without login. Optionally sign in with Google to back up family reminders and ratings."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = RichSapphireInk
                    )

                    if (authError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(authError!!, style = MaterialTheme.typography.bodySmall, color = AlertCoral)
                    }
                    if (syncMessage != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(syncMessage, style = MaterialTheme.typography.bodySmall, color = ActiveGreen)
                    }

                    Spacer(Modifier.height(10.dp))
                    if (currentUser == null) {
                        PrimaryAthleticButton(
                            text = if (authLoading) "Signing in..." else strings.signInGoogle,
                            icon = Icons.Default.Person,
                            enabled = !authLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_sign_in_button"),
                            onClick = {
                                authError = null
                                authLoading = true
                                AuthManager.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        authLoading = false
                                        viewModel.syncAccountNow(
                                            Firebase.auth.currentUser?.displayName ?: "KitPham User"
                                        )
                                    },
                                    onAuthError = { msg ->
                                        authLoading = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        authLoading = false
                                    },
                                    scope = scope
                                )
                            }
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PrimaryAthleticButton(
                                text = "Sync Now",
                                icon = Icons.Default.CloudSync,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sync_now_button"),
                                onClick = {
                                    viewModel.syncAccountNow(
                                        currentUser?.displayName ?: "KitPham User"
                                    )
                                }
                            )
                            SecondaryAthleticButton(
                                text = strings.signOutLabel,
                                icon = Icons.Default.Logout,
                                accentColor = AlertCoral,
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("sign_out_button"),
                                onClick = {
                                    AuthManager.signOut(credentialManager, scope) {
                                        viewModel.clearSyncMessage()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Quick Pakistan Emergency Helplines Launcher
            item {
                CyberCard(
                    onClick = onOpenEmergencyModal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("insights_emergency_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(AlertCoralContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Emergency, contentDescription = null, tint = AlertCoral)
                            }
                            Column {
                                Text(
                                    text = strings.emergencyHelplinesTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepRoyalInk
                                )
                                Text(
                                    text = "Rescue 1122 • Edhi 115 • Poison Control • Hospitals",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RichSapphireInk
                                )
                            }
                        }
                        StatusPill(
                            text = "1122",
                            foreground = AlertCoral,
                            background = AlertCoralContainer
                        )
                    }
                }
            }

            // About KitPham Page Card
            item {
                LuxurySectionHeader(title = strings.aboutTitle, accentColor = OrchidLavender)
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_about_emblem_1797430871532),
                            contentDescription = "KitPham Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "KitPham Pakistan",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepRoyalInk
                            )
                            Text(
                                text = strings.developerCredit,
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalSkyBlue
                            )
                            Text(
                                text = "v${AppConfig.INSTALLED_VERSION} (${AppConfig.INSTALLED_BUILD_NUMBER}) • Offline + AI Logic",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftSlateInk
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Built by Ahsan to empower families, students, and healthcare seekers across Pakistan with instant offline medicine safety, Urdu accessibility, smart dosing, and clinical AI decision support.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RichSapphireInk
                    )

                    Spacer(Modifier.height(14.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryAthleticButton(
                            text = "Email Ahsan",
                            icon = Icons.Default.Email,
                            accentColor = OrchidLavender,
                            onClick = { WhatsAppHelper.openUrl(context, "mailto:ahsan.kitpham@gmail.com") }
                        )
                        SecondaryAthleticButton(
                            text = "WhatsApp",
                            icon = Icons.Default.Share,
                            accentColor = WhatsAppGreen,
                            onClick = {
                                WhatsAppHelper.openWhatsAppChat(
                                    context,
                                    "923000000000",
                                    "Assalam-o-Alaikum Ahsan, reaching out regarding KitPham!"
                                )
                            }
                        )
                        SecondaryAthleticButton(
                            text = "Website",
                            icon = Icons.Default.Language,
                            accentColor = CyanAzure,
                            onClick = { WhatsAppHelper.openUrl(context, "https://kitpham.pk") }
                        )
                        SecondaryAthleticButton(
                            text = "GitHub",
                            icon = Icons.Default.Code,
                            accentColor = RoyalSkyBlue,
                            onClick = { WhatsAppHelper.openUrl(context, "https://github.com/${AppConfig.GITHUB_RELEASES_REPO}") }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    CyberCard(
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Text(
            text = value,
            style = NumericBadgeTextStyle.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize),
            color = accent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = RichSapphireInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LegendDotRow(
    color: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = RichSapphireInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = NumericBadgeTextStyle,
            color = DeepRoyalInk
        )
    }
}
