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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BillStatus
import com.example.data.model.MaintenanceDue
import com.example.data.model.VisitorEntry
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricTile
import com.example.ui.components.MonoChip
import com.example.ui.components.MonthlyCollectionChartCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.components.billStatusStyle
import com.example.ui.theme.L
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.WixMadeforDisplay
import com.example.util.Formatters

@Composable
fun AdminOverviewScreen(
    state: SocietyUiState,
    onOpenResidents: () -> Unit,
    onOpenManagementTab: (Int) -> Unit,
    onOpenReports: () -> Unit,
    onViewVisitor: (VisitorEntry) -> Unit,
    onSelectBill: (MaintenanceDue) -> Unit,
    onAddResident: (flat: String, wing: String, name: String, phone: String, type: String, members: Int) -> Unit,
    onCreateDue: (residentUid: String, flat: String, name: String, month: String, base: Long, sinking: Long, water: Long, parking: Long) -> Unit,
    onAddStaff: (name: String, role: String, phone: String, shift: String) -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val clipboard = LocalClipboardManager.current
    var showAddResident by remember { mutableStateOf(false) }
    var showGenBill by remember { mutableStateOf(false) }
    var showAddStaff by remember { mutableStateOf(false) }

    val occupancyPct = if (state.totalFlats > 0) (state.occupiedFlats * 100 / state.totalFlats).coerceAtMost(100) else 0
    val paidDues = remember(state.bills) { state.bills.filter { it.status == BillStatus.PAID }.take(3) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${L.strings.greetingMorning}, ${state.userName.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onBackground
                    )
                    Text(
                        text = "Managing Committee • ${state.societyName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                MonoChip(
                    text = "ADMIN",
                    containerColor = ext.warningContainer,
                    contentColor = ext.onWarningContainer
                )
            }
        }

        if (state.societyJoinCode.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryContainer,
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SOCIETY JOIN CODE", style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer.copy(alpha = 0.78f))
                            Text(
                                text = state.societyJoinCode,
                                fontFamily = WixMadeforDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = colors.primary
                            )
                            Text("Share this code with residents & security to join", style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer)
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(state.societyJoinCode))
                                onCopyMessage("Society Join Code copied: ${state.societyJoinCode}")
                            },
                            modifier = Modifier.testTag("copy_join_code_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy society join code", tint = colors.primary)
                        }
                    }
                }
            }
        }

        // 4 Admin Statistics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricTile(
                        label = "Total Flats",
                        value = state.totalFlats.toString(),
                        subtitle = state.society?.city?.ifBlank { "Registered units" } ?: "Registered units",
                        icon = Icons.Rounded.Apartment,
                        iconTint = colors.primary,
                        iconBg = colors.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Occupied Flats",
                        value = state.occupiedFlats.toString(),
                        subtitle = if (state.totalFlats > 0) "$occupancyPct% occupancy" else "Add residents",
                        icon = Icons.Rounded.HomeWork,
                        iconTint = ext.onSuccessContainer,
                        iconBg = ext.successContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricTile(
                        label = "Total Residents",
                        value = state.totalResidentsCount.toString(),
                        subtitle = "${state.members.size} app accounts",
                        icon = Icons.Rounded.Groups,
                        iconTint = colors.primary,
                        iconBg = colors.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Pending Dues",
                        value = Formatters.formatInr(state.pendingDuesTotal),
                        subtitle = "${state.pendingBillsCount} dues unpaid",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        iconTint = ext.onWarningContainer,
                        iconBg = ext.warningContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Monthly Collection Graph (real data only)
        item {
            if (state.monthlyCollectionSeries.isNotEmpty()) {
                MonthlyCollectionChartCard(points = state.monthlyCollectionSeries)
            } else {
                EmptyStateCard(
                    icon = Icons.Rounded.Assessment,
                    title = "No payment history yet",
                    message = "Add maintenance dues and mark received payments as Paid to build your collection trend."
                )
            }
        }

        // 5 Quick Actions
        item {
            SectionHeader(title = L.strings.quickActions)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    AdminQuickActionCard("Add Resident", Icons.Rounded.PersonAdd, colors.primaryContainer, colors.primary, "admin_qa_resident") {
                        showAddResident = true
                    }
                }
                item {
                    AdminQuickActionCard("Add Due", Icons.Rounded.ReceiptLong, ext.successContainer, ext.onSuccessContainer, "admin_qa_bill") {
                        showGenBill = true
                    }
                }
                item {
                    AdminQuickActionCard("Create Notice", Icons.Rounded.Campaign, ext.warningContainer, ext.onWarningContainer, "admin_qa_notice") {
                        onOpenManagementTab(3)
                    }
                }
                item {
                    AdminQuickActionCard("Add Staff", Icons.Rounded.Badge, colors.primaryContainer, colors.primary, "admin_qa_staff") {
                        showAddStaff = true
                    }
                }
                item {
                    AdminQuickActionCard("Dues & Reports", Icons.Rounded.Assessment, ext.successContainer, ext.onSuccessContainer, "admin_qa_reports") {
                        onOpenReports()
                    }
                }
            }
        }

        // Recent Complaints
        item {
            SectionHeader(
                title = "Recent Complaints",
                actionLabel = "Manage",
                onActionClick = { onOpenManagementTab(2) }
            )
        }
        if (state.complaints.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.SupportAgent,
                    title = "No complaints yet",
                    message = "Resident helpdesk tickets will appear here for tracking."
                )
            }
        } else {
            items(state.complaints.take(2), key = { "adm_cmp_${it.id}" }) { c ->
                SocietyCard(onClick = { onOpenManagementTab(2) }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MonoChip(c.ticketId)
                            MonoChip(c.flatCode, containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer)
                        }
                        StatusPill(
                            label = c.status.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                            containerColor = ext.warningContainer,
                            contentColor = ext.onWarningContainer
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(c.title, style = MaterialTheme.typography.titleSmall, color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                    Text("${c.category} • Assigned: ${c.assignedStaff}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                }
            }
        }

        // Visitor Activity
        item {
            SectionHeader(
                title = "Visitor Activity (${state.visitorsInsideCount} Inside)"
            )
        }
        if (state.visitors.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.QrCode2,
                    title = "No visitor activity yet",
                    message = "Gate entries and resident QR passes will appear here live."
                )
            }
        } else {
            items(state.visitors.take(2), key = { "adm_vis_${it.id}" }) { v ->
                VisitorPassCard(pass = v, showFlatCode = true, onClick = { onViewVisitor(v) })
            }
        }

        // Recently Marked Paid
        item {
            SectionHeader(
                title = "Recently Paid Dues",
                actionLabel = "All dues",
                onActionClick = onOpenReports
            )
        }
        if (paidDues.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Verified,
                    title = "No recorded payments yet",
                    message = "Tap any due in Reports to mark payment received offline."
                )
            }
        } else {
            items(paidDues, key = { "adm_txn_${it.id}" }) { bill ->
                val (bg, fg, label) = billStatusStyle(bill.status)
                SocietyCard(onClick = { onSelectBill(bill) }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(ext.successContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = ext.successSolid, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${bill.residentName} • ${bill.flatCode}", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text(
                                "${bill.monthLabel}${if (!bill.receiptRef.isNullOrBlank()) " • Ref: ${bill.receiptRef}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.formatInr(bill.amount), fontFamily = WixMadeforDisplay, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ext.successSolid)
                            StatusPill(label, bg, fg)
                        }
                    }
                }
            }
        }
    }

    if (showAddResident) {
        AddResidentSheet(
            onDismiss = { showAddResident = false },
            onSubmit = { f, w, n, p, t, m ->
                onAddResident(f, w, n, p, t, m)
                showAddResident = false
                onOpenResidents()
            }
        )
    }

    if (showGenBill) {
        GenerateDueSheet(
            members = state.members,
            onDismiss = { showGenBill = false },
            onSubmit = { uid, f, n, m, base, sinking, water, parking ->
                onCreateDue(uid, f, n, m, base, sinking, water, parking)
                showGenBill = false
            }
        )
    }

    if (showAddStaff) {
        AddStaffSheet(
            onDismiss = { showAddStaff = false },
            onSubmit = { n, r, p, s ->
                onAddStaff(n, r, p, s)
                showAddStaff = false
                onOpenManagementTab(0)
            }
        )
    }
}

@Composable
private fun AdminQuickActionCard(
    label: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
