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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.model.SellerVerificationStatus
import com.example.ui.components.ProductPhoto
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopOrangeDark
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.UgashopSurfaceVariant
import com.example.util.FormatUtils
import com.example.viewmodel.UgashopUiState

@Composable
fun AccountScreen(
    uiState: UgashopUiState,
    onProductClick: (Product) -> Unit,
    onDeletePostedItem: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPostNewClick: () -> Unit,
    onBecomeSellerClick: () -> Unit,
    onOpenPendingReview: () -> Unit,
    onOpenAdminReview: () -> Unit,
    onGuestSignUpClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onUpdateProfile: (buyerName: String, shopName: String, whatsapp: String, notifications: Boolean) -> Unit,
    onConsumeRequestedTab: () -> Unit = {},
) {
    val myListings = remember(uiState.allProducts) {
        uiState.allProducts.filter { it.isUserPosted }
    }
    val savedItems = uiState.offlineLikedProducts
    val pendingAdminCount = remember(uiState.adminApplications) {
        uiState.adminApplications.count { it.status == SellerVerificationStatus.PENDING_REVIEW }
    }
    var selectedTab by remember { mutableIntStateOf(uiState.requestedAccountTab ?: 0) }
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.requestedAccountTab) {
        val req = uiState.requestedAccountTab
        if (req != null) {
            selectedTab = req
            onConsumeRequestedTab()
        }
    }

    val isGuest = uiState.auth.isGuest
    val avatarPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_seller_avatar)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isGuest) "Guest Profile" else "Profile",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UgashopInk,
                    )
                    if (!isGuest) {
                        TextButton(
                            onClick = onLogoutClick,
                            modifier = Modifier.testTag("profile_logout_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Logout",
                                color = DangerRed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            if (isGuest) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = UgashopSurface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, UgashopBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(UgashopPeach),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                            Text(
                                text = "Browsing Ugashop as Guest",
                                style = MaterialTheme.typography.titleLarge,
                                color = UgashopInk,
                            )
                            Text(
                                text = "Create an account to buy items with MTN MoMo / Airtel Money, chat with verified sellers, track your orders, or become a seller.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = UgashopMuted,
                            )
                            Button(
                                onClick = onGuestSignUpClick,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("guest_signup_cta"),
                            ) {
                                Text(
                                    text = "Sign Up / Sign In",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            } else {
                // Signed-In User Profile Card
                item {
                    val accountContact = uiState.auth.registeredAccount?.let { acc ->
                        if (acc.email.isNotBlank()) acc.email else "+256 ${acc.phone}"
                    } ?: uiState.userProfile.whatsappNumber

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = UgashopSurface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, UgashopBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = R.drawable.img_seller_avatar,
                                contentDescription = uiState.userProfile.buyerName,
                                placeholder = avatarPreview,
                                error = avatarPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = uiState.userProfile.buyerName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = UgashopInk,
                                    )
                                    if (uiState.sellerStatus == SellerVerificationStatus.APPROVED) {
                                        VerifiedSellerBadge(compact = true)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Storefront,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = uiState.userProfile.shopName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = UgashopInk,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = UgashopMuted,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${uiState.userProfile.selectedLocation} • $accountContact",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UgashopMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = UgashopOrange,
                                )
                            }
                        }
                    }
                }
            }

            // Seller Verification Card
            item {
                when (uiState.sellerStatus) {
                    SellerVerificationStatus.UNVERIFIED, SellerVerificationStatus.REJECTED -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = UgashopPeachSoft,
                            border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(UgashopPeach),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VerifiedUser,
                                            contentDescription = null,
                                            tint = UgashopOrange,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (uiState.sellerStatus == SellerVerificationStatus.REJECTED) {
                                                "Verification Rejected — Update Details"
                                            } else {
                                                "Become a Seller on Ugashop"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = UgashopInk,
                                        )
                                        Text(
                                            text = "Verify your Shop, National ID & Mobile Money to post products.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UgashopMuted,
                                        )
                                    }
                                }
                                Button(
                                    onClick = onBecomeSellerClick,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("become_seller_button"),
                                ) {
                                    Text(
                                        text = if (uiState.sellerStatus == SellerVerificationStatus.REJECTED) {
                                            "Re-apply as Seller"
                                        } else {
                                            "Become a Seller"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    SellerVerificationStatus.PENDING_REVIEW -> {
                        Surface(
                            onClick = onOpenPendingReview,
                            shape = RoundedCornerShape(18.dp),
                            color = UgashopPeachSoft,
                            border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("account_pending_review_card"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(UgashopPeach),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Seller Verification: Pending Review",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = UgashopOrangeDark,
                                    )
                                    Text(
                                        text = "Posting is locked until your application is approved.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UgashopMuted,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                )
                            }
                        }
                    }

                    SellerVerificationStatus.APPROVED -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, LowestPriceGreen.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    VerifiedSellerBadge()
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Your shop is approved to post unlimited items.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UgashopInk,
                                    )
                                }
                                Button(
                                    onClick = onPostNewClick,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Post Item", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Admin Seller Approvals Entry Card
            item {
                Surface(
                    onClick = onOpenAdminReview,
                    shape = RoundedCornerShape(16.dp),
                    color = UgashopSurface,
                    border = BorderStroke(1.dp, UgashopBorder),
                    modifier = Modifier.testTag("open_admin_review_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(UgashopSurfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = UgashopInk,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin View: Seller Approvals",
                                style = MaterialTheme.typography.titleSmall,
                                color = UgashopInk,
                            )
                            Text(
                                text = "Approve or reject seller applications",
                                style = MaterialTheme.typography.bodySmall,
                                color = UgashopMuted,
                            )
                        }
                        if (pendingAdminCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = UgashopOrange,
                            ) {
                                Text(
                                    text = "$pendingAdminCount",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = UgashopMuted,
                        )
                    }
                }
            }

            // Notification Settings Toggle Card
            if (!isGuest) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = UgashopSurface,
                        border = BorderStroke(1.dp, UgashopBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = UgashopOrange,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Deal & Order Notifications",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = UgashopInk,
                                )
                                Text(
                                    text = "Flash sales and seller replies alerts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopMuted,
                                )
                            }
                            Switch(
                                checked = uiState.userProfile.notificationsEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateProfile(
                                        uiState.userProfile.buyerName,
                                        uiState.userProfile.shopName,
                                        uiState.userProfile.whatsappNumber,
                                        enabled,
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = UgashopOrange,
                                ),
                            )
                        }
                    }
                }
            }

            // Segmented Switcher: My Orders | Wishlist | My Shop
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = UgashopSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf(
                            "Orders (${uiState.orders.size})",
                            "Wishlist (${savedItems.size})",
                            "My Shop (${myListings.size})",
                        ).forEachIndexed { idx, title ->
                            val selected = selectedTab == idx
                            Surface(
                                onClick = { selectedTab = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) UgashopOrange else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = if (selected) Color.White else UgashopMuted,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (isGuest) {
                        item {
                            EmptyAccountPanel(
                                icon = Icons.Filled.ReceiptLong,
                                title = "Sign in to view orders",
                                subtitle = "Track boda deliveries and Mobile Money receipts here.",
                                actionLabel = "Sign Up / Sign In",
                                onAction = onGuestSignUpClick,
                            )
                        }
                    } else if (uiState.orders.isEmpty()) {
                        item {
                            EmptyAccountPanel(
                                icon = Icons.Filled.ReceiptLong,
                                title = "No orders placed yet",
                                subtitle = "Add items to your cart and pay safely with MTN MoMo, Airtel Money, or Cash.",
                            )
                        }
                    } else {
                        items(uiState.orders, key = { it.id }) { order ->
                            OrderHistoryCard(order = order)
                        }
                    }
                }

                1 -> {
                    if (savedItems.isEmpty()) {
                        item {
                            EmptyAccountPanel(
                                icon = Icons.Filled.Favorite,
                                title = "Wishlist is empty",
                                subtitle = "Tap the heart on any item to save and compare its lowest price.",
                            )
                        }
                    } else {
                        items(savedItems, key = { it.id }) { product ->
                            Card(
                                onClick = { onProductClick(product) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = UgashopSurface),
                                border = BorderStroke(0.5.dp, UgashopBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ProductPhoto(
                                        imageUrl = product.imageUrls.firstOrNull(),
                                        category = product.category,
                                        contentDescription = product.name,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = UgashopInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = FormatUtils.formatUgx(product.priceUgx),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = UgashopOrange,
                                        )
                                        Text(
                                            text = "${product.shopName} • ${product.locationArea}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UgashopMuted,
                                        )
                                    }
                                    IconButton(onClick = { onToggleFavorite(product.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = "Remove favorite",
                                            tint = UgashopOrange,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (myListings.isEmpty()) {
                        item {
                            EmptyAccountPanel(
                                icon = Icons.Filled.Storefront,
                                title = "No items posted yet",
                                subtitle = if (uiState.sellerStatus == SellerVerificationStatus.APPROVED) {
                                    "Post your item for free and connect directly with Ugandan buyers."
                                } else {
                                    "Complete Seller Verification and get approved before posting items for sale."
                                },
                                actionLabel = when {
                                    isGuest -> "Sign Up / Sign In"
                                    uiState.sellerStatus == SellerVerificationStatus.APPROVED -> "Post Your Item"
                                    uiState.sellerStatus != SellerVerificationStatus.PENDING_REVIEW -> "Become a Seller"
                                    else -> null
                                },
                                onAction = when {
                                    isGuest -> onGuestSignUpClick
                                    uiState.sellerStatus == SellerVerificationStatus.APPROVED -> onPostNewClick
                                    else -> onBecomeSellerClick
                                },
                            )
                        }
                    } else {
                        items(myListings, key = { it.id }) { product ->
                            Card(
                                onClick = { onProductClick(product) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = UgashopSurface),
                                border = BorderStroke(0.5.dp, UgashopBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ProductPhoto(
                                        imageUrl = product.imageUrls.firstOrNull(),
                                        category = product.category,
                                        contentDescription = product.name,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = UgashopInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = FormatUtils.formatUgx(product.priceUgx),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = UgashopOrange,
                                        )
                                        Text(
                                            text = "${product.locationArea} • ${product.condition}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UgashopMuted,
                                        )
                                    }
                                    IconButton(onClick = { onDeletePostedItem(product.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete listing",
                                            tint = DangerRed,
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

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(uiState.userProfile.buyerName) }
        var shopInput by remember { mutableStateOf(uiState.userProfile.shopName) }
        var phoneInput by remember { mutableStateOf(uiState.userProfile.whatsappNumber) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = shopInput,
                        onValueChange = { shopInput = it },
                        label = { Text("Default Shop Name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone / WhatsApp") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, shopInput, phoneInput, uiState.userProfile.notificationsEnabled)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun OrderHistoryCard(order: OrderRecord) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = UgashopSurface,
        border = BorderStroke(1.dp, UgashopBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Order #${order.id}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = UgashopInk,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LowestPriceBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = null,
                            tint = LowestPriceGreen,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = order.status,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LowestPriceGreen,
                        )
                    }
                }
            }
            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = UgashopInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${order.paymentMethod.label} • ${order.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopMuted,
                )
                Text(
                    text = FormatUtils.formatUgx(order.totalUgx),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = UgashopOrange,
                )
            }
        }
    }
}

@Composable
private fun EmptyAccountPanel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = UgashopSurface,
        border = BorderStroke(1.dp, UgashopBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = UgashopOrange,
                modifier = Modifier.size(38.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = UgashopInk,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = UgashopMuted,
            )
            if (actionLabel != null && onAction != null) {
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, UgashopOrange),
                ) {
                    Text(actionLabel, color = UgashopOrange)
                }
            }
        }
    }
}
