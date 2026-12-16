package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.local.ReminderEntity
import com.example.localization.AppStrings
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ActiveGreenContainer
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AthleticPullToRefreshBox
import com.example.ui.theme.CyberCard
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.EmptyStateView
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
import com.example.ui.theme.SoftSlateInk
import com.example.ui.theme.StatusPill
import com.example.ui.theme.StudioModalSurface
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.KitPhamViewModel
import java.util.Locale

private val WEEKDAY_LABELS = listOf(
    1 to "Mon",
    2 to "Tue",
    3 to "Wed",
    4 to "Thu",
    5 to "Fri",
    6 to "Sat",
    7 to "Sun"
)

@Composable
fun RemindersScreen(
    reminders: List<ReminderEntity>,
    medicines: List<MedicineEntity>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    prefillMedicine: MedicineEntity?,
    onClearPrefill: () -> Unit,
    strings: AppStrings,
    viewModel: KitPhamViewModel
) {
    val context = LocalContext.current
    var selectedProfile by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var prefillName by remember { mutableStateOf("") }
    var notificationBanner by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationBanner = if (!granted) {
            "Notifications disabled — enable notification permission in Android Settings for alarm popups."
        } else null
    }

    LaunchedEffect(prefillMedicine) {
        if (prefillMedicine != null) {
            prefillName = "${prefillMedicine.brandNames.substringBefore(",").trim()} (${prefillMedicine.genericName})"
            showAddDialog = true
            onClearPrefill()
        }
    }

    val familyProfiles = remember(reminders) {
        val defaults = listOf("Self", "Ammi", "Abbu", "Child")
        val existing = reminders.map { it.memberName }.distinct()
        listOf("All") + (defaults + existing).distinct()
    }

    val visibleReminders = remember(reminders, selectedProfile) {
        if (selectedProfile == "All") reminders
        else reminders.filter { it.memberName.equals(selectedProfile, ignoreCase = true) }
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
                title = "${strings.remindersTitle} (${reminders.count { it.active }})",
                accentColor = RoyalSkyBlue,
                actionLabel = strings.addReminderBtn,
                onActionClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    prefillName = ""
                    showAddDialog = true
                }
            )

            if (notificationBanner != null) {
                Text(
                    text = notificationBanner!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningAmber
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(familyProfiles) { profile ->
                val selected = profile == selectedProfile
                FilterChip(
                    selected = selected,
                    onClick = { selectedProfile = profile },
                    leadingIcon = if (profile != "All") {
                        {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selected) PureIceWhite else RoyalSkyBlue
                            )
                        }
                    } else null,
                    label = { Text(profile) },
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

        Spacer(Modifier.height(8.dp))

        AthleticPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (visibleReminders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    EmptyStateView(
                        icon = Icons.Default.NotificationsActive,
                        title = "No Medication Reminders Yet",
                        description = "Create separate daily or weekly medication schedules for yourself, Ammi, Abbu, or children.",
                        actionLabel = strings.addReminderBtn,
                        onActionClick = { showAddDialog = true }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleReminders, key = { it.id }) { item ->
                        ReminderRowCard(
                            reminder = item,
                            strings = strings,
                            onToggle = { viewModel.toggleReminder(item) },
                            onDelete = { viewModel.deleteReminder(item) }
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        AddReminderDialog(
            initialMedicineName = prefillName,
            medicines = medicines,
            strings = strings,
            onDismiss = { showAddDialog = false },
            onSave = { member, relation, medName, dose, hour, minute, freq, days, notes ->
                viewModel.saveReminder(
                    memberName = member,
                    memberRelation = relation,
                    medicineName = medName,
                    dosage = dose,
                    hour = hour,
                    minute = minute,
                    frequency = freq,
                    daysOfWeek = days,
                    notes = notes
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ReminderRowCard(
    reminder: ReminderEntity,
    strings: AppStrings,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatted = String.format(
        Locale.US,
        "%02d:%02d %s",
        if (reminder.hour % 12 == 0) 12 else reminder.hour % 12,
        reminder.minute,
        if (reminder.hour < 12) "AM" else "PM"
    )
    val freqLabel = if (reminder.frequency == "WEEKLY") {
        val dayStr = reminder.daysOfWeek.mapNotNull { d ->
            WEEKDAY_LABELS.firstOrNull { it.first == d }?.second
        }.joinToString(", ")
        "${strings.weeklyLabel} ($dayStr)"
    } else {
        strings.dailyLabel
    }

    CyberCard(
        highlight = reminder.active,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = reminder.memberName,
                        foreground = InfoCyan,
                        background = InfoCyanContainer
                    )
                    StatusPill(
                        text = timeFormatted,
                        foreground = if (reminder.active) ActiveGreen else SoftSlateInk,
                        background = if (reminder.active) ActiveGreenContainer else SurfaceContainerLow
                    )
                }
                Text(
                    text = reminder.medicineName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DeepRoyalInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${reminder.dosage} • $freqLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = RichSapphireInk
                )
                if (reminder.notes.isNotBlank()) {
                    Text(
                        text = reminder.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftSlateInk
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Switch(
                    checked = reminder.active,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureIceWhite,
                        checkedTrackColor = ActiveGreen,
                        uncheckedThumbColor = PureIceWhite,
                        uncheckedTrackColor = OutlinePastelBlue
                    )
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete reminder",
                        tint = AlertCoral
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddReminderDialog(
    initialMedicineName: String,
    medicines: List<MedicineEntity>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (
        member: String,
        relation: String,
        medName: String,
        dose: String,
        hour: Int,
        minute: Int,
        freq: String,
        days: List<Int>,
        notes: String
    ) -> Unit
) {
    var memberName by remember { mutableStateOf("Self") }
    var medicineName by remember { mutableStateOf(initialMedicineName.ifBlank { "Panadol" }) }
    var dosage by remember { mutableStateOf("1 tablet after meal") }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var frequency by remember { mutableStateOf("DAILY") }
    val selectedDays = remember { mutableStateListOf(1, 3, 5) }
    var notes by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val quickSuggestions = remember(medicineName, medicines) {
        val q = medicineName.trim().lowercase()
        if (q.length < 2) emptyList()
        else medicines.filter {
            it.brandNames.lowercase().contains(q) || it.genericName.lowercase().contains(q)
        }.take(4)
    }

    StudioModalSurface(
        title = strings.addReminderBtn,
        icon = Icons.Default.Alarm,
        iconTint = RoyalSkyBlue,
        iconContainer = PastelSkyCard,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(strings.familyProfilesLabel, style = MaterialTheme.typography.labelLarge, color = RoyalSkyBlue)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Self", "Ammi", "Abbu", "Child").forEach { preset ->
                    FilterChip(
                        selected = memberName == preset,
                        onClick = { memberName = preset },
                        label = { Text(preset) }
                    )
                }
            }
            OutlinedTextField(
                value = memberName,
                onValueChange = { memberName = it },
                label = { Text("Member Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureIceWhite,
                    unfocusedContainerColor = PureIceWhite,
                    focusedBorderColor = RoyalSkyBlue,
                    unfocusedBorderColor = OutlinePastelBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = medicineName,
                onValueChange = { medicineName = it },
                label = { Text("Medicine Name") },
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
                    .testTag("reminder_medicine_input")
            )

            if (quickSuggestions.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickSuggestions) { m ->
                        val short = m.brandNames.substringBefore(",").trim()
                        FilterChip(
                            selected = false,
                            onClick = { medicineName = "$short (${m.genericName})" },
                            label = { Text(short) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage (e.g. 1 tablet / 5 ml)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureIceWhite,
                    unfocusedContainerColor = PureIceWhite,
                    focusedBorderColor = RoyalSkyBlue,
                    unfocusedBorderColor = OutlinePastelBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Hour", style = MaterialTheme.typography.labelSmall, color = RichSapphireInk)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { hour = (hour + 23) % 24 },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, OutlinePastelBlue)
                        ) { Text("-", color = DeepRoyalInk) }
                        Text(
                            text = String.format(Locale.US, "%02d", hour),
                            style = NumericBadgeTextStyle,
                            color = DeepRoyalInk,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        OutlinedButton(
                            onClick = { hour = (hour + 1) % 24 },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, OutlinePastelBlue)
                        ) { Text("+", color = DeepRoyalInk) }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Minute", style = MaterialTheme.typography.labelSmall, color = RichSapphireInk)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { minute = (minute + 55) % 60 },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, OutlinePastelBlue)
                        ) { Text("-", color = DeepRoyalInk) }
                        Text(
                            text = String.format(Locale.US, "%02d", minute),
                            style = NumericBadgeTextStyle,
                            color = DeepRoyalInk,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        OutlinedButton(
                            onClick = { minute = (minute + 5) % 60 },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, OutlinePastelBlue)
                        ) { Text("+", color = DeepRoyalInk) }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = frequency == "DAILY",
                    onClick = { frequency = "DAILY" },
                    label = { Text(strings.dailyLabel) }
                )
                FilterChip(
                    selected = frequency == "WEEKLY",
                    onClick = { frequency = "WEEKLY" },
                    label = { Text(strings.weeklyLabel) }
                )
            }

            if (frequency == "WEEKLY") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WEEKDAY_LABELS.forEach { (num, lbl) ->
                        val isChosen = selectedDays.contains(num)
                        FilterChip(
                            selected = isChosen,
                            onClick = {
                                if (isChosen && selectedDays.size > 1) selectedDays.remove(num)
                                else if (!isChosen) selectedDays.add(num)
                            },
                            label = { Text(lbl) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (e.g. Before breakfast)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureIceWhite,
                    unfocusedContainerColor = PureIceWhite,
                    focusedBorderColor = RoyalSkyBlue,
                    unfocusedBorderColor = OutlinePastelBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (validationError != null) {
                Text(validationError!!, color = AlertCoral, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel", color = RichSapphireInk)
                }
                PrimaryAthleticButton(
                    text = "Save Schedule",
                    icon = Icons.Default.Add,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("confirm_save_reminder_button"),
                    onClick = {
                        if (medicineName.isBlank()) {
                            validationError = "Please enter a medicine name."
                        } else {
                            val days = if (frequency == "DAILY") (1..7).toList() else selectedDays.sorted()
                            onSave(memberName, memberName, medicineName, dosage, hour, minute, frequency, days, notes)
                        }
                    }
                )
            }
        }
    }
}
