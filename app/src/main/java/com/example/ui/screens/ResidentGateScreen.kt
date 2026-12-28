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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.VisitorEntry
import com.example.data.model.VisitorStatus
import com.example.data.model.VisitorType
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoChip
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.components.visitorStatusStyle
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.SocietyTheme
import com.example.util.Formatters

@Composable
fun ResidentGateScreen(
    state: SocietyUiState,
    onGeneratePass: (name: String, phone: String, type: String, vendor: String, vehicle: String) -> Unit,
    onApproveVisitor: (VisitorEntry) -> Unit,
    onDenyVisitor: (VisitorEntry) -> Unit,
    onViewPass: (VisitorEntry) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateSheet by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    val flatVisitors = remember(state.visitors, state.residentFlat) {
        state.visitors.filter { it.flatCode.equals(state.residentFlat, ignoreCase = true) || it.residentUid == state.userProfile?.userId }
    }
    val activeList = remember(flatVisitors) {
        flatVisitors.filter {
            it.status == VisitorStatus.PENDING_APPROVAL ||
                it.status == VisitorStatus.PRE_APPROVED ||
                it.status == VisitorStatus.INSIDE
        }
    }
    val historyList = remember(flatVisitors) {
        flatVisitors.filter { it.status == VisitorStatus.EXITED || it.status == VisitorStatus.DENIED }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Visitor Management", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                Text("Pre-approve guests, deliveries & cabs for Flat ${state.residentFlat}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }

        item {
            SocietyCard(containerColor = ext.heroCard, borderColor = ext.heroCard) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Expecting a visitor?", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Create an instant QR & Gate Pass code for security check-in.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D5EE))
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { showCreateSheet = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_qr_pass_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate QR Pass")
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(12.dp), color = colors.surfaceContainer, border = BorderStroke(1.dp, colors.outlineVariant)) {
                SecondaryTabRow(selectedTabIndex = selectedTab, containerColor = colors.surfaceContainer, contentColor = colors.primary, divider = {}) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Active (${activeList.size})") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("History (${historyList.size})") })
                }
            }
        }

        val currentList = if (selectedTab == 0) activeList else historyList
        if (currentList.isEmpty()) {
            item { EmptyStateCard(if (selectedTab == 0) Icons.Rounded.QrCode2 else Icons.Rounded.History, "No entries here", "Generate a pass or wait for gate arrivals.") }
        } else {
            items(currentList, key = { it.id }) { pass ->
                VisitorPassCard(
                    pass = pass,
                    onClick = { onViewPass(pass) },
                    onApprove = if (pass.status == VisitorStatus.PENDING_APPROVAL) { { onApproveVisitor(pass) } } else null,
                    onDeny = if (pass.status == VisitorStatus.PENDING_APPROVAL) { { onDenyVisitor(pass) } } else null
                )
            }
        }
    }

    if (showCreateSheet) {
        CreateVisitorPassSheet(
            showFlatField = false,
            defaultFlat = state.residentFlat,
            isGuardMode = false,
            onDismiss = { showCreateSheet = false },
            onSubmit = { name, phone, _, type, vendor, vehicle, _ ->
                onGeneratePass(name, phone, type, vendor, vehicle)
                showCreateSheet = false
            }
        )
    }
}

@Composable
fun VisitorPassCard(
    pass: VisitorEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showFlatCode: Boolean = false,
    onApprove: (() -> Unit)? = null,
    onDeny: (() -> Unit)? = null,
    onMarkExit: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val (pillBg, pillFg, pillLabel) = visitorStatusStyle(pass.status)
    val typeIcon = visitorTypeIcon(pass.visitorType)
    val (typeBg, typeTint) = when (pass.visitorType) {
        VisitorType.DELIVERY -> ext.warningContainer to ext.onWarningContainer
        VisitorType.SERVICE -> ext.successContainer to ext.onSuccessContainer
        else -> colors.primaryContainer to colors.primary
    }
    val ts = pass.createdAt?.toDate()?.time ?: pass.entryAtMillis ?: System.currentTimeMillis()

    SocietyCard(onClick = onClick, modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(typeBg), contentAlignment = Alignment.Center) {
                Icon(typeIcon, contentDescription = pass.visitorType, tint = typeTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pass.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    if (showFlatCode) MonoChip(pass.flatCode)
                }
                Text(
                    "${pass.vendorOrCompany.ifBlank { pass.purpose.ifBlank { pass.visitorType } }} • ${Formatters.formatDateTime(ts)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            StatusPill(pillLabel, pillBg, pillFg, dotColor = pillFg)
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MonoChip("CODE ${pass.passCode}", containerColor = ext.successContainer, contentColor = ext.onSuccessContainer)
            if (!pass.vehicleNumber.isNullOrBlank()) MonoChip(pass.vehicleNumber)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Rounded.QrCode2, contentDescription = "View QR pass", tint = colors.primary, modifier = Modifier.size(18.dp))
        }

        if (onApprove != null && onDeny != null) {
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onApprove, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Approve")
                }
                OutlinedButton(onClick = onDeny, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, colors.outlineVariant)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Reject", tint = ext.onDangerContainer, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reject", color = ext.onDangerContainer)
                }
            }
        }

        if (onMarkExit != null) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onMarkExit, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, colors.primary)) {
                Text("Mark Exit", color = colors.primary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateVisitorPassSheet(
    showFlatField: Boolean,
    defaultFlat: String,
    isGuardMode: Boolean,
    initialVisitorType: String = VisitorType.GUEST,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        phone: String,
        flatCode: String,
        visitorType: String,
        vendor: String,
        vehicle: String,
        needsApproval: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var flatCode by remember { mutableStateOf(defaultFlat) }
    var visitorType by remember { mutableStateOf(initialVisitorType) }
    var vendor by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = colors.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isGuardMode) "Log Visitor Entry" else "Generate QR Gate Pass", style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(VisitorType.GUEST to "Guest", VisitorType.DELIVERY to "Delivery", VisitorType.CAB to "Cab", VisitorType.SERVICE to "Service").forEach { (code, label) ->
                    FilterChip(selected = code == visitorType, onClick = { visitorType = code }, label = { Text(label, style = MaterialTheme.typography.labelSmall) })
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Visitor Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10) }, label = { Text("Mobile (+91)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                if (showFlatField) {
                    OutlinedTextField(value = flatCode, onValueChange = { flatCode = it.uppercase().take(10); errorMsg = null }, label = { Text("Flat") }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.width(110.dp))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = vendor, onValueChange = { vendor = it }, label = { Text("Purpose / Company") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = vehicle, onValueChange = { vehicle = it.uppercase().take(13) }, label = { Text("Vehicle (Opt.)") }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
            }
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = colors.error)
            Button(
                onClick = {
                    when {
                        name.isBlank() -> errorMsg = "Please enter visitor name."
                        showFlatField && flatCode.isBlank() -> errorMsg = "Please enter visiting flat code."
                        else -> onSubmit(name.trim(), phone.trim(), flatCode.trim().ifBlank { defaultFlat }, visitorType, vendor.trim(), vehicle.trim(), isGuardMode)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isGuardMode) "Send Approval to ${flatCode.ifBlank { "Flat" }}" else "Create QR Pass")
            }
        }
    }
}

@Composable
fun societyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = SocietyTheme.colors.mutedText,
    cursorColor = MaterialTheme.colorScheme.primary
)

fun visitorTypeIcon(type: String): ImageVector = when (type) {
    VisitorType.DELIVERY -> Icons.Rounded.LocalShipping
    VisitorType.CAB -> Icons.Rounded.DirectionsCar
    VisitorType.SERVICE -> Icons.Rounded.Build
    else -> Icons.Rounded.Person
}
