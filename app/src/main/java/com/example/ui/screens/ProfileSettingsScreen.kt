package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.FamilyMemberItem
import com.example.data.model.UserRole
import com.example.data.model.VehicleItem
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MonoChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SocietyCard
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.L
import com.example.ui.theme.SocietyTheme
import com.example.util.Formatters

@Composable
fun ProfileSettingsScreen(
    state: SocietyUiState,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleNotification: (String, Boolean) -> Unit,
    onAddFamily: (name: String, relation: String, age: Int, phone: String) -> Unit,
    onDeleteFamily: (FamilyMemberItem) -> Unit,
    onAddVehicle: (type: String, model: String, plate: String, slot: String) -> Unit,
    onDeleteVehicle: (VehicleItem) -> Unit,
    onCopyMessage: (String) -> Unit,
    onLogout: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val clipboard = LocalClipboardManager.current
    var showAddFamily by remember { mutableStateOf(false) }
    var showAddVehicle by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Profile & Settings", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
        }

        // Profile header card
        item {
            SocietyCard(containerColor = ext.heroCard, borderColor = ext.heroCard) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    InitialsAvatar(state.userName, EmeraldSecondary, Color.White, sizeDp = 54)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.userName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("${state.activeRole.displayLabel} • ${state.societyName}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D5EE))
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (state.residentFlat.isNotBlank() && state.activeRole == UserRole.RESIDENT) {
                                MonoChip(state.residentFlat, containerColor = ext.heroCardAlt, contentColor = Color.White)
                            }
                            if (state.userPhone.isNotBlank()) {
                                Text(Formatters.formatIndianPhone(state.userPhone), style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D5EE))
                            }
                        }
                        if (state.userEmail.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(state.userEmail, style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D5EE))
                        }
                    }
                }
            }
        }

        if (state.activeRole == UserRole.ADMIN && state.societyJoinCode.isNotBlank()) {
            item {
                SocietyCard(containerColor = colors.primaryContainer) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Society Join Code", style = MaterialTheme.typography.titleSmall, color = colors.onPrimaryContainer)
                            Text("Share with residents & security guards to register.", style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer.copy(alpha = 0.8f))
                            Spacer(Modifier.height(4.dp))
                            MonoChip(state.societyJoinCode, containerColor = colors.surfaceContainer, contentColor = colors.primary)
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(state.societyJoinCode))
                            onCopyMessage("Copied join code ${state.societyJoinCode}")
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy join code", tint = colors.primary)
                        }
                    }
                }
            }
        }

        // Resident-specific Family & Vehicles
        if (state.activeRole == UserRole.RESIDENT) {
            item {
                SectionHeader("Family Members (${state.residentFamily.size})", actionLabel = "+ Add", onActionClick = { showAddFamily = true })
                Spacer(Modifier.height(6.dp))
                if (state.residentFamily.isEmpty()) {
                    EmptyStateCard(Icons.Rounded.FamilyRestroom, "No family members added", "Tap + Add to save household members privately.")
                } else {
                    SocietyCard(contentPadding = PaddingValues(12.dp)) {
                        state.residentFamily.forEachIndexed { idx, m ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(colors.primaryContainer), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                                    Text("${m.relation} • ${m.age} yrs${if (!m.phone.isNullOrBlank()) " • ${m.phone}" else ""}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                }
                                IconButton(onClick = { onDeleteFamily(m) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = ext.mutedText, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < state.residentFamily.lastIndex) HorizontalDivider(color = colors.outlineVariant)
                        }
                    }
                }
            }

            item {
                SectionHeader("My Vehicles (${state.residentVehicles.size})", actionLabel = "+ Add", onActionClick = { showAddVehicle = true })
                Spacer(Modifier.height(6.dp))
                if (state.residentVehicles.isEmpty()) {
                    EmptyStateCard(Icons.Rounded.DirectionsCar, "No vehicles registered", "Tap + Add to register cars or two-wheelers.")
                } else {
                    SocietyCard(contentPadding = PaddingValues(12.dp)) {
                        state.residentVehicles.forEachIndexed { idx, v ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(ext.successContainer), contentAlignment = Alignment.Center) {
                                    Icon(if (v.type == "Car") Icons.Rounded.DirectionsCar else Icons.Rounded.TwoWheeler, contentDescription = null, tint = ext.onSuccessContainer, modifier = Modifier.size(18.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.model, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        MonoChip(v.plateNumber)
                                        if (v.parkingSlot.isNotBlank()) Text("Slot ${v.parkingSlot}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                    }
                                }
                                IconButton(onClick = { onDeleteVehicle(v) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = ext.mutedText, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < state.residentVehicles.lastIndex) HorizontalDivider(color = colors.outlineVariant)
                        }
                    }
                }
            }
        }

        // Appearance & Language
        item {
            SectionHeader("App Preferences")
            Spacer(Modifier.height(6.dp))
            SocietyCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = colors.primary)
                        Column {
                            Text(L.strings.darkMode, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text("Night Navy theme across all screens", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                    Switch(
                        checked = state.prefs.darkModeEnabled,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSecondary),
                        modifier = Modifier.testTag("settings_dark_mode_switch")
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outlineVariant)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = colors.primary)
                    Column {
                        Text(L.strings.language, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                        Text("Switch labels instantly", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = state.prefs.language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.label) },
                            modifier = Modifier.testTag("settings_lang_${lang.code.lowercase()}")
                        )
                    }
                }
            }
        }

        // Notifications
        item {
            SectionHeader(L.strings.notifications)
            Spacer(Modifier.height(6.dp))
            SocietyCard {
                NotifToggleRow("Visitor & Gate Alerts", state.prefs.notifVisitors) { onToggleNotification("visitors", it) }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.outlineVariant)
                NotifToggleRow("Dues & Admin Updates", state.prefs.notifBills) { onToggleNotification("bills", it) }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.outlineVariant)
                NotifToggleRow("Society Notice Board", state.prefs.notifNotices) { onToggleNotification("notices", it) }
            }
        }

        // Help & Support
        item {
            SocietyCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = colors.primary)
                    Column {
                        Text("Help & Support", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                        Text("Contact your Society Admin directly for dues verification, flat changes, or gate support.", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                }
            }
        }

        // Logout button
        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("settings_logout_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.onDangerContainer.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.onDangerContainer)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(L.strings.logout, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showAddFamily) {
        AddFamilySheet(
            onDismiss = { showAddFamily = false },
            onSubmit = { n, r, a, p -> onAddFamily(n, r, a, p); showAddFamily = false }
        )
    }
    if (showAddVehicle) {
        AddVehicleSheet(
            onDismiss = { showAddVehicle = false },
            onSubmit = { t, m, p, s -> onAddVehicle(t, m, p, s); showAddVehicle = false }
        )
    }
}

@Composable
private fun NotifToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = SocietyTheme.colors.mutedText, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSecondary))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFamilySheet(onDismiss: () -> Unit, onSubmit: (String, String, Int, String) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Spouse") }
    var age by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Family Member", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Full Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relation") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = age, onValueChange = { age = it.filter { ch -> ch.isDigit() }.take(3) }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.width(90.dp))
            }
            OutlinedTextField(value = phone, onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10) }, label = { Text("Mobile (Opt.)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    if (name.isBlank()) errorMsg = "Enter member name."
                    else onSubmit(name.trim(), relation.trim().ifBlank { "Family" }, age.toIntOrNull() ?: 25, phone.trim())
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save Member") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddVehicleSheet(onDismiss: () -> Unit, onSubmit: (String, String, String, String) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember { mutableStateOf("Car") }
    var model by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var slot by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Register Vehicle", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Car", "Two-Wheeler").forEach { t ->
                    FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                }
            }
            OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model (e.g., Maruti Brezza)") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = plate, onValueChange = { plate = it.uppercase().take(13); errorMsg = null }, label = { Text("Number Plate") }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = slot, onValueChange = { slot = it.uppercase().take(10) }, label = { Text("Slot (Opt.)") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.width(110.dp))
            }
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    if (plate.isBlank()) errorMsg = "Enter vehicle number plate."
                    else onSubmit(type, model.trim().ifBlank { type }, plate.trim(), slot.trim())
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save Vehicle") }
        }
    }
}
