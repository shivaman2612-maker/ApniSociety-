package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BillStatus
import com.example.data.model.MaintenanceDue
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoChip
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.components.billStatusStyle
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.TabularAmountStyle
import com.example.ui.theme.WixMadeforDisplay
import com.example.util.Formatters

@Composable
fun BillsScreen(
    state: SocietyUiState,
    isAdminView: Boolean,
    onSelectBill: (MaintenanceDue) -> Unit
) {
    val filters = listOf("All", "Pending", "Paid")
    var activeFilter by remember { mutableStateOf("All") }
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    val sourceBills = if (isAdminView) state.bills else state.residentBills
    val filteredBills = remember(sourceBills, activeFilter) {
        when (activeFilter) {
            "Pending" -> sourceBills.filter { it.status != BillStatus.PAID }
            "Paid" -> sourceBills.filter { it.status == BillStatus.PAID }
            else -> sourceBills
        }
    }

    val totalPending = sourceBills.filter { it.status != BillStatus.PAID }.sumOf { it.amount }
    val totalPaid = sourceBills.filter { it.status == BillStatus.PAID }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(if (isAdminView) "Society Dues" else "Maintenance Dues", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                Text(
                    text = if (isAdminView) "Tap any flat due to update payment status"
                    else "Flat ${state.residentFlat} • Payment status is updated by Society Admin",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SocietyCard(modifier = Modifier.weight(1f), containerColor = ext.heroCard, borderColor = ext.heroCard) {
                    Text("PENDING DUES", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC5D5EE))
                    Spacer(Modifier.height(4.dp))
                    Text(Formatters.formatInr(totalPending), style = TabularAmountStyle.copy(fontSize = 22.sp, lineHeight = 26.sp), color = Color.White)
                    Text("${sourceBills.count { it.status != BillStatus.PAID }} unpaid", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D5EE))
                }
                SocietyCard(modifier = Modifier.weight(1f), containerColor = ext.successContainer, borderColor = ext.successSolid.copy(alpha = 0.25f)) {
                    Text("PAID (ADMIN UPDATED)", style = MaterialTheme.typography.labelSmall, color = ext.onSuccessContainer)
                    Spacer(Modifier.height(4.dp))
                    Text(Formatters.formatInr(totalPaid), style = TabularAmountStyle.copy(fontSize = 22.sp, lineHeight = 26.sp), color = ext.onSuccessContainer)
                    Text("${sourceBills.count { it.status == BillStatus.PAID }} verified", style = MaterialTheme.typography.bodySmall, color = ext.onSuccessContainer.copy(alpha = 0.8f))
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { label ->
                    FilterChip(selected = label == activeFilter, onClick = { activeFilter = label }, label = { Text(label) })
                }
            }
        }

        if (filteredBills.isEmpty()) {
            item {
                EmptyStateCard(
                    Icons.Rounded.Verified,
                    "No dues recorded",
                    if (isAdminView) "Generate a monthly due to track flat payments." else "Your society Admin has not posted any dues yet."
                )
            }
        } else {
            items(filteredBills, key = { it.id }) { bill ->
                val isPaid = bill.status == BillStatus.PAID
                val (bg, fg, statusLabel) = billStatusStyle(bill.status)
                SocietyCard(onClick = { onSelectBill(bill) }, modifier = Modifier.testTag("bill_card_${bill.id}")) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(if (isPaid) ext.successContainer else colors.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(if (isPaid) Icons.Rounded.Verified else Icons.Rounded.ReceiptLong, contentDescription = null, tint = if (isPaid) ext.onSuccessContainer else colors.primary, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(if (isAdminView) "Flat ${bill.flatCode}" else bill.monthLabel, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                StatusPill(statusLabel, bg, fg, dotColor = fg)
                            }
                            Text(
                                text = if (isPaid && bill.paidAtMillis != null) "Paid ${Formatters.formatDate(bill.paidAtMillis)}" else "Due ${Formatters.formatDate(bill.dueDateMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.formatInr(bill.amount), fontFamily = WixMadeforDisplay, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.onSurface)
                            Text(if (isAdminView) "Update" else "Details", style = MaterialTheme.typography.labelSmall, color = if (isPaid) ext.successSolid else ext.mutedText)
                        }
                    }

                    if (!bill.receiptRef.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MonoChip(bill.receiptRef)
                            if (!bill.updatedByNote.isNullOrBlank()) {
                                Text(bill.updatedByNote, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            }
                        }
                    }
                }
            }
        }
    }
}
