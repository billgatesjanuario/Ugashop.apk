package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UgandaMockData
import com.example.model.NotificationAlert
import com.example.model.Product
import com.example.ui.components.LocationSelectorPill
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.ProductGridCard
import com.example.ui.components.UgashopBrandLogo
import com.example.ui.components.UgashopSearchBar
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopOrangeDark
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.viewmodel.UgashopUiState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    uiState: UgashopUiState,
    onOpenLocationPicker: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCart: () -> Unit,
    onSearchClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onMoreCategoriesClick: () -> Unit,
    onSeeAllDealsClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onResetLocation: () -> Unit,
    onOpenLikedOffline: () -> Unit = {},
    onOpenArrivalAlert: (NotificationAlert) -> Unit = {},
    onDismissArrivalBanner: () -> Unit = {},
) {
    val displayedProducts = if (uiState.isOnline) uiState.homeProducts else uiState.offlineLikedProducts
    val productPairs = displayedProducts.chunked(2)
    var flashSecondsLeft by remember { mutableIntStateOf(4 * 3600 + 28 * 60 + 45) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            flashSecondsLeft = if (flashSecondsLeft > 0) flashSecondsLeft - 1 else (4 * 3600 + 28 * 60 + 45)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        // Top Header: Ugashop Logo, Location Selector, Cart, Notifications
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    UgashopBrandLogo()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        LocationSelectorPill(
                            selectedLocation = uiState.userProfile.selectedLocation,
                            onClick = onOpenLocationPicker,
                        )
                        Box {
                            IconButton(
                                onClick = onOpenCart,
                                modifier = Modifier.testTag("home_cart_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingCart,
                                    contentDescription = "Shopping Cart",
                                    tint = UgashopInk,
                                    modifier = Modifier.size(23.dp),
                                )
                            }
                            if (uiState.cartCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 6.dp, end = 6.dp)
                                        .size(17.dp)
                                        .clip(CircleShape)
                                        .background(UgashopOrange)
                                        .border(1.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (uiState.cartCount > 9) "9+" else uiState.cartCount.toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        NotificationBellButton(
                            unreadCount = uiState.unreadNotificationsCount,
                            onClick = onOpenNotifications,
                        )
                    }
                }

                // Search bar (tapping opens Search Results cleanly)
                UgashopSearchBar(
                    query = "",
                    onQueryChange = {},
                    onSearch = onSearchClick,
                    placeholder = "Search phones, shoes, TVs...",
                    readOnlyClick = onSearchClick,
                )

                // Sub-bar: Uganda flag badge + Tagline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        UgandaFlagBadge()
                        Text(
                            text = "Prices in UGX • Lowest prices near you",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                            ),
                            color = UgashopInk.copy(alpha = 0.8f),
                        )
                    }
                    if (uiState.userProfile.selectedLocation != "Kampala, Uganda") {
                        Text(
                            text = "All areas",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = UgashopOrange,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onResetLocation)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }

        // Offline Notice OR Arrival Deal Banner
        if (!uiState.isOnline) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("home_offline_banner"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = "Offline",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "You are offline",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF991B1B),
                                )
                                Text(
                                    text = "Ugashop cannot reach nearby items in ${uiState.userProfile.selectedLocation} while offline. Only your Liked items are available below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF7F1D1D),
                                )
                            }
                        }
                        Button(
                            onClick = onOpenLikedOffline,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open My Liked Items (${uiState.offlineLikedProducts.size})")
                        }
                    }
                }
            }
        } else {
            val arrival = uiState.arrivalBanner
            if (arrival != null) {
                item {
                    Surface(
                        onClick = { onOpenArrivalAlert(arrival) },
                        shape = RoundedCornerShape(18.dp),
                        color = UgashopPeachSoft,
                        border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.45f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("arrival_deal_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!arrival.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = arrival.imageUrl,
                                    contentDescription = arrival.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = arrival.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = UgashopOrangeDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = arrival.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (arrival.nearbyArea.isNotBlank() && arrival.distanceKm != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(top = 2.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = UgashopOrange,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "${arrival.nearbyArea} • ${String.format("%.1f km away", arrival.distanceKm)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = UgashopOrange,
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = onDismissArrivalBanner) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss",
                                    tint = UgashopMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Categories Row: Phones, Fashion, Electronics, Home, Beauty, Cars, Food, More
        if (uiState.isOnline) {
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(UgandaMockData.homeQuickCategories, key = { it.id }) { cat ->
                        QuickCategoryPill(
                            label = cat.shortTitle,
                            icon = categoryIconFor(cat.title),
                            onClick = { onCategoryClick(cat.title) },
                            testTag = "home_cat_${cat.shortTitle.lowercase()}",
                        )
                    }
                    item {
                        QuickCategoryPill(
                            label = "More",
                            icon = Icons.Filled.MoreHoriz,
                            onClick = onMoreCategoriesClick,
                            testTag = "home_cat_more",
                        )
                    }
                }
            }

            // Hero Banner: "Lowest Prices Near You"
            item {
                HeroPromoBanner(
                    onShopDealsClick = onSeeAllDealsClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }

            // Flash Sales Countdown Strip
            item {
                FlashSalesCountdownCard(
                    secondsLeft = flashSecondsLeft,
                    onClick = onSeeAllDealsClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        // Section Header: Lowest Price Picks OR Offline Liked Items
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = when {
                            !uiState.isOnline -> "Your Liked Items (Offline)"
                            uiState.userProfile.selectedLocation == "Kampala, Uganda" -> "Lowest Price Picks"
                            else -> "Lowest Prices in ${uiState.userProfile.selectedLocation}"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = UgashopInk,
                    )
                    Text(
                        text = if (!uiState.isOnline) {
                            "Saved items remain accessible while offline"
                        } else {
                            "Compare local shops & chat on WhatsApp"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                    )
                }
                if (uiState.isOnline) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSeeAllDealsClick)
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("see_all_deals_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = UgashopOrange,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = UgashopOrange,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (!uiState.isOnline && productPairs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = UgashopSurface,
                    border = BorderStroke(1.dp, UgashopBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = UgashopOrange.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "No liked items saved yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = UgashopInk,
                        )
                        Text(
                            text = "When online, tap the heart icon on items you like to keep them available offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = UgashopMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // 2-Column Product Grid (Nearby online items OR Offline Liked items)
        items(productPairs, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val first = pair[0]
                ProductGridCard(
                    product = first,
                    isLowestPrice = uiState.lowestPriceIds.contains(first.id),
                    isFavorite = uiState.favoriteIds.contains(first.id),
                    onToggleFavorite = { onToggleFavorite(first.id) },
                    onClick = { onProductClick(first) },
                    modifier = Modifier.weight(1f),
                )
                if (pair.size > 1) {
                    val second = pair[1]
                    ProductGridCard(
                        product = second,
                        isLowestPrice = uiState.lowestPriceIds.contains(second.id),
                        isFavorite = uiState.favoriteIds.contains(second.id),
                        onToggleFavorite = { onToggleFavorite(second.id) },
                        onClick = { onProductClick(second) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun UgandaFlagBadge() {
    Column(
        modifier = Modifier
            .size(width = 22.dp, height = 15.dp)
            .clip(RoundedCornerShape(3.dp)),
    ) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFF111111)))
        Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFFFACC15)))
        Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFFDC2626)))
    }
}

@Composable
private fun QuickCategoryPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(50.dp),
            shape = CircleShape,
            color = UgashopPeach,
            border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.14f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = UgashopOrange,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
            ),
            color = UgashopInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HeroPromoBanner(
    onShopDealsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }
    Surface(
        onClick = onShopDealsClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_banner"),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        color = UgashopOrange,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_banner,
                    contentDescription = "Lowest Prices Near You Banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Smooth orange gradient overlay from left so white copy is ultra-legible
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to UgashopOrange,
                                0.50f to UgashopOrange.copy(alpha = 0.92f),
                                0.78f to UgashopOrange.copy(alpha = 0.25f),
                                1.0f to Color.Transparent,
                            )
                        )
                )

                // Floating price tags on top right
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = UgashopSurface,
                        shadowElevation = 3.dp,
                    ) {
                        Text(
                            text = "UGX 520,000",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = UgashopOrangeDark,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.62f)
                        .padding(start = 16.dp, top = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Lowest Prices\nNear You",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Compare Kikuubo, Ntinda, Jinja & more",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }

                    Surface(
                        onClick = onShopDealsClick,
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Shop Deals",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                color = UgashopInk,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = UgashopInk,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            // Bottom dark-orange promo bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UgashopOrangeDark)
                    .padding(horizontal = 16.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "Free delivery in Kampala on orders over UGX 100,000",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FlashSalesCountdownCard(
    secondsLeft: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hours = secondsLeft / 3600
    val minutes = (secondsLeft % 3600) / 60
    val seconds = secondsLeft % 60
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("flash_sales_banner"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF14171A),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(UgashopOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = "Flash Sales Today",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                    )
                    Text(
                        text = "Up to 35% off Kampala deals",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TimePill(String.format("%02d", hours))
                Text(":", color = UgashopOrange, fontWeight = FontWeight.Bold)
                TimePill(String.format("%02d", minutes))
                Text(":", color = UgashopOrange, fontWeight = FontWeight.Bold)
                TimePill(String.format("%02d", seconds))
            }
        }
    }
}

@Composable
private fun TimePill(value: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = UgashopOrange,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
            ),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}
