package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComplaintStatus
import com.example.data.model.MaintenanceDue
import com.example.data.model.NoticeCategory
import com.example.data.model.VisitorEntry
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.L
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.TabularAmountStyle
import com.example.util.Formatters

@Composable
fun ResidentHomeScreen(
    state: SocietyUiState,
    onViewDueClick: (MaintenanceDue) -> Unit,
    onOpenServiceSub: (Int) -> Unit,
    onOpenVisitors: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenProfile: () -> Unit,
    onApproveVisitor: (VisitorEntry) -> Unit,
    onDenyVisitor: (VisitorEntry) -> Unit,
    onViewPass: (VisitorEntry) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${L.strings.greetingMorning}, ${state.userName.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onBackground
                    )
                    Text(
                        text = state.societyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                MonoChip(
                    text = "FLAT ${state.residentFlat}",
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer
                )
            }
        }

        // Maintenance Dues Card (Read-only — payment status updated by Admin only)
        item {
            val pendingBill = state.residentPendingBill
            if (pendingBill != null) {
                Surface(shape = RoundedCornerShape(20.dp), color = ext.heroCard, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "DUE • ${pendingBill.monthLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFC5D5EE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.clip(CircleShape).background(SaffronWarning).padding(horizontal = 10.dp, vertical = 3.dp)) {
                                Text("Due ${Formatters.formatDate(pendingBill.dueDateMillis).take(6)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2A1200))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(Formatters.formatInr(pendingBill.amount), style = TabularAmountStyle.copy(fontSize = 34.sp, lineHeight = 40.sp), color = Color.White)
                        Text("Payment status is updated by the Society Admin.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D5EE))
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onViewDueClick(pendingBill) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary, contentColor = Color.White),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("home_view_due_button")
                            ) {
                                Text(L.strings.payNow, style = MaterialTheme.typography.labelLarge)
                            }
                            Surface(
                                onClick = { onOpenServiceSub(0) },
                                shape = RoundedCornerShape(12.dp),
                                color = ext.heroCardAlt,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                    Text("All Dues", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }
            } else {
                SocietyCard(containerColor = ext.successContainer, borderColor = EmeraldSecondary.copy(alpha = 0.35f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(EmeraldSecondary), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("No Pending Dues", style = MaterialTheme.typography.titleMedium, color = ext.onSuccessContainer, fontWeight = FontWeight.Bold)
                            Text("Payment records are maintained by your Society Admin.", style = MaterialTheme.typography.bodySmall, color = ext.onSuccessContainer.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }

        // Quick Services
        item {
            SectionHeader(title = L.strings.quickServices)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickServiceTile("Visitors", Icons.Rounded.QrCode2, colors.primary, colors.primaryContainer, "qs_visitors", onOpenVisitors, Modifier.weight(1f))
                QuickServiceTile("Complaint", Icons.Rounded.SupportAgent, ext.onWarningContainer, ext.warningContainer, "qs_complaint", { onOpenServiceSub(1) }, Modifier.weight(1f))
                QuickServiceTile("Facility", Icons.Rounded.EventAvailable, ext.onSuccessContainer, ext.successContainer, "qs_facility", { onOpenServiceSub(2) }, Modifier.weight(1f))
                QuickServiceTile("Vehicles", Icons.Rounded.DirectionsCar, colors.onSurface, colors.surfaceVariant, "qs_vehicles", onOpenProfile, Modifier.weight(1f))
            }
        }

        if (state.residentPendingApprovals.isNotEmpty()) {
            item { SectionHeader(title = "Visitor Approval (${state.residentPendingApprovals.size})") }
            items(state.residentPendingApprovals, key = { "res_apr_${it.id}" }) { visitor ->
                SocietyCard(borderColor = ext.warningSolid.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(ext.warningContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = ext.onWarningContainer)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(visitor.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("${visitor.vendorOrCompany.ifBlank { visitor.visitorType }} • ${visitor.gateName}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        StatusPill("At Gate", ext.warningContainer, ext.onWarningContainer, dotColor = ext.warningSolid)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onApproveVisitor(visitor) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(L.strings.approveEntry)
                        }
                        OutlinedButton(
                            onClick = { onDenyVisitor(visitor) },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = ext.onDangerContainer, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(L.strings.rejectEntry, color = ext.onDangerContainer)
                        }
                    }
                }
            }
        }

        // Complaint Status
        val activeCmp = state.residentComplaints.firstOrNull { it.status != ComplaintStatus.RESOLVED }
        if (activeCmp != null) {
            item {
                SectionHeader(title = "Complaint Status", actionLabel = "View all", onActionClick = { onOpenServiceSub(1) })
                Spacer(Modifier.height(6.dp))
                SocietyCard(onClick = { onOpenServiceSub(1) }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        MonoChip(activeCmp.ticketId)
                        StatusPill(activeCmp.status.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }, colors.primaryContainer, colors.onPrimaryContainer)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(activeCmp.title, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                    Spacer(Modifier.height(10.dp))
                    ComplaintTimelineMini(activeStatus = activeCmp.status)
                }
            }
        }

        if (state.residentActivePasses.isNotEmpty()) {
            item {
                SectionHeader(title = "Recent Visitors", actionLabel = "See all", onActionClick = onOpenVisitors)
            }
            items(state.residentActivePasses.take(2), key = { "res_rv_${it.id}" }) { pass ->
                VisitorPassCard(pass = pass, onClick = { onViewPass(pass) })
            }
        }

        item {
            SectionHeader(title = "Notices & Announcements", actionLabel = "Board", onActionClick = onOpenNotices)
        }
        if (state.notices.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.EventAvailable, "No notices yet", "Updates from your Society Admin will appear here.") }
        } else {
            items(state.notices.take(2), key = { "res_nt_${it.id}" }) { n ->
                val (bg, fg) = when (n.category) {
                    NoticeCategory.FESTIVAL -> ext.successContainer to ext.onSuccessContainer
                    NoticeCategory.EMERGENCY -> ext.dangerContainer to ext.onDangerContainer
                    NoticeCategory.MAINTENANCE -> ext.warningContainer to ext.onWarningContainer
                    else -> colors.primaryContainer to colors.onPrimaryContainer
                }
                SocietyCard(onClick = onOpenNotices) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill(n.category.lowercase().replaceFirstChar { it.uppercase() }, bg, fg)
                        Text(Formatters.formatDate(n.createdAt?.toDate()?.time ?: System.currentTimeMillis()), style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(n.title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Standard national emergency helplines
        item {
            SectionHeader(title = L.strings.emergencyContacts)
            Spacer(Modifier.height(8.dp))
            val contacts = listOf(
                Triple("Police", "100", Icons.Rounded.LocalPolice),
                Triple("Fire", "101", Icons.Rounded.LocalFireDepartment),
                Triple("Ambulance", "108", Icons.Rounded.LocalHospital),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(contacts) { (label, num, icon) ->
                    Surface(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainer,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(ext.dangerContainer), contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = label, tint = ext.onDangerContainer, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
                                Text(num, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            }
                            Icon(Icons.Rounded.Call, contentDescription = "Call $label", tint = ext.successSolid, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickServiceTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag(tag).clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bg), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
