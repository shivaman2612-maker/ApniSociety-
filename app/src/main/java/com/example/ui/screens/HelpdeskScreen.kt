package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ComplaintPriority
import com.example.data.model.ComplaintStatus
import com.example.data.model.ComplaintTicket
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoChip
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.WixMadeforDisplay
import com.example.util.Formatters

@Composable
fun HelpdeskScreen(
    state: SocietyUiState,
    isAdminView: Boolean,
    onRaiseComplaint: (category: String, title: String, description: String, priority: String, photoUri: String?) -> Unit,
    onAdvanceComplaint: (complaint: ComplaintTicket, nextStatus: String, staffName: String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    var activeFilter by remember { mutableStateOf("All") }
    var showRaiseSheet by remember { mutableStateOf(false) }

    val sourceList = if (isAdminView) state.complaints else state.residentComplaints
    val filtered = remember(sourceList, activeFilter) {
        when (activeFilter) {
            "Submitted" -> sourceList.filter { it.status == ComplaintStatus.SUBMITTED }
            "Review" -> sourceList.filter { it.status == ComplaintStatus.UNDER_REVIEW }
            "In Progress" -> sourceList.filter { it.status == ComplaintStatus.IN_PROGRESS }
            "Resolved" -> sourceList.filter { it.status == ComplaintStatus.RESOLVED }
            else -> sourceList
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (isAdminView) "Complaint Queue" else "Complaints", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text(if (isAdminView) "Move tickets through 4-stage resolution" else "Track status timeline with photo evidence", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                if (!isAdminView) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { showRaiseSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("raise_complaint_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Raise")
                    }
                }
            }
        }

        // Counters strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniCountTile("Submitted", sourceList.count { it.status == ComplaintStatus.SUBMITTED }, ext.warningContainer, ext.onWarningContainer, Modifier.weight(1f))
                MiniCountTile("Review", sourceList.count { it.status == ComplaintStatus.UNDER_REVIEW }, colors.primaryContainer, colors.onPrimaryContainer, Modifier.weight(1f))
                MiniCountTile("Working", sourceList.count { it.status == ComplaintStatus.IN_PROGRESS }, colors.primaryContainer, colors.onPrimaryContainer, Modifier.weight(1f))
                MiniCountTile("Resolved", sourceList.count { it.status == ComplaintStatus.RESOLVED }, ext.successContainer, ext.onSuccessContainer, Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Submitted", "In Progress", "Resolved").forEach { label ->
                    FilterChip(selected = activeFilter == label, onClick = { activeFilter = label }, label = { Text(label, style = MaterialTheme.typography.labelSmall) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.SupportAgent, "No complaints here", "All clear in this status view.") }
        } else {
            items(filtered, key = { it.id }) { complaint ->
                ComplaintTimelineCard(
                    complaint = complaint,
                    isAdminView = isAdminView,
                    onAdvance = { nextStatus ->
                        val assignedStaff = if (complaint.assignedStaff != "Unassigned" && complaint.assignedStaff.isNotBlank()) {
                            complaint.assignedStaff
                        } else {
                            state.staff.firstOrNull { it.onDuty }?.name ?: "Committee Team"
                        }
                        onAdvanceComplaint(complaint, nextStatus, assignedStaff)
                    }
                )
            }
        }
    }

    if (showRaiseSheet) {
        RaiseComplaintSheet(
            onDismiss = { showRaiseSheet = false },
            onSubmit = { category, title, description, priority, photoUri ->
                onRaiseComplaint(category, title, description, priority, photoUri)
                showRaiseSheet = false
            }
        )
    }
}

@Composable
private fun MiniCountTile(label: String, count: Int, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    SocietyCard(modifier = modifier, containerColor = bg, borderColor = bg, contentPadding = PaddingValues(10.dp)) {
        Text(count.toString(), fontFamily = WixMadeforDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = fg)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = fg.copy(alpha = 0.85f), maxLines = 1)
    }
}

@Composable
private fun ComplaintTimelineCard(
    complaint: ComplaintTicket,
    isAdminView: Boolean,
    onAdvance: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val (bg, fg, label) = when (complaint.status) {
        ComplaintStatus.RESOLVED -> Triple(ext.successContainer, ext.onSuccessContainer, "Resolved")
        ComplaintStatus.IN_PROGRESS -> Triple(colors.primaryContainer, colors.onPrimaryContainer, "In Progress")
        ComplaintStatus.UNDER_REVIEW -> Triple(colors.primaryContainer, colors.onPrimaryContainer, "Under Review")
        else -> Triple(ext.warningContainer, ext.onWarningContainer, "Submitted")
    }
    val createdMs = complaint.createdAt?.toDate()?.time ?: System.currentTimeMillis()

    SocietyCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MonoChip(complaint.ticketId)
                if (isAdminView) MonoChip(complaint.flatCode, containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer)
            }
            StatusPill(label, bg, fg, dotColor = fg)
        }
        Spacer(Modifier.height(10.dp))
        Text(complaint.title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
        Spacer(Modifier.height(4.dp))
        Text(complaint.description, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

        if (!complaint.photoUri.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            AsyncImage(
                model = complaint.photoUri,
                contentDescription = "Complaint attachment photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        Spacer(Modifier.height(12.dp))
        ComplaintTimelineMini(activeStatus = complaint.status)

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${complaint.category} • ${complaint.assignedStaff}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
            Text(Formatters.formatDate(createdMs), style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
        }

        if (isAdminView && complaint.status != ComplaintStatus.RESOLVED) {
            val nextStatus = when (complaint.status) {
                ComplaintStatus.SUBMITTED -> ComplaintStatus.UNDER_REVIEW
                ComplaintStatus.UNDER_REVIEW -> ComplaintStatus.IN_PROGRESS
                else -> ComplaintStatus.RESOLVED
            }
            val btnLabel = when (nextStatus) {
                ComplaintStatus.UNDER_REVIEW -> "Move to Under Review"
                ComplaintStatus.IN_PROGRESS -> "Assign & Start Work"
                else -> "Mark Resolved"
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onAdvance(nextStatus) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("advance_ticket_${complaint.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (nextStatus == ComplaintStatus.RESOLVED) ext.successSolid else colors.primary, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(btnLabel)
            }
        }
    }
}

@Composable
fun ComplaintTimelineMini(activeStatus: String) {
    val stages = listOf(
        ComplaintStatus.SUBMITTED to "Submitted",
        ComplaintStatus.UNDER_REVIEW to "Review",
        ComplaintStatus.IN_PROGRESS to "Progress",
        ComplaintStatus.RESOLVED to "Resolved"
    )
    val activeIdx = stages.indexOfFirst { it.first == activeStatus }.coerceAtLeast(0)
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        stages.forEachIndexed { idx, (_, shortLabel) ->
            val reached = idx <= activeIdx
            val lineColor = if (idx < activeIdx) EmeraldSecondary else colors.outlineVariant
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f).height(2.dp).background(if (idx == 0) Color.Transparent else if (idx <= activeIdx) EmeraldSecondary else colors.outlineVariant))
                    Box(
                        modifier = Modifier
                            .size(if (idx == activeIdx) 14.dp else 10.dp)
                            .clip(CircleShape)
                            .background(if (reached) EmeraldSecondary else colors.outlineVariant)
                    )
                    Box(modifier = Modifier.weight(1f).height(2.dp).background(if (idx == stages.lastIndex) Color.Transparent else lineColor))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (reached) colors.onSurface else ext.mutedText,
                    fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RaiseComplaintSheet(
    onDismiss: () -> Unit,
    onSubmit: (category: String, title: String, description: String, priority: String, photoUri: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = listOf("Plumbing", "Electrical", "Lift", "Security", "Housekeeping", "Parking")
    var category by remember { mutableStateOf(categories.first()) }
    var priority by remember { mutableStateOf(ComplaintPriority.NORMAL) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = colors.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Raise Complaint", style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, style = MaterialTheme.typography.labelSmall) })
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it; errorMsg = null }, label = { Text("Issue Summary") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth().testTag("complaint_title_input"))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())

            if (photoUri != null) {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))) {
                    AsyncImage(model = photoUri, contentDescription = "Selected photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    IconButton(onClick = { photoUri = null }, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f))) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_complaint_photo_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Attach Photo (Optional)")
                }
            }

            if (errorMsg != null) {
                Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            Button(
                onClick = {
                    if (title.isBlank()) errorMsg = "Please enter an issue summary."
                    else onSubmit(category, title.trim(), description.trim().ifBlank { "Inspection requested." }, priority, photoUri)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_complaint_button"),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Submit Complaint") }
        }
    }
}
