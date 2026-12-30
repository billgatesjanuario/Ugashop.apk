package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SellerApplication
import com.example.model.SellerVerificationStatus
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopSurface

@Composable
fun AdminReviewScreen(
    applications: List<SellerApplication>,
    onBack: () -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
) {
    val pendingCount = applications.count { it.status == SellerVerificationStatus.PENDING_REVIEW }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("admin_review_screen"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("admin_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = UgashopInk,
                )
            }
            Text(
                text = "Admin Seller Review",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = UgashopInk,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = UgashopPeach,
                modifier = Modifier.padding(end = 10.dp),
            ) {
                Text(
                    text = "$pendingCount Pending",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = UgashopOrange,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(applications, key = { it.id }) { app ->
                AdminApplicationCard(
                    app = app,
                    onApprove = { onApprove(app.id) },
                    onReject = { onReject(app.id) },
                )
            }
        }
    }
}

@Composable
private fun AdminApplicationCard(
    app: SellerApplication,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    val statusColor = when (app.status) {
        SellerVerificationStatus.APPROVED -> LowestPriceGreen
        SellerVerificationStatus.REJECTED -> DangerRed
        else -> UgashopOrange
    }
    val statusBg = when (app.status) {
        SellerVerificationStatus.APPROVED -> LowestPriceBg
        SellerVerificationStatus.REJECTED -> Color(0xFFFEE2E2)
        else -> UgashopPeach
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = UgashopSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (app.isCurrentUser) 1.5.dp else 0.5.dp,
            color = if (app.isCurrentUser) UgashopOrange else UgashopBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_app_card_${app.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.shopName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = UgashopInk,
                    )
                    if (app.isCurrentUser) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = UgashopPeach,
                        ) {
                            Text(
                                text = "YOU",
                                style = MaterialTheme.typography.labelSmall,
                                color = UgashopOrange,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = when (app.status) {
                                SellerVerificationStatus.APPROVED -> Icons.Filled.CheckCircle
                                SellerVerificationStatus.REJECTED -> Icons.Filled.Close
                                else -> Icons.Filled.Schedule
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = app.status.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = UgashopMuted, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${app.town}, ${app.district} • ${app.streetAddress}",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopMuted,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Badge, contentDescription = null, tint = UgashopMuted, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ID: ${app.nationalIdFullName} • NIN: ${app.nin}",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopInk,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = UgashopMuted, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${app.carrier.label}: +256 ${app.phoneNumber} (${app.mobileMoneyName})",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopInk,
                )
            }

            // Verification Docs Chips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DocStatusChip("Shop Photo")
                DocStatusChip("ID Front/Back")
                DocStatusChip("Selfie")
            }

            // Approve / Reject Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onApprove,
                    enabled = app.status != SellerVerificationStatus.APPROVED,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LowestPriceGreen,
                        disabledContainerColor = LowestPriceBg,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_approve_${app.id}"),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (app.status == SellerVerificationStatus.APPROVED) "Approved" else "Approve",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = if (app.status == SellerVerificationStatus.APPROVED) LowestPriceGreen else Color.White,
                    )
                }

                OutlinedButton(
                    onClick = onReject,
                    enabled = app.status != SellerVerificationStatus.REJECTED,
                    border = BorderStroke(1.dp, if (app.status == SellerVerificationStatus.REJECTED) UgashopBorder else DangerRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_reject_${app.id}"),
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = null,
                        tint = if (app.status == SellerVerificationStatus.REJECTED) UgashopMuted else DangerRed,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (app.status == SellerVerificationStatus.REJECTED) "Rejected" else "Reject",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = if (app.status == SellerVerificationStatus.REJECTED) UgashopMuted else DangerRed,
                    )
                }
            }
        }
    }
}

@Composable
private fun DocStatusChip(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = LowestPriceBg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = LowestPriceGreen,
                modifier = Modifier.size(11.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LowestPriceGreen,
            )
        }
    }
}
