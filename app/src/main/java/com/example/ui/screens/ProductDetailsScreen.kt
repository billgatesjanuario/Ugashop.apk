package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Product
import com.example.ui.components.LowestPriceBadge
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ProductPhoto
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.StarAmber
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
import com.example.ui.theme.WhatsAppGreen
import com.example.util.DeviceLocationHelper
import com.example.util.FormatUtils

@Composable
fun ProductDetailsScreen(
    product: Product,
    isLowestPrice: Boolean,
    isFavorite: Boolean,
    similarProducts: List<Product>,
    lowestPriceIds: Set<String>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onViewShop: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onChatSeller: (Product) -> Unit,
    onBuyNow: (Product) -> Unit,
    onSelectProduct: (Product) -> Unit,
) {
    val context = LocalContext.current
    var selectedImageIndex by remember(product.id) { mutableIntStateOf(0) }
    val imageCount = product.imageUrls.size.coerceAtLeast(1)
    val activeImage = product.imageUrls.getOrNull(selectedImageIndex)
    val sellerAvatarPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_seller_avatar)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 176.dp),
        ) {
            // Top bar: Back, Title, Share, Favorite
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("details_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = UgashopInk,
                        )
                    }
                    Text(
                        text = "Product Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = UgashopInk,
                    )
                    Row {
                        IconButton(
                            onClick = { FormatUtils.shareProduct(context, product) },
                            modifier = Modifier.testTag("details_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share",
                                tint = UgashopInk,
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(product.id) },
                            modifier = Modifier.testTag("details_favorite_button"),
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Save favorite",
                                tint = if (isFavorite) UgashopOrange else UgashopInk,
                            )
                        }
                    }
                }
            }

            // Big product photo + thumbnails
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(UgashopSurfaceVariant),
                    ) {
                        ProductPhoto(
                            imageUrl = activeImage,
                            category = product.category,
                            contentDescription = product.name,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (isLowestPrice) {
                            LowestPriceBadge(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.6f),
                        ) {
                            Text(
                                text = "${selectedImageIndex + 1} / $imageCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (product.imageUrls.size > 1) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(product.imageUrls.indices.toList()) { idx ->
                                val selected = idx == selectedImageIndex
                                Surface(
                                    onClick = { selectedImageIndex = idx },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) UgashopOrange else UgashopBorder,
                                    ),
                                    modifier = Modifier.size(56.dp),
                                ) {
                                    ProductPhoto(
                                        imageUrl = product.imageUrls[idx],
                                        category = product.category,
                                        contentDescription = "Thumbnail ${idx + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            // Title, Condition, Price, Location
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (product.condition == "New") LowestPriceBg else UgashopPeach,
                        ) {
                            Text(
                                text = product.condition,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (product.condition == "New") LowestPriceGreen else UgashopOrangeDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = product.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = UgashopMuted,
                        )
                    }

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                        color = UgashopInk,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = FormatUtils.formatUgx(product.priceUgx),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = UgashopOrange,
                        )
                        if (product.oldPriceUgx != null && product.oldPriceUgx > product.priceUgx) {
                            Text(
                                text = FormatUtils.formatUgx(product.oldPriceUgx),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                ),
                                color = UgashopMuted,
                            )
                            val pct = FormatUtils.discountPercent(product.priceUgx, product.oldPriceUgx)
                            if (pct != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = UgashopPeach,
                                ) {
                                    Text(
                                        text = "-$pct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = UgashopOrangeDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = UgashopOrange,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.city} • ${product.locationArea} • ~${String.format("%.1f", product.distanceKm)} km away",
                                style = MaterialTheme.typography.bodyMedium,
                                color = UgashopInk,
                            )
                        }
                        Text(
                            text = FormatUtils.formatPostedAgo(product.createdAtMillis),
                            style = MaterialTheme.typography.bodySmall,
                            color = UgashopMuted,
                        )
                    }
                }
            }

            // Shop Card + View Shop button + Add to Cart pill
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = UgashopPeachSoft,
                        border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.2f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = product.sellerAvatarUri ?: R.drawable.img_seller_avatar,
                                contentDescription = product.shopName,
                                placeholder = sellerAvatarPreview,
                                error = sellerAvatarPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .testTag("details_seller_avatar"),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = product.shopName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = UgashopInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (product.isVerifiedShop) {
                                        VerifiedSellerBadge(compact = true)
                                    }
                                }
                                Text(
                                    text = "${product.locationArea}, ${product.city}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopMuted,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = StarAmber,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${String.format("%.1f", product.rating)} • ${product.shopSalesCount}+ sales",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = UgashopInk,
                                    )
                                }
                            }
                            Surface(
                                onClick = { onViewShop(product.shopName) },
                                shape = RoundedCornerShape(50),
                                color = UgashopSurface,
                                border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("view_shop_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "View Shop",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = UgashopOrange,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Delivery & Add to Cart row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = UgashopSurface,
                            border = BorderStroke(1.dp, UgashopBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (product.freeDelivery) "Free Delivery" else "Boda Delivery",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                        color = UgashopInk,
                                    )
                                    Text(
                                        text = "Same-day in Kampala",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = UgashopMuted,
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { onAddToCart(product) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, UgashopOrange),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = UgashopOrange),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("details_add_to_cart"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddShoppingCart,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add to Cart",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            )
                        }
                    }

                    // Direct WhatsApp shortcut
                    Surface(
                        onClick = {
                            FormatUtils.openWhatsApp(
                                context = context,
                                phoneNumber = product.whatsappNumber,
                                message = "Hello ${product.shopName}, I saw ${product.name} (${FormatUtils.formatUgx(product.priceUgx)}) on Ugashop. Is it still available?",
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = WhatsAppGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("details_whatsapp_shortcut"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Chat on WhatsApp (${product.whatsappNumber})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                    color = UgashopInk,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    // Shop Location Map Card (pinpoints where the shop is located + opens Google Maps)
                    ShopLocationMapCard(
                        product = product,
                        onOpenDirections = { FormatUtils.openShopOnMap(context, product) },
                    )
                }
            }

            // Description & Specifications
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                        color = UgashopInk,
                    )
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                        color = UgashopInk.copy(alpha = 0.86f),
                    )

                    if (product.specifications.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Specifications",
                            style = MaterialTheme.typography.titleMedium,
                            color = UgashopInk,
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = UgashopSurface,
                            border = BorderStroke(1.dp, UgashopBorder),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                product.specifications.forEachIndexed { index, spec ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = spec.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = UgashopMuted,
                                        )
                                        Text(
                                            text = spec.value,
                                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                                            color = UgashopInk,
                                        )
                                    }
                                    if (index < product.specifications.lastIndex) {
                                        HorizontalDivider(color = UgashopBorder.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    }

                    // Safety tip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = UgashopSurface,
                        border = BorderStroke(1.dp, UgashopBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = LowestPriceGreen,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Inspect items before paying or pay on delivery in Kampala.",
                                style = MaterialTheme.typography.bodySmall,
                                color = UgashopMuted,
                            )
                        }
                    }
                }
            }

            // Similar products below
            if (similarProducts.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                    ) {
                        Text(
                            text = "Similar Products & Price Compare",
                            style = MaterialTheme.typography.titleLarge,
                            color = UgashopInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(similarProducts, key = { it.id }) { item ->
                                Box(modifier = Modifier.width(172.dp)) {
                                    ProductGridCard(
                                        product = item,
                                        isLowestPrice = lowestPriceIds.contains(item.id),
                                        isFavorite = favoriteIds.contains(item.id),
                                        onToggleFavorite = { onToggleFavorite(item.id) },
                                        onClick = { onSelectProduct(item) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky bottom buttons: Call, Chat Seller, Buy Now above floating nav bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 12.dp, end = 12.dp, bottom = 84.dp),
            shape = RoundedCornerShape(20.dp),
            color = UgashopSurface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, UgashopBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = { FormatUtils.callSeller(context, product.whatsappNumber) },
                    shape = RoundedCornerShape(14.dp),
                    color = UgashopPeachSoft,
                    border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("call_seller_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call Seller",
                            tint = UgashopOrange,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onChatSeller(product) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("chat_seller_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, WhatsAppGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Chat Seller",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        maxLines = 1,
                    )
                }

                Button(
                    onClick = { onBuyNow(product) },
                    modifier = Modifier
                        .weight(1.05f)
                        .height(48.dp)
                        .testTag("buy_now_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Buy Now",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopLocationMapCard(
    product: Product,
    onOpenDirections: () -> Unit,
) {
    val coordsLabel = remember(product.latitude, product.longitude) {
        DeviceLocationHelper.formatCoordinates(product.latitude, product.longitude)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Shop Location Map",
                style = MaterialTheme.typography.titleMedium,
                color = UgashopInk,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = UgashopPeachSoft,
            ) {
                Text(
                    text = "~${String.format("%.1f", product.distanceKm)} km away",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = UgashopOrangeDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, UgashopBorder),
            color = UgashopSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenDirections)
                .testTag("shop_location_map_card"),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF3EFE6)),
                ) {
                    val w = size.width
                    val h = size.height

                    // Park & market blocks
                    drawRect(
                        color = Color(0xFFD9EED6),
                        topLeft = Offset(0f, 0f),
                        size = Size(w * 0.28f, h * 0.52f),
                    )
                    drawRect(
                        color = Color(0xFFE7E2D8),
                        topLeft = Offset(w * 0.68f, h * 0.55f),
                        size = Size(w * 0.26f, h * 0.36f),
                    )

                    // Major Kampala / Ugandan town roads
                    drawLine(Color.White, Offset(0f, h * 0.34f), Offset(w, h * 0.58f), strokeWidth = 14f)
                    drawLine(Color.White, Offset(w * 0.28f, 0f), Offset(w * 0.62f, h), strokeWidth = 14f)
                    drawLine(
                        Color(0xFFFBE2B4),
                        Offset(0f, h * 0.74f),
                        Offset(w, h * 0.22f),
                        strokeWidth = 11f,
                        pathEffect = PathEffect.cornerPathEffect(12f),
                    )

                    // Radar halo around shop pin
                    drawCircle(
                        color = UgashopOrange.copy(alpha = 0.18f),
                        radius = 52f,
                        center = Offset(w * 0.5f, h * 0.48f),
                    )
                    drawCircle(
                        color = UgashopOrange.copy(alpha = 0.34f),
                        radius = 24f,
                        center = Offset(w * 0.5f, h * 0.48f),
                    )
                }

                // Shop name label + map pin in center
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = UgashopSurface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = product.shopName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = UgashopInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "${product.shopName} location pin",
                        tint = UgashopOrange,
                        modifier = Modifier.size(34.dp),
                    )
                }

                // Top-right "Open Map" directions button
                Surface(
                    onClick = onOpenDirections,
                    shape = RoundedCornerShape(10.dp),
                    color = UgashopOrange,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .testTag("open_shop_map_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Directions,
                            contentDescription = "Open directions in Maps",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Open Map",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }

                // Bottom-left area + GPS pin chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UgashopSurface.copy(alpha = 0.96f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = LowestPriceGreen,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(
                                text = "${product.locationArea}, ${product.city}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = UgashopInk,
                            )
                            Text(
                                text = "PIN: $coordsLabel",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = UgashopMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}
