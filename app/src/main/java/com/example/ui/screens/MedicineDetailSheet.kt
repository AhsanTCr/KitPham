package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.KitPhamDatabase
import com.example.data.local.MedicineEntity
import com.example.data.local.UserRatingEntity
import com.example.localization.AppStrings
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ActiveGreenContainer
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.CyberCard
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.OrchidLavender
import com.example.ui.theme.OutlinePastelBlue
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PrimaryAthleticButton
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.ui.theme.SecondaryAthleticButton
import com.example.ui.theme.SoftSlateInk
import com.example.ui.theme.StatusPill
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.utils.WhatsAppHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicineDetailSheet(
    medicine: MedicineEntity,
    existingUserRating: UserRatingEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onRateMedicine: (Int, String) -> Unit,
    onCreateReminder: (MedicineEntity) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val interactions = remember(medicine.interactionsJson) {
        KitPhamDatabase.parseInteractions(medicine.interactionsJson)
    }
    var selectedStars by remember(medicine.id, existingUserRating) {
        mutableIntStateOf(existingUserRating?.rating ?: 5)
    }
    var reviewNote by remember(medicine.id, existingUserRating) {
        mutableStateOf(existingUserRating?.note.orEmpty())
    }
    var ratingSavedBanner by remember(medicine.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureIceWhite,
        contentColor = DeepRoyalInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medicine.genericName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepRoyalInk
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${strings.brandNamesLabel}: ${medicine.brandNames}",
                        style = MaterialTheme.typography.titleSmall,
                        color = RoyalSkyBlue
                    )
                    Text(
                        text = medicine.manufacturer,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftSlateInk
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close details",
                        tint = RichSapphireInk
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = medicine.category,
                    foreground = OrchidLavender,
                    background = PastelSkyCard
                )
                StatusPill(
                    text = if (medicine.prescriptionRequired) strings.rxRequired else strings.otcSafe,
                    foreground = if (medicine.prescriptionRequired) WarningAmber else ActiveGreen,
                    background = if (medicine.prescriptionRequired) WarningAmberContainer else ActiveGreenContainer
                )
                StatusPill(
                    text = "★ ${medicine.rating} (${medicine.ratingCount})",
                    foreground = InfoCyan,
                    background = InfoCyanContainer
                )
            }

            HorizontalDivider(thickness = 1.dp, color = OutlinePastelBlue)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryAthleticButton(
                    text = strings.shareWhatsApp,
                    icon = Icons.Default.Share,
                    containerColor = WhatsAppGreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("whatsapp_share_button"),
                    onClick = { WhatsAppHelper.shareMedicine(context, medicine, strings.isUrdu) }
                )

                SecondaryAthleticButton(
                    text = strings.setReminder,
                    icon = Icons.Default.AlarmAdd,
                    accentColor = RoyalSkyBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detail_set_reminder_button"),
                    onClick = { onCreateReminder(medicine) }
                )
            }

            DetailSectionCard(
                title = strings.usedForLabel,
                body = if (strings.isUrdu) "${medicine.usedForUr}\n(${medicine.usedFor})" else medicine.usedFor,
                accent = RoyalSkyBlue
            )

            DetailSectionCard(
                title = strings.recommendedDoseLabel,
                body = medicine.recommendedDose,
                accent = ActiveGreen
            )

            DetailSectionCard(
                title = strings.sideEffectsLabel,
                body = medicine.sideEffects,
                accent = WarningAmber
            )

            CyberCard(
                containerColor = AlertCoralContainer.copy(alpha = 0.45f),
                borderColor = AlertCoral.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AlertCoral,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${strings.warningsLabel} (${medicine.warningCount})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AlertCoral
                    )
                }
                Spacer(Modifier.height(6.dp))
                medicine.warningList.forEach { warn ->
                    Text(
                        text = "• $warn",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepRoyalInk
                    )
                }
            }

            CyberCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = InfoCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.storageLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InfoCyan
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = medicine.storage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RichSapphireInk
                )
            }

            if (interactions.isNotEmpty()) {
                CyberCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Medication,
                            contentDescription = null,
                            tint = OrchidLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.interactionsLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OrchidLavender
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    interactions.forEach { item ->
                        val (sevFg, sevBg) = when (item.severity.uppercase()) {
                            "HIGH" -> AlertCoral to AlertCoralContainer
                            "MODERATE" -> WarningAmber to WarningAmberContainer
                            else -> ActiveGreen to ActiveGreenContainer
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .background(sevBg.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.target,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepRoyalInk
                                )
                                StatusPill(text = item.severity, foreground = sevFg, background = sevBg)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = RichSapphireInk
                            )
                        }
                    }
                }
            }

            // User Rating Section
            CyberCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.rateMedicineLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DeepRoyalInk
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = {
                                selectedStars = star
                                ratingSavedBanner = false
                            }
                        ) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "Rate $star stars",
                                tint = if (star <= selectedStars) WarningAmber else SoftSlateInk,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = reviewNote,
                    onValueChange = { reviewNote = it },
                    label = { Text("Optional experience note") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureIceWhite,
                        unfocusedContainerColor = PureIceWhite,
                        focusedBorderColor = RoyalSkyBlue,
                        unfocusedBorderColor = OutlinePastelBlue
                    )
                )
                Spacer(Modifier.height(10.dp))
                PrimaryAthleticButton(
                    text = if (ratingSavedBanner) "Saved ★ $selectedStars/5" else strings.submitRating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_rating_button"),
                    onClick = {
                        onRateMedicine(selectedStars, reviewNote)
                        ratingSavedBanner = true
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    body: String,
    accent: Color
) {
    CyberCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = RichSapphireInk
        )
    }
}
