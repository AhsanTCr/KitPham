package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import com.example.data.local.MedicineEntity
import com.example.localization.AppStrings
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ActiveGreenContainer
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.AthleticPullToRefreshBox
import com.example.ui.theme.CyberCard
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.EmptyStateView
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.LuxurySectionHeader
import com.example.ui.theme.OrchidLavender
import com.example.ui.theme.OutlinePastelBlue
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.ui.theme.SoftSlateInk
import com.example.ui.theme.StatusPill
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.utils.WhatsAppHelper

private enum class DirectorySort(val label: String) {
    MOST_SEARCHED("Most Searched"),
    TOP_RATED("Top Rated"),
    ALPHABETICAL("A–Z"),
    RX_ONLY("Rx Only"),
    OTC_ONLY("OTC Only")
}

@Composable
fun DirectoryScreen(
    medicines: List<MedicineEntity>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    strings: AppStrings,
    onOpenMedicine: (MedicineEntity) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortMode by remember { mutableStateOf(DirectorySort.MOST_SEARCHED) }

    val categories by remember(medicines) {
        derivedStateOf {
            listOf("All") + medicines.map { it.category }.distinct().sorted()
        }
    }

    val filteredMedicines by remember(medicines, query, selectedCategory, sortMode) {
        derivedStateOf {
            val q = query.trim().lowercase()
            medicines.filter { med ->
                val matchesCat = selectedCategory == "All" || med.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    med.genericName.lowercase().contains(q) ||
                    med.brandNames.lowercase().contains(q) ||
                    med.usedFor.lowercase().contains(q) ||
                    med.category.lowercase().contains(q)
                val matchesRx = when (sortMode) {
                    DirectorySort.RX_ONLY -> med.prescriptionRequired
                    DirectorySort.OTC_ONLY -> !med.prescriptionRequired
                    else -> true
                }
                matchesCat && matchesQuery && matchesRx
            }.let { list ->
                when (sortMode) {
                    DirectorySort.MOST_SEARCHED -> list.sortedByDescending { it.searchCount }
                    DirectorySort.TOP_RATED -> list.sortedByDescending { it.rating }
                    DirectorySort.ALPHABETICAL -> list.sortedBy { it.genericName }
                    else -> list.sortedBy { it.genericName }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LuxurySectionHeader(
                title = "${strings.directoryTitle} (${filteredMedicines.size})",
                accentColor = RoyalSkyBlue
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis, color = SoftSlateInk) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalSkyBlue) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = RichSapphireInk)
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
                    .testTag("directory_search_input")
            )
        }

        Spacer(Modifier.height(8.dp))

        // Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
                    label = { Text(if (cat == "All") strings.allCategories else cat) },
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
        }

        // Sort Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(DirectorySort.entries) { mode ->
                val selected = mode == sortMode
                FilterChip(
                    selected = selected,
                    onClick = { sortMode = mode },
                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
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

        Spacer(Modifier.height(6.dp))

        AthleticPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (filteredMedicines.isEmpty()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    EmptyStateView(
                        icon = Icons.Default.MenuBook,
                        title = "No Matching Medicines",
                        description = "Try clearing your category filter or searching by generic name (e.g. Paracetamol, Omeprazole).",
                        actionLabel = "Reset Filters",
                        onActionClick = {
                            query = ""
                            selectedCategory = "All"
                            sortMode = DirectorySort.MOST_SEARCHED
                        }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredMedicines, key = { it.id }) { med ->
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
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DeepRoyalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${med.genericName} • ${med.manufacturer}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoyalSkyBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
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
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (strings.isUrdu) med.usedForUr else med.usedFor,
                                style = MaterialTheme.typography.bodySmall,
                                color = RichSapphireInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = med.category,
                                    foreground = OrchidLavender,
                                    background = PastelSkyCard
                                )
                                StatusPill(
                                    text = if (med.prescriptionRequired) "Rx" else "OTC",
                                    foreground = if (med.prescriptionRequired) WarningAmber else ActiveGreen,
                                    background = if (med.prescriptionRequired) WarningAmberContainer else ActiveGreenContainer
                                )
                                StatusPill(
                                    text = "★ ${med.rating}",
                                    foreground = InfoCyan,
                                    background = InfoCyanContainer
                                )
                                if (med.warningCount >= 3) {
                                    StatusPill(
                                        text = "${med.warningCount} Warn",
                                        foreground = AlertCoral,
                                        background = AlertCoralContainer
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
        }
    }
}
