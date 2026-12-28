package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BillStatus
import com.example.data.model.MaintenanceDue
import com.example.data.model.NoticeCategory
import com.example.data.model.VisitorEntry
import com.example.data.model.VisitorStatus
import com.example.ui.SocietyUiState
import com.example.ui.screens.societyTextFieldColors
import com.example.ui.theme.MonoOtpLargeStyle
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.TabularAmountStyle
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitorQrPassSheet(
    pass: VisitorEntry,
    onMarkExit: (VisitorEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainer,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val (pillBg, pillFg, pillLabel) = visitorStatusStyle(pass.status)
            StatusPill(label = pillLabel, containerColor = pillBg, contentColor = pillFg, dotColor = pillFg)
            Spacer(Modifier.height(10.dp))
            Text(pass.name, style = MaterialTheme.typography.headlineMedium, color = colors.onSurface, textAlign = TextAlign.Center)
            Text("${pass.vendorOrCompany.ifBlank { pass.visitorType }} • Flat ${pass.flatCode}", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))

            QrPassGraphic(payload = "${pass.passCode}-${pass.flatCode}-${pass.id}", size = 180.dp)

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant)
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("GATE PASS CODE", style = MaterialTheme.typography.labelSmall, color = SocietyTheme.colors.mutedText)
                    Spacer(Modifier.height(4.dp))
                    Text(pass.passCode, style = MonoOtpLargeStyle, color = colors.onSurface)
                }
            }

            Spacer(Modifier.height(12.dp))
            if (pass.phone.isNotBlank()) {
                KeyValueRow("Mobile", Formatters.formatIndianPhone(pass.phone), isMono = true)
            }
            KeyValueRow("Purpose", pass.purpose)
            KeyValueRow("Gate", pass.gateName)
            if (!pass.vehicleNumber.isNullOrBlank()) {
                KeyValueRow("Vehicle", pass.vehicleNumber, isMono = true)
            }
            if (pass.entryAtMillis != null) {
                KeyValueRow("Entered At", Formatters.formatDateTime(pass.entryAtMillis))
            }
            if (pass.exitAtMillis != null) {
                KeyValueRow("Exited At", Formatters.formatDateTime(pass.exitAtMillis))
            }

            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (pass.status == VisitorStatus.INSIDE) {
                    Button(
                        onClick = { onMarkExit(pass); onDismiss() },
                        modifier = Modifier.weight(1f).height(50.dp).testTag("sheet_mark_exit_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mark Exit")
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Done", color = colors.onSurface)
                }
            }
        }
    }
}

/**
 * Dues detail sheet — ZERO online payment buttons.
 * Residents see dues and read-only status. Only Society Admin can update payment status.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueDetailSheet(
    bill: MaintenanceDue,
    isAdmin: Boolean,
    onAdminUpdateStatus: (due: MaintenanceDue, newStatus: String, receiptRef: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var receiptRef by remember { mutableStateOf(bill.receiptRef.orEmpty()) }
    var note by remember { mutableStateOf(bill.updatedByNote.orEmpty()) }
    val isPaid = bill.status == BillStatus.PAID
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainer,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(bill.monthLabel, style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
                    Text("Flat ${bill.flatCode} • ${bill.residentName}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                val (bg, fg, label) = billStatusStyle(bill.status)
                StatusPill(label = label, containerColor = bg, contentColor = fg, dotColor = fg)
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isPaid) ext.successContainer else colors.primaryContainer)
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = if (isPaid) "PAID (VERIFIED BY ADMIN)" else "MAINTENANCE DUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPaid) ext.onSuccessContainer else colors.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.formatInr(bill.amount),
                        style = TabularAmountStyle,
                        color = if (isPaid) ext.onSuccessContainer else colors.onPrimaryContainer
                    )
                    Text(
                        text = if (isPaid && bill.paidAtMillis != null) {
                            "Updated ${Formatters.formatDate(bill.paidAtMillis)}"
                        } else {
                            "Due by ${Formatters.formatDate(bill.dueDateMillis)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPaid) ext.onSuccessContainer else colors.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("Due Breakdown", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
            KeyValueRow("Society Maintenance", Formatters.formatInr(bill.maintenanceBase), isMono = true)
            KeyValueRow("Sinking Fund", Formatters.formatInr(bill.sinkingFund), isMono = true)
            KeyValueRow("Water Supply Charges", Formatters.formatInr(bill.waterCharge), isMono = true)
            KeyValueRow("Covered Parking", Formatters.formatInr(bill.parkingCharge), isMono = true)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.outlineVariant)
            KeyValueRow("Total Amount", Formatters.formatInr(bill.amount), isMono = true)

            if (isPaid || !bill.receiptRef.isNullOrBlank() || !bill.updatedByNote.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceVariant)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (isPaid) ext.successSolid else colors.primary
                    )
                    Column {
                        Text(bill.receiptRef?.ifBlank { "Updated by Society Admin" } ?: "Updated by Society Admin", style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
                        if (!bill.updatedByNote.isNullOrBlank()) {
                            Text(bill.updatedByNote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }

            if (isAdmin) {
                Spacer(Modifier.height(14.dp))
                Text("Admin Payment Status Update", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = receiptRef,
                    onValueChange = { receiptRef = it },
                    label = { Text("Receipt / Bank Reference (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = societyTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Admin Note (e.g., Paid via Cash / NEFT)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = societyTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!isPaid) {
                        Button(
                            onClick = { onAdminUpdateStatus(bill, BillStatus.PAID, receiptRef, note) },
                            modifier = Modifier.weight(1f).height(50.dp).testTag("admin_mark_paid_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mark as Paid")
                        }
                        if (bill.status != BillStatus.OVERDUE) {
                            OutlinedButton(
                                onClick = { onAdminUpdateStatus(bill, BillStatus.OVERDUE, receiptRef, note.ifBlank { "Marked overdue by Admin" }) },
                                modifier = Modifier.height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ext.onDangerContainer.copy(alpha = 0.5f))
                            ) { Text("Overdue", color = ext.onDangerContainer) }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onAdminUpdateStatus(bill, BillStatus.PENDING, "", note.ifBlank { "Reopened as pending by Admin" }) },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_mark_pending_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) { Text("Mark as Pending", color = colors.onSurface) }
                    }
                }
            } else {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Pay offline or directly to your Society Committee. Payment status is updated by the Society Admin only.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) { Text("Close", color = colors.onSurface) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    state: SocietyUiState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val waiting = state.visitors.filter { it.status == VisitorStatus.PENDING_APPROVAL }.take(3)
    val overdue = state.bills.filter { it.status == BillStatus.OVERDUE }.take(3)
    val pinned = state.notices.filter { it.category == NoticeCategory.EMERGENCY || it.pinned }.take(3)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainer,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Notifications", style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
            Text("Live updates from your society workspace.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

            if (waiting.isEmpty() && overdue.isEmpty() && pinned.isEmpty() && state.pendingBookingsCount == 0) {
                EmptyStateCard(Icons.Rounded.Campaign, "All caught up", "No new alerts right now.")
            }

            waiting.forEach { v ->
                SocietyCard(containerColor = ext.warningContainer, borderColor = ext.warningSolid.copy(alpha = 0.4f), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = ext.onWarningContainer)
                        Column {
                            Text("${v.name} waiting at ${v.gateName}", style = MaterialTheme.typography.titleSmall, color = ext.onWarningContainer)
                            Text("${v.vendorOrCompany.ifBlank { v.visitorType }} • Flat ${v.flatCode}", style = MaterialTheme.typography.bodySmall, color = ext.onWarningContainer.copy(alpha = 0.8f))
                        }
                    }
                }
            }

            if (state.pendingBookingsCount > 0) {
                SocietyCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = colors.primary)
                        Column {
                            Text("${state.pendingBookingsCount} pending facility request", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text("Review in Management → Bookings", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }

            overdue.forEach { b ->
                SocietyCard(containerColor = ext.dangerContainer, contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = ext.onDangerContainer)
                        Column {
                            Text("Overdue Due: Flat ${b.flatCode} (${Formatters.formatInr(b.amount)})", style = MaterialTheme.typography.titleSmall, color = ext.onDangerContainer)
                            Text("${b.residentName} • ${b.monthLabel}", style = MaterialTheme.typography.bodySmall, color = ext.onDangerContainer.copy(alpha = 0.8f))
                        }
                    }
                }
            }

            pinned.forEach { n ->
                SocietyCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = colors.secondary)
                        Column {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text(n.author, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun billStatusStyle(status: String): Triple<Color, Color, String> {
    val ext = SocietyTheme.colors
    return when (status) {
        BillStatus.PAID -> Triple(ext.successContainer, ext.onSuccessContainer, "Paid")
        BillStatus.OVERDUE -> Triple(ext.dangerContainer, ext.onDangerContainer, "Overdue")
        else -> Triple(ext.warningContainer, ext.onWarningContainer, "Pending")
    }
}

@Composable
fun visitorStatusStyle(status: String): Triple<Color, Color, String> {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    return when (status) {
        VisitorStatus.PENDING_APPROVAL -> Triple(ext.warningContainer, ext.onWarningContainer, "Waiting")
        VisitorStatus.PRE_APPROVED -> Triple(colors.primaryContainer, colors.onPrimaryContainer, "Pre-Approved")
        VisitorStatus.INSIDE -> Triple(ext.successContainer, ext.onSuccessContainer, "Inside")
        VisitorStatus.DENIED -> Triple(ext.dangerContainer, ext.onDangerContainer, "Rejected")
        else -> Triple(colors.surfaceVariant, colors.onSurfaceVariant, "Exited")
    }
}
