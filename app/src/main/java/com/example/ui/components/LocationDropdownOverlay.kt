package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UgandaMockData
import com.example.ui.theme.DangerRed
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.VerifiedBlue

@Composable
fun LocationDropdownOverlay(
    visible: Boolean,
    selectedLocation: String,
    usingCurrentLocation: Boolean,
    isLocating: Boolean,
    detectedGpsLabel: String?,
    locationError: String?,
    onSelectLocation: (String) -> Unit,
    onUseCurrentLocation: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically { -it / 4 } + fadeIn(),
                exit = slideOutVertically { -it / 4 } + fadeOut(),
            ) {
                Surface(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 24.dp, top = 56.dp)
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("location_dropdown_sheet"),
                    shape = RoundedCornerShape(20.dp),
                    color = UgashopSurface,
                    shadowElevation = 16.dp,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top All Uganda / Kampala item
                        val allOption = UgandaMockData.locations.first()
                        val isAllSelected = selectedLocation == allOption.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isAllSelected) UgashopPeachSoft else UgashopSurface)
                                .clickable { onSelectLocation(allOption.name) }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("loc_option_all"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(UgashopPeach),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = allOption.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = UgashopInk,
                                )
                                Text(
                                    text = if (usingCurrentLocation) "Current area: $selectedLocation" else allOption.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopMuted,
                                )
                            }
                            if (isAllSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = UgashopOrange,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = UgashopBorder)

                        Text(
                            text = "Popular areas & towns in Uganda",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = UgashopMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                        ) {
                            items(
                                items = UgandaMockData.locations.drop(1),
                                key = { it.name },
                            ) { area ->
                                val isSelected = selectedLocation == area.name
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isSelected) UgashopPeachSoft else Color.Transparent)
                                        .clickable { onSelectLocation(area.name) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                        .testTag("loc_option_${area.name}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(UgashopPeach),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = UgashopOrange,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = area.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                                            color = UgashopInk,
                                        )
                                        Text(
                                            text = "${area.subtitle} • ${area.city}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UgashopMuted,
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isSelected) Icons.Filled.Check else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = if (isSelected) UgashopOrange else UgashopMuted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = UgashopBorder)

                        if (!locationError.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFEF2F2))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = locationError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DangerRed,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    TextButton(
                                        onClick = onOpenSettings,
                                    ) {
                                        Text(
                                            text = "Open Settings",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = UgashopOrange,
                                        )
                                    }
                                    TextButton(
                                        onClick = onUseCurrentLocation,
                                    ) {
                                        Text(
                                            text = "Try Again",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = VerifiedBlue,
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = UgashopBorder)
                        }

                        // Sticky bottom "Use my current location"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isLocating, onClick = onUseCurrentLocation)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("use_current_location_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (isLocating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = VerifiedBlue,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = null,
                                        tint = VerifiedBlue,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isLocating) "Detecting your location..." else "Use my current location",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VerifiedBlue,
                                    )
                                    if (usingCurrentLocation && !detectedGpsLabel.isNullOrBlank()) {
                                        Text(
                                            text = "GPS: $detectedGpsLabel",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = UgashopMuted,
                                        )
                                    }
                                }
                            }
                            if (!isLocating) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = VerifiedBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
