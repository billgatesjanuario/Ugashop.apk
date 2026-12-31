package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.NotificationAlert
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.VerifiedBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    visible: Boolean,
    notifications: List<NotificationAlert>,
    isOnline: Boolean,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onSimulateRubiriziToKampala: () -> Unit,
    onDismiss: () -> Unit,
    onAlertClick: (NotificationAlert) -> Unit,
) {
    if (!visible) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = UgashopSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Latest & Liked Item Alerts",
                        style = MaterialTheme.typography.titleLarge,
                        color = UgashopInk,
                    )
                    Text(
                        text = "Newest seller additions, ever-liked items & nearby arrivals",
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                    )
                }
            }

            if (!hasNotificationPermission) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = UgashopPeachSoft,
                    border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = UgashopOrange,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Allow notifications to get alerts with item photos when arriving in a new town.",
                                style = MaterialTheme.typography.bodySmall,
                                color = UgashopInk,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onRequestNotificationPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text("Allow", fontSize = 12.sp)
                        }
                    }
                }
            }

            if (!isOnline) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFEE2E2),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Offline: Nearby arrival alerts are paused. Go online to check Kampala shops for your liked items.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF991B1B),
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onSimulateRubiriziToKampala,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VerifiedBlue.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_rubirizi_kampala_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlightLand,
                        contentDescription = null,
                        tint = VerifiedBlue,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Check Arrival Deals: Rubirizi → Kampala",
                        style = MaterialTheme.typography.labelLarge,
                        color = VerifiedBlue,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(notifications, key = { it.id }) { alert ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (alert.isUnread) UgashopPeachSoft else UgashopSurface,
                        border = BorderStroke(0.8.dp, UgashopBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onAlertClick(alert)
                                onDismiss()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            if (!alert.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = alert.imageUrl,
                                    contentDescription = alert.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(UgashopPeach),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(UgashopPeach),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalOffer,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = alert.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = UgashopInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = alert.timeAgo,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = UgashopMuted,
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = alert.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopInk.copy(alpha = 0.85f),
                                )
                                if (alert.nearbyArea.isNotBlank() && alert.distanceKm != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = UgashopOrange,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "${alert.nearbyArea}, ${alert.arrivedCity} • ${String.format("%.1f km away", alert.distanceKm)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = UgashopOrange,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
