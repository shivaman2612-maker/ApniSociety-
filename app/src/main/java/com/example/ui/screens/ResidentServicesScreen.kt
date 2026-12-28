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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.Villa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingStatus
import com.example.data.model.ComplaintTicket
import com.example.data.model.FacilityItem
import com.example.data.model.MaintenanceDue
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SocietyTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ResidentServicesScreen(
    state: SocietyUiState,
    selectedSubTab: Int,
    onSubTabChange: (Int) -> Unit,
    onSelectBill: (MaintenanceDue) -> Unit,
    onRaiseComplaint: (String, String, String, String, String?) -> Unit,
    onAdvanceComplaint: (ComplaintTicket, String, String) -> Unit,
    onRequestBooking: (FacilityItem, String, String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Surface(color = colors.background) {
            SecondaryTabRow(
                selectedTabIndex = selectedSubTab.coerceIn(0, 2),
                containerColor = colors.background,
                contentColor = colors.primary
            ) {
                Tab(selected = selectedSubTab == 0, onClick = { onSubTabChange(0) }, text = { Text("Dues") }, modifier = Modifier.testTag("srv_tab_bills"))
                Tab(selected = selectedSubTab == 1, onClick = { onSubTabChange(1) }, text = { Text("Complaints") }, modifier = Modifier.testTag("srv_tab_complaints"))
                Tab(selected = selectedSubTab == 2, onClick = { onSubTabChange(2) }, text = { Text("Facilities") }, modifier = Modifier.testTag("srv_tab_facilities"))
            }
        }
        when (selectedSubTab.coerceIn(0, 2)) {
            0 -> BillsScreen(state = state, isAdminView = false, onSelectBill = onSelectBill)
            1 -> HelpdeskScreen(state = state, isAdminView = false, onRaiseComplaint = onRaiseComplaint, onAdvanceComplaint = onAdvanceComplaint)
            else -> FacilityBookingScreen(state = state, onRequestBooking = onRequestBooking)
        }
    }
}

@Composable
fun FacilityBookingScreen(
    state: SocietyUiState,
    onRequestBooking: (FacilityItem, String, String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    var selectedFacilityForSheet by remember { mutableStateOf<FacilityItem?>(null) }

    val dates = remember {
        val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())
        val cal = Calendar.getInstance()
        (0..5).map { offset ->
            cal.timeInMillis = System.currentTimeMillis() + offset * 86_400_000L
            fmt.format(cal.time)
        }
    }
    val year = remember { Calendar.getInstance().get(Calendar.YEAR) }
    var activeDate by remember { mutableStateOf(dates.first()) }

    val myBookings = remember(state.bookings, state.residentFlat, state.userProfile) {
        state.bookings.filter { it.userId == state.userProfile?.userId || it.flatCode == state.residentFlat }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Facility Booking", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                Text("Reserve society amenities for your flat", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }

        // Calendar Date Strip
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text("Select Date", style = MaterialTheme.typography.labelLarge, color = colors.onBackground)
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dates) { date ->
                    val selected = date == activeDate
                    Surface(
                        onClick = { activeDate = date },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.primary else colors.surfaceContainer,
                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(date.substringAfter(" "), style = MaterialTheme.typography.labelSmall, color = if (selected) colors.onPrimary.copy(alpha = 0.8f) else ext.mutedText)
                            Text(date.substringBefore(" "), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (selected) colors.onPrimary else colors.onSurface)
                        }
                    }
                }
            }
        }

        item { Text("Available Amenities", style = MaterialTheme.typography.titleMedium, color = colors.onBackground) }

        if (state.facilities.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Villa,
                    title = "No amenities listed yet",
                    message = "Once your society Admin adds amenities, you can request booking slots here."
                )
            }
        } else {
            items(state.facilities, key = { it.id }) { facility ->
                val icon = when (facility.category) {
                    "Sports" -> Icons.Rounded.SportsTennis
                    "Wellness" -> Icons.Rounded.Pool
                    "Events" -> Icons.Rounded.EventAvailable
                    else -> Icons.Rounded.Villa
                }
                SocietyCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(colors.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(facility.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("${facility.capacity} • ${facility.openHours}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        StatusPill(
                            label = facility.feeNote.ifBlank { "Included" },
                            containerColor = ext.successContainer,
                            contentColor = ext.onSuccessContainer
                        )
                    }
                    if (facility.rules.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(facility.rules, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { selectedFacilityForSheet = facility },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("book_facility_${facility.id}")
                    ) {
                        Text("Check Slots & Book ($activeDate)")
                    }
                }
            }
        }

        item { Text("My Booking Requests", style = MaterialTheme.typography.titleMedium, color = colors.onBackground) }
        if (myBookings.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.EventAvailable, "No bookings yet", "Reserve an amenity above to see approval status here.") }
        } else {
            items(myBookings, key = { "bk_${it.id}" }) { bk ->
                val (bg, fg) = when (bk.status) {
                    BookingStatus.APPROVED -> ext.successContainer to ext.onSuccessContainer
                    BookingStatus.REJECTED -> ext.dangerContainer to ext.onDangerContainer
                    else -> ext.warningContainer to ext.onWarningContainer
                }
                SocietyCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bk.facilityName, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text("${bk.dateLabel} • ${bk.timeSlot}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        StatusPill(bk.status.lowercase().replaceFirstChar { it.uppercase() }, bg, fg)
                    }
                }
            }
        }
    }

    selectedFacilityForSheet?.let { fac ->
        FacilitySlotSheet(
            facility = fac,
            dateLabel = "$activeDate $year",
            onDismiss = { selectedFacilityForSheet = null },
            onConfirm = { slot ->
                onRequestBooking(fac, "$activeDate $year", slot)
                selectedFacilityForSheet = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FacilitySlotSheet(
    facility: FacilityItem,
    dateLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val slots = listOf("07:00 AM – 09:00 AM", "10:00 AM – 12:00 PM", "04:00 PM – 06:00 PM", "06:00 PM – 09:00 PM")
    var selectedSlot by remember { mutableStateOf(slots.last()) }
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = colors.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Book ${facility.name}", style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = ext.mutedText, modifier = Modifier.size(16.dp))
                Text("${facility.capacity} • $dateLabel", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Text("Available Time Slots", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
            slots.forEach { slot ->
                val selected = slot == selectedSlot
                Surface(
                    onClick = { selectedSlot = slot },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.primaryContainer else colors.surfaceContainer,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = if (selected) colors.primary else ext.mutedText, modifier = Modifier.size(18.dp))
                        Text(slot, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
            Button(
                onClick = { onConfirm(selectedSlot) },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_booking_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)
            ) {
                Text("Request Slot")
            }
        }
    }
}
