package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MonthlyCollectionPoint
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.WixMadeforDisplay
import com.example.util.Formatters

@Composable
fun MonthlyCollectionChartCard(
    points: List<MonthlyCollectionPoint>,
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember { mutableIntStateOf((points.size - 1).coerceAtLeast(0)) }
    val safeIdx = selectedIdx.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val maxVal = (points.maxOfOrNull { it.amount } ?: 1L).coerceAtLeast(1L)
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    val activePoint = points.getOrNull(safeIdx)

    SocietyCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Monthly Collection Graph",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Text(
                    text = "Based on dues marked Paid by Admin",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
            if (activePoint != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatInr(activePoint.amount),
                        fontFamily = WixMadeforDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.secondary
                    )
                    Text(
                        text = activePoint.monthShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { idx, pt ->
                val ratio = (pt.amount.toFloat() / maxVal.toFloat()).coerceIn(0.12f, 1f)
                val isSelected = idx == safeIdx
                val barColor = when {
                    isSelected -> EmeraldSecondary
                    idx == points.lastIndex - 1 -> SaffronWarning
                    else -> if (ext.isDark) colors.primary.copy(alpha = 0.6f) else NavyPrimary
                }
                val compactLabel = if (pt.amount >= 1000L) "₹${pt.amount / 1000}k" else "₹${pt.amount}"

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedIdx = idx },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = compactLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isSelected) colors.secondary else ext.mutedText,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((92f * ratio).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(barColor)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = pt.monthShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) colors.onSurface else ext.mutedText,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot("Selected Month", EmeraldSecondary)
            LegendDot("Previous Month", if (ext.isDark) colors.primary.copy(alpha = 0.6f) else NavyPrimary)
            LegendDot("Prior Month", SaffronWarning)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = SocietyTheme.colors.mutedText)
    }
}
