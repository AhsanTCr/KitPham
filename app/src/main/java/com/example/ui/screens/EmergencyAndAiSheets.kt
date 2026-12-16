package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.remote.AiAnalysisState
import com.example.localization.AppStrings
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.CyberCard
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.OutlinePastelBlue
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PrimaryAthleticButton
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.ui.theme.StatusPill
import com.example.utils.PakistaniHealthData
import com.example.utils.WhatsAppHelper
import com.example.viewmodel.KitPhamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyContactsSheet(
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureIceWhite,
        contentColor = DeepRoyalInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Emergency,
                        contentDescription = null,
                        tint = AlertCoral
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.emergencyHelplinesTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DeepRoyalInk
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = RichSapphireInk)
                }
            }

            HorizontalDivider(thickness = 1.dp, color = OutlinePastelBlue)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(PakistaniHealthData.emergencyContacts) { contact ->
                    CyberCard(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusPill(
                                    text = contact.category,
                                    foreground = AlertCoral,
                                    background = AlertCoralContainer
                                )
                                Text(
                                    text = if (strings.isUrdu) contact.nameUr else contact.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepRoyalInk
                                )
                                Text(
                                    text = "${contact.city} • ${contact.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RichSapphireInk
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = { WhatsAppHelper.dialEmergency(context, contact.phone) },
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AlertCoral,
                                    contentColor = PureIceWhite
                                )
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Dial ${contact.phone}", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Dial")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiClinicalThinkingSheet(
    aiState: AiAnalysisState,
    strings: AppStrings,
    viewModel: KitPhamViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var prompt by remember { mutableStateOf("") }

    val quickPrompts = remember(strings.isUrdu) {
        if (strings.isUrdu) {
            listOf(
                "بلڈ پریشر کی دوا کونکور اور شوگر کی دوا گلوکوفیج کے ساتھ درد کی محفوظ دوا کون سی ہے؟",
                "ڈینگی بخار میں کون سی دوائیاں ہرگز نہیں لینی چاہئیں اور پیناڈول کی خوراک کیا ہے؟",
                "معدے کی تیزابیت میں رائزک بمقابلہ پینٹولوک دل کے مریضوں کے لیے کون بہتر ہے؟"
            )
        } else {
            listOf(
                "Safe fever and pain option for a Pakistani patient taking Ascard 75mg and Plavix?",
                "Compare Risek (Omeprazole) vs Pantoloc (Pantoprazole) for cardiac stent patients.",
                "How to manage pediatric acute diarrhea in Pakistan using Nimkol ORS and Zincat?"
            )
        }
    }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = RoyalSkyBlue)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.aiPharmacistTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DeepRoyalInk
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = RichSapphireInk)
                }
            }

            HorizontalDivider(thickness = 1.dp, color = OutlinePastelBlue)

            Text(
                text = "Powered by deep clinical reasoning for complex Pakistani drug interactions, renal/hepatic cautions, and alternatives.",
                style = MaterialTheme.typography.bodySmall,
                color = RichSapphireInk
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPrompts) { sample ->
                    val selected = prompt == sample
                    FilterChip(
                        selected = selected,
                        onClick = { prompt = sample },
                        label = {
                            Text(
                                text = sample.take(44) + if (sample.length > 44) "..." else "",
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PastelSkyCard,
                            selectedLabelColor = RoyalSkyBlue,
                            containerColor = PureIceWhite,
                            labelColor = RichSapphireInk
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = OutlinePastelBlue,
                            selectedBorderColor = RoyalSkyBlue
                        )
                    )
                }
            }

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Ask clinical pharmacology question...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureIceWhite,
                    unfocusedContainerColor = PureIceWhite,
                    focusedBorderColor = RoyalSkyBlue,
                    unfocusedBorderColor = OutlinePastelBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_clinical_prompt_input")
            )

            PrimaryAthleticButton(
                text = strings.askAiDeepThinkingBtn,
                icon = Icons.Default.Psychology,
                enabled = prompt.isNotBlank() && aiState !is AiAnalysisState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_clinical_submit_button"),
                onClick = { viewModel.askDeepClinicalAi(prompt) }
            )

            if (aiState !is AiAnalysisState.Idle) {
                AiClinicalInlineCard(
                    aiState = aiState,
                    onClear = { viewModel.resetAiState() }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
