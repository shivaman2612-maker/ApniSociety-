package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.WixMadeforDisplay

@Composable
fun SocietyTopBar(
    activeRole: UserRole,
    societyName: String,
    unreadAlerts: Int,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.background,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(R.drawable.apni_society_emblem),
                    contentDescription = "Apni Society Emblem",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = colors.onBackground, fontWeight = FontWeight.Bold)) {
                                append("Apni")
                            }
                            append(" ")
                            withStyle(SpanStyle(color = colors.secondary, fontWeight = FontWeight.Bold)) {
                                append("Society")
                            }
                        },
                        fontFamily = WixMadeforDisplay,
                        fontSize = 18.sp,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = societyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = SocietyTheme.colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadAlerts > 0) {
                            Badge(
                                containerColor = SocietyTheme.colors.warningSolid,
                                contentColor = Color.White
                            ) {
                                Text(unreadAlerts.coerceAtMost(9).toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = colors.onBackground
                    )
                }
            }

            val (chipBg, chipFg, roleIcon) = roleBadgeVisuals(activeRole)
            Surface(
                shape = CircleShape,
                color = chipBg,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = roleIcon,
                        contentDescription = activeRole.displayLabel,
                        tint = chipFg,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = activeRole.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = chipFg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun roleBadgeVisuals(role: UserRole): Triple<Color, Color, ImageVector> {
    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors
    return when (role) {
        UserRole.RESIDENT -> Triple(colors.primaryContainer, colors.onPrimaryContainer, Icons.Rounded.Home)
        UserRole.ADMIN -> Triple(ext.warningContainer, ext.onWarningContainer, Icons.Rounded.AdminPanelSettings)
        UserRole.GUARD -> Triple(ext.successContainer, ext.onSuccessContainer, Icons.Rounded.Shield)
    }
}
