package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.NoticeCategory
import com.example.data.model.NoticeItem
import com.example.ui.SocietyUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SocietyCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SocietyTheme
import com.example.util.Formatters

@Composable
fun NoticesScreen(
    state: SocietyUiState,
    canPublish: Boolean,
    onPublishNotice: (title: String, body: String, category: String, pinned: Boolean) -> Unit,
    onDeleteNotice: (NoticeItem) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    var showComposer by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notice Board", style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text("Announcements, festivals, maintenance & alerts", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                if (canPublish) {
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { showComposer = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.height(48.dp).testTag("publish_notice_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Post")
                    }
                }
            }
        }

        if (state.notices.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Campaign, "No notices published", "Society updates from your Admin will appear here.") }
        } else {
            items(state.notices, key = { it.id }) { notice ->
                val (bg, fg) = when (notice.category) {
                    NoticeCategory.EMERGENCY -> ext.dangerContainer to ext.onDangerContainer
                    NoticeCategory.FESTIVAL -> ext.successContainer to ext.onSuccessContainer
                    NoticeCategory.MAINTENANCE -> ext.warningContainer to ext.onWarningContainer
                    NoticeCategory.IMPORTANT -> colors.primaryContainer to colors.onPrimaryContainer
                    else -> colors.surfaceVariant to colors.onSurfaceVariant
                }
                val createdMs = notice.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                SocietyCard(borderColor = if (notice.pinned) ext.warningSolid.copy(alpha = 0.45f) else colors.outlineVariant) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(notice.category.lowercase().replaceFirstChar { it.uppercase() }, bg, fg)
                            if (notice.pinned) Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = ext.warningSolid, modifier = Modifier.size(16.dp))
                        }
                        if (canPublish) {
                            IconButton(onClick = { onDeleteNotice(notice) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete notice", tint = ext.mutedText, modifier = Modifier.size(20.dp))
                            }
                        } else {
                            Text(Formatters.formatDate(createdMs), style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(notice.title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text(notice.body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(notice.author, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                }
            }
        }
    }

    if (showComposer) {
        PublishNoticeSheet(
            onDismiss = { showComposer = false },
            onPublish = { t, b, c, p -> onPublishNotice(t, b, c, p); showComposer = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PublishNoticeSheet(
    onDismiss: () -> Unit,
    onPublish: (title: String, body: String, category: String, pinned: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(NoticeCategory.ANNOUNCEMENT) }
    var pinned by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = colors.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Publish Notice", style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(NoticeCategory.IMPORTANT, NoticeCategory.ANNOUNCEMENT, NoticeCategory.FESTIVAL, NoticeCategory.MAINTENANCE, NoticeCategory.EMERGENCY).forEach { code ->
                    FilterChip(selected = category == code, onClick = { category = code }, label = { Text(code.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) })
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details") }, minLines = 3, shape = RoundedCornerShape(12.dp), colors = societyTextFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                Text("Pin to top of Notice Board", style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
            }
            Button(
                onClick = { if (title.isNotBlank() && body.isNotBlank()) onPublish(title.trim(), body.trim(), category, pinned) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Publish Notice") }
        }
    }
}
