package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VisitorEntry
import com.example.data.model.VisitorStatus
import com.example.data.model.VisitorType
import com.example.ui.PassCodeVerificationResult
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.WixMadeforDisplay

@Composable
fun GuardHomeScreen(
    state: SocietyUiState,
    onLogEntry: (name: String, phone: String, flat: String, type: String, vendor: String, vehicle: String, needsApproval: Boolean) -> Unit,
    onOpenExitTab: () -> Unit,
    onApproveVisitor: (VisitorEntry) -> Unit,
    onDenyVisitor: (VisitorEntry) -> Unit,
    onViewPass: (VisitorEntry) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    var sheetType by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Main Gate 1", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text("${state.userName} • On Duty Shift", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                StatusPill("${state.visitorsInsideCount} Inside", ext.successContainer, ext.onSuccessContainer, dotColor = EmeraldSecondary)
            }
        }

        // 4 Live KPI Counters
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuardStatBox("Today", state.todayVisitorsCount, colors.primaryContainer, colors.onPrimaryContainer, Modifier.weight(1f))
                GuardStatBox("Pending", state.pendingApprovalsCount, ext.warningContainer, ext.onWarningContainer, Modifier.weight(1f))
                GuardStatBox("Inside", state.visitorsInsideCount, ext.successContainer, ext.onSuccessContainer, Modifier.weight(1f))
                GuardStatBox("Exited", state.visitors.count { it.status == VisitorStatus.EXITED }, colors.surfaceVariant, colors.onSurfaceVariant, Modifier.weight(1f))
            }
        }

        // 4 Oversized Practical Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GuardBigActionButton("New Visitor", "Guest Entry", Icons.Rounded.PersonAdd, NavyPrimary, "guard_btn_guest", Modifier.weight(1f)) {
                        sheetType = VisitorType.GUEST
                    }
                    GuardBigActionButton("Delivery Entry", "Courier / Food", Icons.Rounded.LocalShipping, SaffronWarning, "guard_btn_delivery", Modifier.weight(1f)) {
                        sheetType = VisitorType.DELIVERY
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GuardBigActionButton("Cab Entry", "Taxi / Auto", Icons.Rounded.DirectionsCar, Color(0xFF1F4E78), "guard_btn_cab", Modifier.weight(1f)) {
                        sheetType = VisitorType.CAB
                    }
                    GuardBigActionButton("Visitor Exit", "Mark Out", Icons.Rounded.Logout, EmeraldSecondary, "guard_btn_exit", Modifier.weight(1f)) {
                        onOpenExitTab()
                    }
                }
            }
        }

        val waiting = state.visitors.filter { it.status == VisitorStatus.PENDING_APPROVAL }
        if (waiting.isNotEmpty()) {
            item { SectionHeader("Pending Approvals (${waiting.size})") }
            items(waiting, key = { "gw_${it.id}" }) { pass ->
                VisitorPassCard(pass = pass, showFlatCode = true, onClick = { onViewPass(pass) }, onApprove = { onApproveVisitor(pass) }, onDeny = { onDenyVisitor(pass) })
            }
        }

        item { SectionHeader("Recent Entries") }
        if (state.visitors.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.QrCode2,
                    title = "No visitor entries yet",
                    message = "Tap New Visitor, Delivery, or Cab Entry above to log gate arrivals."
                )
            }
        } else {
            items(state.visitors.take(5), key = { "gl_${it.id}" }) { pass ->
                VisitorPassCard(pass = pass, showFlatCode = true, onClick = { onViewPass(pass) })
            }
        }
    }

    sheetType?.let { initialType ->
        CreateVisitorPassSheet(
            showFlatField = true,
            defaultFlat = "",
            isGuardMode = true,
            initialVisitorType = initialType,
            onDismiss = { sheetType = null },
            onSubmit = { name, phone, flat, type, vendor, vehicle, needsApproval ->
                onLogEntry(name, phone, flat, type, vendor, vehicle, needsApproval)
                sheetType = null
            }
        )
    }
}

@Composable
private fun GuardStatBox(label: String, count: Int, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    SocietyCard(modifier = modifier, containerColor = bg, borderColor = bg, contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(count.toString(), fontFamily = WixMadeforDisplay, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun GuardBigActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        modifier = modifier
            .height(108.dp)
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.82f), maxLines = 1)
            }
        }
    }
}

@Composable
fun GuardVerifyPassScreen(
    state: SocietyUiState,
    passResult: PassCodeVerificationResult,
    onVerifyPassCode: (String) -> Unit,
    onClearResult: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    val preApproved = remember(state.visitors) {
        state.visitors.filter { it.status == VisitorStatus.PRE_APPROVED || it.status == VisitorStatus.PENDING_APPROVAL }
    }
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Verify Gate Pass", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                Text("Enter the resident's QR Gate Pass code (e.g., GP-4821 or 4821)", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }

        item {
            SocietyCard(contentPadding = PaddingValues(18.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase().take(10); onClearResult() },
                    label = { Text("Gate Pass Code") },
                    placeholder = { Text("GP-XXXX") },
                    leadingIcon = { Icon(Icons.Rounded.QrCode2, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(12.dp),
                    colors = societyTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("verify_pass_input")
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onVerifyPassCode(code) },
                    enabled = code.trim().length >= 4,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verify_pass_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Verify Gate Pass")
                }
            }
        }

        if (passResult !is PassCodeVerificationResult.Idle) {
            item {
                when (passResult) {
                    is PassCodeVerificationResult.Verified -> SocietyCard(containerColor = ext.successContainer, borderColor = ext.successSolid) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.successSolid, modifier = Modifier.size(30.dp))
                            Column {
                                Text("Pass Verified • Entry Allowed", style = MaterialTheme.typography.titleMedium, color = ext.onSuccessContainer)
                                Text("${passResult.pass.name} → Flat ${passResult.pass.flatCode}", style = MaterialTheme.typography.bodySmall, color = ext.onSuccessContainer)
                            }
                        }
                    }
                    is PassCodeVerificationResult.AlreadyUsed -> SocietyCard(containerColor = ext.warningContainer, borderColor = ext.warningSolid) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ext.onWarningContainer, modifier = Modifier.size(30.dp))
                            Column {
                                Text("Pass Already Closed", style = MaterialTheme.typography.titleMedium, color = ext.onWarningContainer)
                                Text("${passResult.pass.name} is marked ${passResult.pass.status}.", style = MaterialTheme.typography.bodySmall, color = ext.onWarningContainer)
                            }
                        }
                    }
                    is PassCodeVerificationResult.NotFound -> SocietyCard(containerColor = ext.dangerContainer, borderColor = ext.onDangerContainer.copy(alpha = 0.4f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ext.onDangerContainer, modifier = Modifier.size(30.dp))
                            Column {
                                Text("Pass Code Not Found", style = MaterialTheme.typography.titleMedium, color = ext.onDangerContainer)
                                Text("No active pass matches ${passResult.code}.", style = MaterialTheme.typography.bodySmall, color = ext.onDangerContainer)
                            }
                        }
                    }
                    PassCodeVerificationResult.Idle -> Unit
                }
            }
        }

        if (preApproved.isNotEmpty()) {
            item {
                Text("Expected Arrivals (Tap to fill)", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(preApproved, key = { "hint_${it.id}" }) { pass ->
                        Surface(
                            onClick = { code = pass.passCode; onClearResult() },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surfaceContainer,
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MonoChip(pass.passCode, containerColor = ext.successContainer, contentColor = ext.onSuccessContainer)
                                Text(pass.flatCode, style = MaterialTheme.typography.labelSmall, color = colors.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GuardInsideScreen(
    state: SocietyUiState,
    onMarkExit: (VisitorEntry) -> Unit,
    onViewPass: (VisitorEntry) -> Unit
) {
    val insideList = remember(state.visitors) { state.visitors.filter { it.status == VisitorStatus.INSIDE } }
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Currently Inside", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text("Tap Mark Exit when visitor departs", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                StatusPill("${insideList.size} Active", ext.successContainer, ext.onSuccessContainer, dotColor = EmeraldSecondary)
            }
        }
        if (insideList.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Groups, "Campus clear", "No visitors are currently inside.") }
        } else {
            items(insideList, key = { "inside_${it.id}" }) { pass ->
                VisitorPassCard(pass = pass, showFlatCode = true, onClick = { onViewPass(pass) }, onMarkExit = { onMarkExit(pass) })
            }
        }
    }
}

@Composable
fun GuardHistoryScreen(
    state: SocietyUiState,
    onViewPass: (VisitorEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val history = remember(state.visitors, query) {
        state.visitors.filter { v ->
            val past = v.status == VisitorStatus.EXITED || v.status == VisitorStatus.DENIED
            val match = query.isBlank() || v.name.contains(query, ignoreCase = true) || v.flatCode.contains(query, ignoreCase = true)
            past && match
        }
    }
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Gate History", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                Text("Completed & rejected visitor logs", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search visitor or flat") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = societyTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (history.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.History, "No past records", "Exited entries will appear here.") }
        } else {
            items(history, key = { "hist_${it.id}" }) { pass ->
                VisitorPassCard(pass = pass, showFlatCode = true, onClick = { onViewPass(pass) })
            }
        }
    }
}
