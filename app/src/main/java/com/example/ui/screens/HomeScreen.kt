package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.MedicineEntity
import com.example.localization.AppStrings
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ActiveGreenContainer
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AthleticPullToRefreshBox
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyanAzure
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.HeroBannerCard
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.LuxurySectionHeader
import com.example.ui.theme.NumericBadgeTextStyle
import com.example.ui.theme.OfflineStatusBanner
import com.example.ui.theme.OrchidLavender
import com.example.ui.theme.OutlinePastelBlue
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.QuickAccessCard
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.ui.theme.SoftSlateInk
import com.example.ui.theme.StatusPill
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.updater.UpdateAvailableBanner
import com.example.updater.UpdateUiState
import com.example.utils.PakistaniHealthData
import com.example.utils.VoiceSearchController
import com.example.utils.WhatsAppHelper

enum class ClinicalToolTab {
    SYMPTOMS, INTERACTIONS, DOSE_CALC, PRESCRIPTION
}

@Composable
fun HomeScreen(
    medicines: List<MedicineEntity>,
    isOnline: Boolean,
    isRefreshing: Boolean,
    updateState: UpdateUiState,
    strings: AppStrings,
    onRefresh: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
    onOpenMedicine: (MedicineEntity) -> Unit,
    onOpenClinicalTool: (ClinicalToolTab) -> Unit,
    onOpenEmergencyModal: () -> Unit,
    onOpenAiModal: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var voiceError by remember { mutableStateOf<String?>(null) }

    val voiceController = remember {
        VoiceSearchController(
            context = context,
            onResult = { spoken ->
                searchQuery = spoken
                voiceError = null
            },
            onListeningChanged = { isListening = it },
            onError = { err -> voiceError = err }
        )
    }

    DisposableEffect(Unit) {
        onDispose { voiceController.stop() }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening(strings.isUrdu)
        } else {
            voiceError = if (strings.isUrdu) "مائیکروفون کی اجازت درکار ہے" else "Microphone permission required for voice search."
        }
    }

    val suggestions = remember(searchQuery, medicines) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) emptyList()
        else medicines.filter {
            it.brandNames.lowercase().contains(q) ||
                it.genericName.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.usedFor.lowercase().contains(q)
        }.take(6)
    }

    val mostSearched = remember(medicines) {
        medicines.sortedByDescending { it.searchCount }.take(8)
    }
    val rxCount = remember(medicines) { medicines.count { it.prescriptionRequired } }
    val otcCount = remember(medicines) { (medicines.size - rxCount).coerceAtLeast(0) }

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
            // Optional Update Banner
            if (updateState is UpdateUiState.UpdateAvailable && updateState.showHomeBanner) {
                item {
                    UpdateAvailableBanner(
                        release = updateState.release,
                        onOpenDetails = onOpenUpdateDialog,
                        onDismiss = onDismissUpdateBanner
                    )
                }
            }

            // Luminous Animated Hero Banner Card
            item {
                HeroBannerCard(
                    title = strings.appName,
                    subtitle = strings.tagline,
                    totalMedsCount = medicines.size,
                    otcCount = otcCount,
                    rxCount = rxCount,
                    badgeText = strings.offlineReadyBadge
                )
            }

            // Medicine Search + Autocomplete + Voice Mic
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            voiceError = null
                        },
                        placeholder = {
                            Text(
                                text = if (isListening) strings.voiceListening else strings.searchPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isListening) RoyalSkyBlue else SoftSlateInk
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = RoyalSkyBlue
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear search",
                                            tint = RichSapphireInk
                                        )
                                    }
                                }
                                IconButton(
                                    modifier = Modifier.testTag("voice_search_button"),
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            voiceController.startListening(strings.isUrdu)
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice search",
                                        tint = if (isListening) AlertCoral else OrchidLavender
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureIceWhite,
                            unfocusedContainerColor = PureIceWhite,
                            focusedBorderColor = RoyalSkyBlue,
                            unfocusedBorderColor = OutlinePastelBlue,
                            focusedTextColor = DeepRoyalInk,
                            unfocusedTextColor = DeepRoyalInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_medicine_search_input")
                    )

                    if (voiceError != null) {
                        Text(
                            text = voiceError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber
                        )
                    }

                    AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            suggestions.forEach { med ->
                                CyberCard(
                                    onClick = { onOpenMedicine(med) },
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = med.brandNames,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = DeepRoyalInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${med.genericName} • ${med.category}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = RoyalSkyBlue
                                            )
                                        }
                                        IconButton(
                                            onClick = { WhatsAppHelper.shareMedicine(context, med, strings.isUrdu) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Share via WhatsApp",
                                                tint = WhatsAppGreen
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (strings.isUrdu) med.usedForUr else med.usedFor,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RichSapphireInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = if (med.prescriptionRequired) strings.rxRequired else strings.otcSafe,
                                            foreground = if (med.prescriptionRequired) WarningAmber else ActiveGreen,
                                            background = if (med.prescriptionRequired) WarningAmberContainer else ActiveGreenContainer
                                        )
                                        StatusPill(
                                            text = "★ ${med.rating}",
                                            foreground = RoyalSkyBlue,
                                            background = PastelSkyCard
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Offline / Online Status Banner
            item {
                OfflineStatusBanner(
                    isOnline = isOnline,
                    medCount = medicines.size
                )
            }

            // Clinical Toolkit QuickAccess Bento Grid
            item {
                LuxurySectionHeader(title = strings.quickTools, accentColor = RoyalSkyBlue)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessCard(
                            title = strings.symptomSearchTitle,
                            subtitle = "Body map & text",
                            icon = Icons.Default.AccessibilityNew,
                            accentColor = CyanAzure,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_symptom_card"),
                            onClick = { onOpenClinicalTool(ClinicalToolTab.SYMPTOMS) }
                        )
                        QuickAccessCard(
                            title = strings.interactionCheckerTitle,
                            subtitle = "2-drug safety",
                            icon = Icons.Default.CompareArrows,
                            accentColor = AlertCoral,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_interaction_card"),
                            onClick = { onOpenClinicalTool(ClinicalToolTab.INTERACTIONS) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessCard(
                            title = strings.doseCalculatorTitle,
                            subtitle = "Age & weight mg/kg",
                            icon = Icons.Default.Calculate,
                            accentColor = ActiveGreen,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_dose_card"),
                            onClick = { onOpenClinicalTool(ClinicalToolTab.DOSE_CALC) }
                        )
                        QuickAccessCard(
                            title = strings.prescriptionAnalyzerTitle,
                            subtitle = "4–5 meds table",
                            icon = Icons.Default.ListAlt,
                            accentColor = OrchidLavender,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_prescription_card"),
                            onClick = { onOpenClinicalTool(ClinicalToolTab.PRESCRIPTION) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessCard(
                            title = strings.aiPharmacistTitle,
                            subtitle = "High-thinking mode",
                            icon = Icons.Default.Psychology,
                            accentColor = RoyalSkyBlue,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_ai_card"),
                            onClick = onOpenAiModal
                        )
                        QuickAccessCard(
                            title = strings.emergencyHelplinesTitle,
                            subtitle = "1122 • Hospitals",
                            icon = Icons.Default.Emergency,
                            accentColor = WarningAmber,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_emergency_card"),
                            onClick = onOpenEmergencyModal
                        )
                    }
                }
            }

            // Most Searched Medicines Horizontal Strip
            if (mostSearched.isNotEmpty()) {
                item {
                    LuxurySectionHeader(title = strings.mostSearchedTitle, accentColor = CyanAzure)
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        items(mostSearched, key = { it.id }) { med ->
                            CyberCard(
                                onClick = { onOpenMedicine(med) },
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier.width(214.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = med.category,
                                        foreground = InfoCyan,
                                        background = InfoCyanContainer
                                    )
                                    Text(
                                        text = "★ ${med.rating}",
                                        style = NumericBadgeTextStyle,
                                        color = WarningAmber
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = med.brandNames.substringBefore(",").trim(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepRoyalInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = med.genericName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalSkyBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (strings.isUrdu) med.usedForUr else med.usedFor,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RichSapphireInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Daily Health Tips Feed
            item {
                LuxurySectionHeader(title = strings.healthTipsTitle, accentColor = OrchidLavender)
            }

            items(PakistaniHealthData.healthTips, key = { it.id }) { tip ->
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = tip.tag,
                            foreground = OrchidLavender,
                            background = PastelSkyCard
                        )
                        Text(
                            text = tip.readTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftSlateInk
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (strings.isUrdu) tip.titleUr else tip.titleEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DeepRoyalInk
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (strings.isUrdu) tip.bodyUr else tip.bodyEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RichSapphireInk
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
