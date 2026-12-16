package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MedicineEntity
import com.example.data.remote.AiAnalysisState
import com.example.localization.AppStrings
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ActiveGreenContainer
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyanAzure
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.EmptyStateView
import com.example.ui.theme.HeroGradientBrush
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.LuxurySectionHeader
import com.example.ui.theme.NumericBadgeTextStyle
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
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.viewmodel.DoseCalculationResult
import com.example.viewmodel.InteractionCheckResult
import com.example.viewmodel.KitPhamViewModel
import com.example.viewmodel.PrescriptionAnalysisResult
import com.example.viewmodel.SafetyStatus
import kotlin.math.hypot

@Composable
fun ToolsHubScreen(
    medicines: List<MedicineEntity>,
    initialTab: ClinicalToolTab,
    aiState: AiAnalysisState,
    strings: AppStrings,
    viewModel: KitPhamViewModel,
    onOpenMedicine: (MedicineEntity) -> Unit
) {
    var activeTab by remember { mutableStateOf(initialTab) }

    LaunchedEffect(initialTab) {
        activeTab = initialTab
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ToolTabChip(
                    selected = activeTab == ClinicalToolTab.SYMPTOMS,
                    label = strings.symptomSearchTitle,
                    icon = Icons.Default.AccessibilityNew,
                    testTag = "tab_symptoms",
                    onClick = { activeTab = ClinicalToolTab.SYMPTOMS }
                )
            }
            item {
                ToolTabChip(
                    selected = activeTab == ClinicalToolTab.INTERACTIONS,
                    label = strings.interactionCheckerTitle,
                    icon = Icons.Default.CompareArrows,
                    testTag = "tab_interactions",
                    onClick = { activeTab = ClinicalToolTab.INTERACTIONS }
                )
            }
            item {
                ToolTabChip(
                    selected = activeTab == ClinicalToolTab.DOSE_CALC,
                    label = strings.doseCalculatorTitle,
                    icon = Icons.Default.Calculate,
                    testTag = "tab_dose_calc",
                    onClick = { activeTab = ClinicalToolTab.DOSE_CALC }
                )
            }
            item {
                ToolTabChip(
                    selected = activeTab == ClinicalToolTab.PRESCRIPTION,
                    label = strings.prescriptionAnalyzerTitle,
                    icon = Icons.Default.ListAlt,
                    testTag = "tab_prescription",
                    onClick = { activeTab = ClinicalToolTab.PRESCRIPTION }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when (activeTab) {
            ClinicalToolTab.SYMPTOMS -> SymptomSearchPane(
                medicines = medicines,
                strings = strings,
                onOpenMedicine = onOpenMedicine
            )
            ClinicalToolTab.INTERACTIONS -> InteractionCheckerPane(
                medicines = medicines,
                aiState = aiState,
                strings = strings,
                viewModel = viewModel
            )
            ClinicalToolTab.DOSE_CALC -> DoseCalculatorPane(
                medicines = medicines,
                strings = strings,
                viewModel = viewModel
            )
            ClinicalToolTab.PRESCRIPTION -> PrescriptionAnalyzerPane(
                aiState = aiState,
                strings = strings,
                viewModel = viewModel,
                onOpenMedicine = onOpenMedicine
            )
        }
    }
}

@Composable
private fun ToolTabChip(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (selected) PureIceWhite else RoyalSkyBlue
            )
        },
        label = { Text(label, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = RoyalSkyBlue,
            selectedLabelColor = PureIceWhite,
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

private data class BodyZoneMeta(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val normX: Float,
    val normY: Float
)

private val BODY_ZONES = listOf(
    BodyZoneMeta("Head", "Head & Migraine", "سر اور دماغ", 0.50f, 0.14f),
    BodyZoneMeta("ENT", "ENT & Throat", "ناک، کان، گلا", 0.50f, 0.25f),
    BodyZoneMeta("Chest", "Chest & Heart", "سینہ، دل، پھیپھڑے", 0.50f, 0.40f),
    BodyZoneMeta("Stomach", "Stomach & Gut", "معدہ اور پیٹ", 0.50f, 0.55f),
    BodyZoneMeta("Joints", "Joints & Muscle", "جوڑ اور پٹھے", 0.27f, 0.67f),
    BodyZoneMeta("Skin", "Skin & Allergy", "جلد اور الرجی", 0.74f, 0.46f),
    BodyZoneMeta("Systemic", "Fever & Systemic", "بخار اور مکمل جسم", 0.74f, 0.72f)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SymptomSearchPane(
    medicines: List<MedicineEntity>,
    strings: AppStrings,
    onOpenMedicine: (MedicineEntity) -> Unit
) {
    var symptomText by remember { mutableStateOf("") }
    var selectedZone by remember { mutableStateOf<String?>("Head") }

    val quickSymptoms = remember {
        listOf("Fever", "Headache", "Acidity", "Cough", "Allergy", "Diarrhea", "Pain", "Infection", "Blood Pressure")
    }

    val matchedMedicines = remember(medicines, symptomText, selectedZone) {
        val q = symptomText.trim().lowercase()
        medicines.filter { med ->
            val zoneOk = selectedZone == null || med.bodyZones.any { it.equals(selectedZone, ignoreCase = true) }
            val textOk = q.isBlank() ||
                med.usedFor.lowercase().contains(q) ||
                med.usedForUr.lowercase().contains(q) ||
                med.category.lowercase().contains(q) ||
                med.genericName.lowercase().contains(q) ||
                med.brandNames.lowercase().contains(q)
            zoneOk && textOk
        }.sortedByDescending { it.searchCount }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LuxurySectionHeader(
                title = strings.symptomSearchTitle,
                accentColor = CyanAzure
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.bodyMapPrompt,
                style = MaterialTheme.typography.bodySmall,
                color = RichSapphireInk
            )
        }

        // Interactive Human Body Selector Card
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerLow)
                        .border(1.dp, OutlinePastelBlue, RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val nearest = BODY_ZONES.minByOrNull { zone ->
                                    hypot(tapOffset.x - zone.normX * w, tapOffset.y - zone.normY * h)
                                }
                                if (nearest != null) {
                                    selectedZone = if (selectedZone == nearest.id) null else nearest.id
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val h = size.height
                        val bodyStroke = Stroke(width = 3.5f)
                        val bodyColor = RoyalSkyBlue.copy(alpha = 0.45f)

                        drawCircle(
                            color = bodyColor,
                            radius = h * 0.085f,
                            center = Offset(cx, h * 0.14f),
                            style = bodyStroke
                        )
                        drawLine(
                            color = bodyColor,
                            start = Offset(cx, h * 0.225f),
                            end = Offset(cx, h * 0.28f),
                            strokeWidth = 3.5f
                        )
                        drawRoundRect(
                            color = bodyColor,
                            topLeft = Offset(cx - h * 0.13f, h * 0.28f),
                            size = Size(h * 0.26f, h * 0.34f),
                            cornerRadius = CornerRadius(24f, 24f),
                            style = bodyStroke
                        )
                        drawLine(
                            color = bodyColor,
                            start = Offset(cx - h * 0.13f, h * 0.31f),
                            end = Offset(cx - h * 0.24f, h * 0.57f),
                            strokeWidth = 3.5f
                        )
                        drawLine(
                            color = bodyColor,
                            start = Offset(cx + h * 0.13f, h * 0.31f),
                            end = Offset(cx + h * 0.24f, h * 0.57f),
                            strokeWidth = 3.5f
                        )
                        drawLine(
                            color = bodyColor,
                            start = Offset(cx - h * 0.07f, h * 0.62f),
                            end = Offset(cx - h * 0.09f, h * 0.90f),
                            strokeWidth = 4f
                        )
                        drawLine(
                            color = bodyColor,
                            start = Offset(cx + h * 0.07f, h * 0.62f),
                            end = Offset(cx + h * 0.09f, h * 0.90f),
                            strokeWidth = 4f
                        )

                        BODY_ZONES.forEach { zone ->
                            val pos = Offset(size.width * zone.normX, size.height * zone.normY)
                            val isSel = selectedZone == zone.id
                            if (isSel) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(CyanAzure.copy(alpha = 0.45f), Color.Transparent),
                                        center = pos,
                                        radius = 42f
                                    ),
                                    radius = 42f,
                                    center = pos
                                )
                            }
                            drawCircle(
                                color = if (isSel) RoyalSkyBlue else OrchidLavender.copy(alpha = 0.78f),
                                radius = if (isSel) 14f else 10f,
                                center = pos
                            )
                            drawCircle(
                                color = PureIceWhite,
                                radius = 4f,
                                center = pos
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedZone == null,
                        onClick = { selectedZone = null },
                        label = { Text(strings.allCategories) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalSkyBlue,
                            selectedLabelColor = PureIceWhite,
                            containerColor = SurfaceContainerLow,
                            labelColor = RichSapphireInk
                        )
                    )
                    BODY_ZONES.forEach { zone ->
                        val isSel = selectedZone == zone.id
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedZone = if (isSel) null else zone.id },
                            label = { Text(if (strings.isUrdu) zone.labelUr else zone.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalSkyBlue,
                                selectedLabelColor = PureIceWhite,
                                containerColor = SurfaceContainerLow,
                                labelColor = RichSapphireInk
                            )
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = symptomText,
                onValueChange = { symptomText = it },
                placeholder = { Text(strings.symptomInputHint, maxLines = 1, overflow = TextOverflow.Ellipsis, color = SoftSlateInk) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalSkyBlue) },
                trailingIcon = {
                    if (symptomText.isNotEmpty()) {
                        IconButton(onClick = { symptomText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear symptom", tint = RichSapphireInk)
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
                    .testTag("symptom_text_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickSymptoms) { sym ->
                    val selected = symptomText.equals(sym, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            symptomText = if (selected) "" else sym
                        },
                        label = { Text(sym) },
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
        }

        item {
            Text(
                text = "${matchedMedicines.size} matching medicines",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalSkyBlue
            )
        }

        if (matchedMedicines.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.AccessibilityNew,
                    title = "No Medicines Found",
                    description = "Try tapping another body zone or clearing your symptom keyword.",
                    actionLabel = "Show All Zones",
                    onActionClick = {
                        selectedZone = null
                        symptomText = ""
                    }
                )
            }
        } else {
            items(matchedMedicines.take(40), key = { it.id }) { med ->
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
                        Text(
                            text = "${med.brandNames.substringBefore(",")} (${med.genericName})",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepRoyalInk,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusPill(
                            text = med.category,
                            foreground = OrchidLavender,
                            background = PastelSkyCard
                        )
                    }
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

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun InteractionCheckerPane(
    medicines: List<MedicineEntity>,
    aiState: AiAnalysisState,
    strings: AppStrings,
    viewModel: KitPhamViewModel
) {
    var medAQuery by remember { mutableStateOf("Risek") }
    var medBQuery by remember { mutableStateOf("Plavix") }
    var result by remember { mutableStateOf<InteractionCheckResult?>(null) }

    val suggestionsA = remember(medAQuery, medicines) {
        val q = medAQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else medicines.filter {
            it.genericName.lowercase().contains(q) || it.brandNames.lowercase().contains(q)
        }.take(4)
    }

    val suggestionsB = remember(medBQuery, medicines) {
        val q = medBQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else medicines.filter {
            it.genericName.lowercase().contains(q) || it.brandNames.lowercase().contains(q)
        }.take(4)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LuxurySectionHeader(
                title = strings.interactionCheckerTitle,
                accentColor = AlertCoral
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Compare two Pakistani medicines for safety risks",
                style = MaterialTheme.typography.bodySmall,
                color = RichSapphireInk
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetPairChip("Risek + Plavix (Unsafe)") {
                    medAQuery = "Risek"
                    medBQuery = "Plavix"
                    result = viewModel.checkInteraction("Risek", "Plavix")
                }
                PresetPairChip("Brufen + Ascard (Unsafe)") {
                    medAQuery = "Brufen"
                    medBQuery = "Ascard"
                    result = viewModel.checkInteraction("Brufen", "Ascard")
                }
                PresetPairChip("Panadol + Augmentin (Safe)") {
                    medAQuery = "Panadol"
                    medBQuery = "Augmentin"
                    result = viewModel.checkInteraction("Panadol", "Augmentin")
                }
            }
        }

        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = medAQuery,
                    onValueChange = { medAQuery = it },
                    label = { Text(strings.firstMedicineHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureIceWhite,
                        unfocusedContainerColor = PureIceWhite,
                        focusedBorderColor = RoyalSkyBlue,
                        unfocusedBorderColor = OutlinePastelBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("interaction_drug_a_input")
                )
                if (suggestionsA.isNotEmpty() && suggestionsA.none {
                        it.genericName.equals(medAQuery, true) || it.brandNames.contains(medAQuery, true)
                    }
                ) {
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(suggestionsA) { s ->
                            FilterChip(
                                selected = false,
                                onClick = { medAQuery = s.brandNames.substringBefore(",").trim() },
                                label = { Text("${s.brandNames.substringBefore(",")} (${s.genericName})") }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = medBQuery,
                    onValueChange = { medBQuery = it },
                    label = { Text(strings.secondMedicineHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureIceWhite,
                        unfocusedContainerColor = PureIceWhite,
                        focusedBorderColor = RoyalSkyBlue,
                        unfocusedBorderColor = OutlinePastelBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("interaction_drug_b_input")
                )
                if (suggestionsB.isNotEmpty() && suggestionsB.none {
                        it.genericName.equals(medBQuery, true) || it.brandNames.contains(medBQuery, true)
                    }
                ) {
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(suggestionsB) { s ->
                            FilterChip(
                                selected = false,
                                onClick = { medBQuery = s.brandNames.substringBefore(",").trim() },
                                label = { Text("${s.brandNames.substringBefore(",")} (${s.genericName})") }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                PrimaryAthleticButton(
                    text = strings.checkInteractionBtn,
                    icon = Icons.Default.CompareArrows,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("check_interaction_button"),
                    onClick = { result = viewModel.checkInteraction(medAQuery, medBQuery) }
                )
            }
        }

        val currentResult = result
        if (currentResult != null) {
            item {
                val (fg, bg, statusText, statusIcon) = when (currentResult.status) {
                    SafetyStatus.SAFE -> QuadData(ActiveGreen, ActiveGreenContainer, strings.safeLabel, Icons.Default.CheckCircle)
                    SafetyStatus.MODERATE -> QuadData(WarningAmber, WarningAmberContainer, strings.moderateLabel, Icons.Default.Warning)
                    SafetyStatus.UNSAFE -> QuadData(AlertCoral, AlertCoralContainer, strings.unsafeLabel, Icons.Default.Dangerous)
                }
                CyberCard(
                    containerColor = bg.copy(alpha = 0.5f),
                    borderColor = fg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusText,
                            tint = fg,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = fg
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = currentResult.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = DeepRoyalInk
                    )
                    Spacer(Modifier.height(6.dp))
                    currentResult.details.forEach { detail ->
                        Text(
                            text = "• $detail",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RichSapphireInk
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SecondaryAthleticButton(
                        text = strings.askAiDeepThinkingBtn,
                        icon = Icons.Default.Psychology,
                        accentColor = OrchidLavender,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("interaction_ai_button"),
                        onClick = {
                            val langHint = if (strings.isUrdu) "Respond in Urdu." else "Respond in English."
                            viewModel.askDeepClinicalAi(
                                "Evaluate the clinical drug-drug interaction between '$medAQuery' and '$medBQuery' as commonly dispensed in Pakistan. " +
                                    "Include mechanism, severity, monitoring parameters, and safer Pakistani alternative brands if unsafe. $langHint"
                            )
                        }
                    )
                }
            }
        }

        if (aiState !is AiAnalysisState.Idle) {
            item {
                AiClinicalInlineCard(aiState = aiState, onClear = { viewModel.resetAiState() })
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

private data class QuadData<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun PresetPairChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = PureIceWhite,
        border = BorderStroke(1.dp, OutlinePastelBlue)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = RoyalSkyBlue,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DoseCalculatorPane(
    medicines: List<MedicineEntity>,
    strings: AppStrings,
    viewModel: KitPhamViewModel
) {
    var medQuery by remember { mutableStateOf("Panadol") }
    var ageText by remember { mutableStateOf("6") }
    var weightText by remember { mutableStateOf("20") }
    var calcResult by remember { mutableStateOf<DoseCalculationResult?>(null) }
    var inputError by remember { mutableStateOf<String?>(null) }

    val matchingMeds = remember(medQuery, medicines) {
        val q = medQuery.trim().lowercase()
        if (q.isBlank()) medicines.take(6)
        else medicines.filter {
            it.genericName.lowercase().contains(q) || it.brandNames.lowercase().contains(q)
        }.take(6)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LuxurySectionHeader(
                title = strings.doseCalculatorTitle,
                accentColor = ActiveGreen
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Weight & age-adjusted clinical dosing calculator",
                style = MaterialTheme.typography.bodySmall,
                color = RichSapphireInk
            )
        }

        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = medQuery,
                    onValueChange = { medQuery = it },
                    label = { Text("Medicine Name (Brand or Generic)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureIceWhite,
                        unfocusedContainerColor = PureIceWhite,
                        focusedBorderColor = RoyalSkyBlue,
                        unfocusedBorderColor = OutlinePastelBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dose_medicine_input")
                )

                Spacer(Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchingMeds, key = { it.id }) { m ->
                        val shortBrand = m.brandNames.substringBefore(",").trim()
                        val selected = viewModel.findMedicineByName(medQuery)?.id == m.id
                        FilterChip(
                            selected = selected,
                            onClick = { medQuery = shortBrand },
                            label = { Text("$shortBrand (${m.genericName})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalSkyBlue,
                                selectedLabelColor = PureIceWhite,
                                containerColor = SurfaceContainerLow,
                                labelColor = RichSapphireInk
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text(strings.ageYearsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureIceWhite,
                            unfocusedContainerColor = PureIceWhite,
                            focusedBorderColor = RoyalSkyBlue,
                            unfocusedBorderColor = OutlinePastelBlue
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dose_age_input")
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text(strings.weightKgLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureIceWhite,
                            unfocusedContainerColor = PureIceWhite,
                            focusedBorderColor = RoyalSkyBlue,
                            unfocusedBorderColor = OutlinePastelBlue
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dose_weight_input")
                    )
                }

                if (inputError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = inputError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = AlertCoral
                    )
                }

                Spacer(Modifier.height(12.dp))

                PrimaryAthleticButton(
                    text = strings.calculateDoseBtn,
                    icon = Icons.Default.Calculate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculate_dose_button"),
                    onClick = {
                        val age = ageText.toDoubleOrNull()
                        val weight = weightText.toDoubleOrNull()
                        val med = viewModel.findMedicineByName(medQuery)
                        when {
                            med == null -> inputError = "Medicine not found in catalog."
                            age == null || age < 0.0 || age > 120.0 -> inputError = "Enter a valid age (0–120 years)."
                            weight == null || weight <= 0.0 || weight > 300.0 -> inputError = "Enter a valid weight (1–300 kg)."
                            else -> {
                                inputError = null
                                calcResult = viewModel.calculateDose(med, age, weight)
                            }
                        }
                    }
                )
            }
        }

        val res = calcResult
        if (res != null) {
            item {
                CyberCard(highlight = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${res.medicine.brandNames.substringBefore(",")} (${res.medicine.genericName})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoyalSkyBlue,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = "${res.ageYears}y • ${res.weightKg} kg",
                            foreground = OrchidLavender,
                            background = PastelSkyCard
                        )
                    }

                    if (res.pediatricAlert != null) {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AlertCoralContainer, RoundedCornerShape(12.dp))
                                .border(1.dp, AlertCoral.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = res.pediatricAlert,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AlertCoral
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = res.guidance,
                        style = MaterialTheme.typography.bodyLarge,
                        color = DeepRoyalInk
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PrescriptionAnalyzerPane(
    aiState: AiAnalysisState,
    strings: AppStrings,
    viewModel: KitPhamViewModel,
    onOpenMedicine: (MedicineEntity) -> Unit
) {
    val slotInputs = remember {
        mutableStateListOf("Augmentin", "Panadol", "Risek", "Rigix", "")
    }
    var analysis by remember { mutableStateOf<PrescriptionAnalysisResult?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LuxurySectionHeader(
                title = strings.prescriptionAnalyzerTitle,
                accentColor = OrchidLavender
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Enter 4–5 prescription medicines to map conditions & safety",
                style = MaterialTheme.typography.bodySmall,
                color = RichSapphireInk
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetPairChip("ENT + Fever Rx") {
                    slotInputs[0] = "Augmentin"; slotInputs[1] = "Panadol"; slotInputs[2] = "Risek"; slotInputs[3] = "Rigix"; slotInputs[4] = "Ventolin"
                    analysis = viewModel.analyzePrescription(slotInputs.toList(), strings.isUrdu)
                }
                PresetPairChip("Cardiac + Sugar Rx") {
                    slotInputs[0] = "Concor"; slotInputs[1] = "Ascard"; slotInputs[2] = "Plavix"; slotInputs[3] = "Risek"; slotInputs[4] = "Glucophage"
                    analysis = viewModel.analyzePrescription(slotInputs.toList(), strings.isUrdu)
                }
            }
        }

        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                slotInputs.forEachIndexed { idx, value ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { slotInputs[idx] = it },
                        label = { Text("Medicine ${idx + 1}") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureIceWhite,
                            unfocusedContainerColor = PureIceWhite,
                            focusedBorderColor = RoyalSkyBlue,
                            unfocusedBorderColor = OutlinePastelBlue
                        ),
                        trailingIcon = {
                            if (value.isNotEmpty()) {
                                IconButton(onClick = { slotInputs[idx] = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = RichSapphireInk)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("rx_slot_${idx + 1}")
                    )
                }
                PrimaryAthleticButton(
                    text = strings.analyzePrescriptionBtn,
                    icon = Icons.Default.ListAlt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analyze_prescription_button"),
                    onClick = {
                        analysis = viewModel.analyzePrescription(slotInputs.toList(), strings.isUrdu)
                    }
                )
            }
        }

        val res = analysis
        if (res != null && res.rows.isNotEmpty()) {
            item {
                CyberCard(
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HeroGradientBrush)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MEDICINE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureIceWhite,
                            modifier = Modifier.weight(0.32f)
                        )
                        Text(
                            text = "TREATS / CONDITIONS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureIceWhite,
                            modifier = Modifier.weight(0.46f)
                        )
                        Text(
                            text = "TYPE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureIceWhite,
                            modifier = Modifier.weight(0.22f)
                        )
                    }

                    res.rows.forEachIndexed { index, row ->
                        val rowBg = if (index % 2 == 0) PureIceWhite else SurfaceContainerLow
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .clickable(enabled = row.matchedMedicine != null) {
                                    row.matchedMedicine?.let(onOpenMedicine)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(0.32f)) {
                                Text(
                                    text = row.matchedMedicine?.brandNames?.substringBefore(",") ?: row.inputName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalSkyBlue
                                )
                                if (row.matchedMedicine != null) {
                                    Text(
                                        text = row.matchedMedicine.genericName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftSlateInk
                                    )
                                }
                            }
                            Text(
                                text = row.conditionsTreated,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepRoyalInk,
                                modifier = Modifier
                                    .weight(0.46f)
                                    .padding(horizontal = 6.dp)
                            )
                            Box(modifier = Modifier.weight(0.22f)) {
                                StatusPill(
                                    text = if (row.rxRequired) "Rx" else row.category.take(6),
                                    foreground = if (row.rxRequired) WarningAmber else ActiveGreen,
                                    background = if (row.rxRequired) WarningAmberContainer else ActiveGreenContainer
                                )
                            }
                        }
                        if (index < res.rows.lastIndex) {
                            HorizontalDivider(color = OutlinePastelBlue)
                        }
                    }
                }
            }

            if (res.detectedInteractions.isNotEmpty()) {
                item {
                    CyberCard(
                        containerColor = AlertCoralContainer.copy(alpha = 0.55f),
                        borderColor = AlertCoral,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = AlertCoral)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Prescription Interaction Alerts",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AlertCoral
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        res.detectedInteractions.forEach { warn ->
                            Text(
                                text = "• $warn",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepRoyalInk
                            )
                        }
                    }
                }
            }

            item {
                SecondaryAthleticButton(
                    text = strings.askAiDeepThinkingBtn,
                    icon = Icons.Default.AutoAwesome,
                    accentColor = OrchidLavender,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rx_deep_ai_button"),
                    onClick = {
                        val medsJoined = res.rows.joinToString(", ") {
                            it.matchedMedicine?.let { m -> "${m.brandNames.substringBefore(",")} (${m.genericName})" } ?: it.inputName
                        }
                        val langHint = if (strings.isUrdu) "Provide summary in Urdu." else "Provide summary in English."
                        viewModel.askDeepClinicalAi(
                            "Analyze this Pakistani patient prescription together: $medsJoined. " +
                                "1) What overall conditions is this prescription likely treating? " +
                                "2) Are there any hidden drug-drug interactions or duplicate therapies? " +
                                "3) Optimal timing schedule (morning/before meal/after meal/night). $langHint"
                        )
                    }
                )
            }
        }

        if (aiState !is AiAnalysisState.Idle) {
            item {
                AiClinicalInlineCard(aiState = aiState, onClear = { viewModel.resetAiState() })
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
fun AiClinicalInlineCard(
    aiState: AiAnalysisState,
    onClear: () -> Unit
) {
    AnimatedVisibility(visible = aiState !is AiAnalysisState.Idle) {
        CyberCard(
            highlight = true,
            modifier = Modifier.fillMaxWidth()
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
                        text = "KitPham Deep Clinical Thinking",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoyalSkyBlue
                    )
                }
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, contentDescription = "Dismiss AI", tint = RichSapphireInk)
                }
            }

            Spacer(Modifier.height(6.dp))

            when (aiState) {
                is AiAnalysisState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = RoyalSkyBlue,
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Reasoning deeply on pharmacology & safety...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RichSapphireInk
                        )
                    }
                }
                is AiAnalysisState.Streaming -> {
                    Text(
                        text = aiState.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepRoyalInk
                    )
                }
                is AiAnalysisState.Success -> {
                    Text(
                        text = aiState.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepRoyalInk
                    )
                }
                is AiAnalysisState.Error -> {
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlertCoral
                    )
                }
                AiAnalysisState.Idle -> Unit
            }
        }
    }
}
