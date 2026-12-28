package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Villa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BillStatus
import com.example.data.model.BookingStatus
import com.example.data.model.ComplaintTicket
import com.example.data.model.FacilityBookingItem
import com.example.data.model.MaintenanceDue
import com.example.data.model.NoticeItem
import com.example.data.model.SocietyMember
import com.example.data.model.StaffEntry
import com.example.data.model.UserRole
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MonoChip
import com.example.ui.components.MonthlyCollectionChartCard
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.components.billStatusStyle
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.TabularAmountStyle
import com.example.ui.theme.WixMadeforDisplay
import com.example.util.Formatters

@Composable
fun AdminResidentsScreen(
    state: SocietyUiState,
    onAddResident: (flat: String, wing: String, name: String, phone: String, type: String, members: Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var showAdd by remember { mutableStateOf(false) }

    val filtered = remember(state.residents, query, filter) {
        state.residents.filter { r ->
            val matchesFilter = filter == "All" || r.occupancyType.equals(filter, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                r.name.contains(query, ignoreCase = true) ||
                r.flatCode.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Residents Directory", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text(
                        "${state.residents.size} units • ${state.occupiedFlats}/${state.totalFlats} occupied",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAdd = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("add_resident_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name or flat (e.g., A-402)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = societyTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Owner", "Tenant").forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Groups,
                    title = "No residents listed yet",
                    message = "Add residents manually or share your Society Join Code so they can register."
                )
            }
        } else {
            items(filtered, key = { it.id }) { res ->
                SocietyCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InitialsAvatar(res.name, colors.primaryContainer, colors.onPrimaryContainer)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(res.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                MonoChip(res.flatCode, containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer)
                            }
                            Text("${Formatters.formatIndianPhone(res.phone)} • ${res.membersCount} members", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        StatusPill(
                            label = res.occupancyType.lowercase().replaceFirstChar { it.uppercase() },
                            containerColor = if (res.occupancyType == "OWNER") ext.successContainer else ext.warningContainer,
                            contentColor = if (res.occupancyType == "OWNER") ext.onSuccessContainer else ext.onWarningContainer
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddResidentSheet(
            onDismiss = { showAdd = false },
            onSubmit = { f, w, n, p, t, m ->
                onAddResident(f, w, n, p, t, m)
                showAdd = false
            }
        )
    }
}

@Composable
fun AdminManagementScreen(
    state: SocietyUiState,
    initialTab: Int,
    onTabChange: (Int) -> Unit,
    onAddStaff: (name: String, role: String, phone: String, shift: String) -> Unit,
    onToggleDuty: (StaffEntry) -> Unit,
    onAddFacility: (name: String, category: String, capacity: String, openHours: String, rules: String, feeNote: String) -> Unit,
    onApproveBooking: (FacilityBookingItem) -> Unit,
    onRejectBooking: (FacilityBookingItem) -> Unit,
    onAdvanceComplaint: (ComplaintTicket, String, String) -> Unit,
    onPublishNotice: (String, String, String, Boolean) -> Unit,
    onDeleteNotice: (NoticeItem) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tabs = listOf("Staff", "Bookings", "Tickets", "Notices", "Amenities")
    var showAddStaff by remember { mutableStateOf(false) }
    var showAddFacility by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Surface(color = colors.background) {
            Column {
                Text(
                    text = "Society Management",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onBackground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
                )
                SecondaryScrollableTabRow(
                    selectedTabIndex = initialTab.coerceIn(0, 4),
                    containerColor = colors.background,
                    contentColor = colors.primary,
                    edgePadding = 16.dp
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = initialTab == idx,
                            onClick = { onTabChange(idx) },
                            text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("mgmt_tab_${label.lowercase()}")
                        )
                    }
                }
            }
        }

        when (initialTab.coerceIn(0, 4)) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = { showAddStaff = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Staff Member")
                        }
                    }
                    if (state.staff.isEmpty()) {
                        item { EmptyStateCard(Icons.Rounded.Badge, "No staff added yet", "Add security guards, plumbers, electricians, or housekeeping staff.") }
                    } else {
                        items(state.staff, key = { it.id }) { member ->
                            val ext = SocietyTheme.colors
                            SocietyCard {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(if (member.onDuty) ext.successContainer else colors.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Badge, contentDescription = null, tint = if (member.onDuty) ext.onSuccessContainer else ext.mutedText)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                        Text("${member.role} • ${member.shift}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = ext.mutedText, modifier = Modifier.size(13.dp))
                                            Text(Formatters.formatIndianPhone(member.phone), style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Switch(
                                            checked = member.onDuty,
                                            onCheckedChange = { onToggleDuty(member) },
                                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSecondary)
                                        )
                                        Text(if (member.onDuty) "On Duty" else "Off", style = MaterialTheme.typography.labelSmall, color = if (member.onDuty) ext.successSolid else ext.mutedText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.bookings.isEmpty()) {
                        item { EmptyStateCard(Icons.Rounded.EventAvailable, "No booking requests", "Amenity requests from residents will show up here.") }
                    } else {
                        items(state.bookings, key = { it.id }) { booking ->
                            val ext = SocietyTheme.colors
                            val (bg, fg) = when (booking.status) {
                                BookingStatus.APPROVED -> ext.successContainer to ext.onSuccessContainer
                                BookingStatus.REJECTED -> ext.dangerContainer to ext.onDangerContainer
                                else -> ext.warningContainer to ext.onWarningContainer
                            }
                            SocietyCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(booking.facilityName, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                    StatusPill(booking.status.lowercase().replaceFirstChar { it.uppercase() }, bg, fg)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("Flat ${booking.flatCode} • ${booking.bookedBy}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                Text("${booking.dateLabel} • ${booking.timeSlot}", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
                                if (booking.status == BookingStatus.PENDING) {
                                    Spacer(Modifier.height(12.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { onApproveBooking(booking) },
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Approve")
                                        }
                                        OutlinedButton(
                                            onClick = { onRejectBooking(booking) },
                                            modifier = Modifier.height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, colors.outlineVariant)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, tint = ext.onDangerContainer, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject", color = ext.onDangerContainer)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> HelpdeskScreen(
                state = state,
                isAdminView = true,
                onRaiseComplaint = { _, _, _, _, _ -> },
                onAdvanceComplaint = onAdvanceComplaint
            )
            3 -> NoticesScreen(
                state = state,
                canPublish = true,
                onPublishNotice = onPublishNotice,
                onDeleteNotice = onDeleteNotice
            )
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = { showAddFacility = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_facility_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Facility / Amenity")
                        }
                    }
                    if (state.facilities.isEmpty()) {
                        item { EmptyStateCard(Icons.Rounded.Villa, "No amenities configured", "Add your Clubhouse, Badminton Court, Gym, or Terrace Hall for residents to book.") }
                    } else {
                        items(state.facilities, key = { it.id }) { fac ->
                            SocietyCard {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.primaryContainer), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Villa, contentDescription = null, tint = colors.primary)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fac.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                        Text("${fac.category} • ${fac.capacity} • ${fac.openHours}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                        if (fac.rules.isNotBlank()) Text(fac.rules, style = MaterialTheme.typography.bodySmall, color = SocietyTheme.colors.mutedText)
                                    }
                                    StatusPill(fac.feeNote.ifBlank { "Included" }, colors.primaryContainer, colors.onPrimaryContainer)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStaff) {
        AddStaffSheet(
            onDismiss = { showAddStaff = false },
            onSubmit = { n, r, p, s ->
                onAddStaff(n, r, p, s)
                showAddStaff = false
            }
        )
    }

    if (showAddFacility) {
        AddFacilitySheet(
            onDismiss = { showAddFacility = false },
            onSubmit = { n, c, cap, h, r, fee ->
                onAddFacility(n, c, cap, h, r, fee)
                showAddFacility = false
            }
        )
    }
}

@Composable
fun AdminReportsScreen(
    state: SocietyUiState,
    onSelectBill: (MaintenanceDue) -> Unit,
    onCreateDue: (residentUid: String, flat: String, name: String, month: String, base: Long, sinking: Long, water: Long, parking: Long) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    var showGenBill by remember { mutableStateOf(false) }

    val wings = remember(state.bills) {
        state.bills.map { it.flatCode.substringBefore("-").uppercase() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dues & Reports", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text("Offline payments updated by Admin only", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                Button(
                    onClick = { showGenBill = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("reports_gen_bill_button")
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Due")
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(20.dp), color = ext.heroCard, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("TOTAL COLLECTED (ADMIN RECORDED)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC5D5EE))
                    Spacer(Modifier.height(4.dp))
                    Text(Formatters.formatInr(state.collectedTotal), style = TabularAmountStyle.copy(fontSize = 32.sp), color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Pending Dues: ${Formatters.formatInr(state.pendingDuesTotal)} (${state.pendingBillsCount} unpaid)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC5D5EE)
                    )
                }
            }
        }

        if (state.monthlyCollectionSeries.isNotEmpty()) {
            item { MonthlyCollectionChartCard(points = state.monthlyCollectionSeries) }
        }

        if (wings.isNotEmpty()) {
            item {
                SocietyCard {
                    Text("Wing-wise Collection", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Spacer(Modifier.height(10.dp))
                    wings.forEach { wing ->
                        val wingBills = state.bills.filter { it.flatCode.startsWith("$wing-") || it.flatCode.equals(wing, ignoreCase = true) }
                        val paid = wingBills.filter { it.status == BillStatus.PAID }.sumOf { it.amount }
                        val total = wingBills.sumOf { it.amount }.coerceAtLeast(1L)
                        val ratio = (paid.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        val pct = (ratio * 100).toInt()
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Wing $wing", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
                                Text("${Formatters.formatInr(paid)} • $pct%", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(5.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(colors.surfaceVariant)) {
                                Box(modifier = Modifier.fillMaxWidth(ratio.coerceAtLeast(0.04f)).fillMaxHeight().clip(CircleShape).background(if (pct >= 60) EmeraldSecondary else SaffronWarning))
                            }
                        }
                    }
                }
            }
        }

        item { Text("All Maintenance Dues (${state.bills.size})", style = MaterialTheme.typography.titleMedium, color = colors.onBackground) }
        if (state.bills.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Assessment,
                    title = "No dues recorded yet",
                    message = "Tap \"Add Due\" above to publish a flat's maintenance due. Residents view dues read-only."
                )
            }
        } else {
            items(state.bills, key = { "rep_bill_${it.id}" }) { bill ->
                val (bg, fg, label) = billStatusStyle(bill.status)
                SocietyCard(onClick = { onSelectBill(bill) }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Flat ${bill.flatCode}", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                                StatusPill(label, bg, fg, dotColor = fg)
                            }
                            Text("${bill.residentName} • ${bill.monthLabel}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            Text("Tap to update payment status", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                        }
                        Text(Formatters.formatInr(bill.amount), fontFamily = WixMadeforDisplay, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = colors.onSurface)
                    }
                }
            }
        }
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddResidentSheet(
    onDismiss: () -> Unit,
    onSubmit: (flat: String, wing: String, name: String, phone: String, type: String, members: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var flat by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("OWNER") }
    var members by remember { mutableStateOf("2") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Resident", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(value = flat, onValueChange = { flat = it.uppercase().take(10); errorMsg = null }, label = { Text("Flat Code (e.g., A-501)") }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Full Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10) }, label = { Text("Mobile") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = members, onValueChange = { members = it.filter { ch -> ch.isDigit() }.take(2) }, label = { Text("Members") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.width(100.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("OWNER", "TENANT").forEach { t ->
                    FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) })
                }
            }
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    when {
                        flat.isBlank() -> errorMsg = "Enter a flat code."
                        name.isBlank() -> errorMsg = "Enter the resident's full name."
                        else -> {
                            val w = flat.trim().substringBefore("-").firstOrNull()?.uppercase() ?: "A"
                            onSubmit(flat.trim(), w, name.trim(), phone.trim(), type, members.toIntOrNull()?.coerceAtLeast(1) ?: 1)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save Resident") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateDueSheet(
    members: List<SocietyMember>,
    onDismiss: () -> Unit,
    onSubmit: (residentUid: String, flat: String, name: String, month: String, base: Long, sinking: Long, water: Long, parking: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val residentMembers = remember(members) { members.filter { it.parsedRole == UserRole.RESIDENT } }
    var selectedUid by remember { mutableStateOf("") }
    var flat by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var base by remember { mutableStateOf("") }
    var sinking by remember { mutableStateOf("0") }
    var water by remember { mutableStateOf("0") }
    var parking by remember { mutableStateOf("0") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val total = (base.toLongOrNull() ?: 0L) + (sinking.toLongOrNull() ?: 0L) + (water.toLongOrNull() ?: 0L) + (parking.toLongOrNull() ?: 0L)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Maintenance Due", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            if (residentMembers.isNotEmpty()) {
                Text("Select joined resident (auto-links account):", style = MaterialTheme.typography.labelSmall, color = SocietyTheme.colors.mutedText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(residentMembers, key = { it.userId }) { m ->
                        FilterChip(
                            selected = selectedUid == m.userId,
                            onClick = {
                                selectedUid = m.userId
                                flat = m.flatCode
                                name = m.displayName
                                errorMsg = null
                            },
                            label = { Text("${m.flatCode} • ${m.displayName.substringBefore(" ")}") }
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = flat, onValueChange = { flat = it.uppercase().take(10); errorMsg = null }, label = { Text("Flat Code") }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.width(120.dp))
                OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Resident Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = month, onValueChange = { month = it; errorMsg = null }, label = { Text("Billing Month (e.g., January 2027)") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = base, onValueChange = { base = it.filter { ch -> ch.isDigit() } }, label = { Text("Base ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = sinking, onValueChange = { sinking = it.filter { ch -> ch.isDigit() } }, label = { Text("Sinking ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = water, onValueChange = { water = it.filter { ch -> ch.isDigit() } }, label = { Text("Water ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = parking, onValueChange = { parking = it.filter { ch -> ch.isDigit() } }, label = { Text("Parking ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
            }
            Text("Total Due: ${Formatters.formatInr(total)} • Payment status updated by Admin only.", style = MaterialTheme.typography.bodySmall, color = SocietyTheme.colors.mutedText)
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    when {
                        flat.isBlank() -> errorMsg = "Enter a flat code."
                        name.isBlank() -> errorMsg = "Enter resident name."
                        month.isBlank() -> errorMsg = "Enter the billing month."
                        total <= 0L -> errorMsg = "Enter at least one charge greater than ₹0."
                        else -> onSubmit(
                            selectedUid,
                            flat.trim(),
                            name.trim(),
                            month.trim(),
                            base.toLongOrNull() ?: 0L,
                            sinking.toLongOrNull() ?: 0L,
                            water.toLongOrNull() ?: 0L,
                            parking.toLongOrNull() ?: 0L
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Publish Due") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStaffSheet(
    onDismiss: () -> Unit,
    onSubmit: (name: String, role: String, phone: String, shift: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Security Guard") }
    var phone by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf("Morning • 6 AM – 2 PM") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Staff Member", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Full Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (Guard, Plumber, Electrician...)") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10) }, label = { Text("Mobile (+91)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = shift, onValueChange = { shift = it }, label = { Text("Assigned Shift") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    if (name.isBlank()) errorMsg = "Enter staff name."
                    else onSubmit(name.trim(), role.trim().ifBlank { "Support" }, phone.trim(), shift.trim())
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Add Staff") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFacilitySheet(
    onDismiss: () -> Unit,
    onSubmit: (name: String, category: String, capacity: String, openHours: String, rules: String, feeNote: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Events") }
    var capacity by remember { mutableStateOf("50 guests") }
    var openHours by remember { mutableStateOf("7 AM – 10 PM") }
    var rules by remember { mutableStateOf("") }
    var feeNote by remember { mutableStateOf("Included") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Society Amenity", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Amenity Name (e.g., Clubhouse Hall)") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Events", "Sports", "Wellness").forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = capacity, onValueChange = { capacity = it }, label = { Text("Capacity") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = openHours, onValueChange = { openHours = it }, label = { Text("Open Hours") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = feeNote, onValueChange = { feeNote = it }, label = { Text("Usage Note (e.g., Included, Deposit at office)") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = rules, onValueChange = { rules = it }, label = { Text("Rules (optional)") }, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            if (errorMsg != null) Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    if (name.isBlank()) errorMsg = "Enter amenity name."
                    else onSubmit(name.trim(), category, capacity.trim(), openHours.trim(), rules.trim(), feeNote.trim().ifBlank { "Included" })
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save Amenity") }
        }
    }
}
