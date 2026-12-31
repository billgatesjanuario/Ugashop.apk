package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Product
import com.example.ui.screens.UgashopVectorBagLogo
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.StarAmber
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopOrangeDark
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.UgashopSurfaceVariant
import com.example.util.FormatUtils

@Composable
fun UgashopBrandLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UgashopVectorBagLogo(
            modifier = Modifier.size(36.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = UgashopOrange, fontWeight = FontWeight.ExtraBold)) {
                    append("Uga")
                }
                withStyle(SpanStyle(color = UgashopInk, fontWeight = FontWeight.ExtraBold)) {
                    append("shop")
                }
            },
            fontFamily = PlusJakartaSans,
            fontSize = 20.sp,
            letterSpacing = (-0.5).sp,
        )
    }
}

@Composable
fun LocationSelectorPill(
    selectedLocation: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("location_selector_button"),
        shape = RoundedCornerShape(50),
        color = UgashopSurface,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, UgashopBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Selected Location",
                tint = UgashopOrange,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = selectedLocation,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = UgashopInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 128.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Choose Location",
                tint = UgashopMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag("notifications_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.NotificationsNone,
                contentDescription = "Notifications",
                tint = UgashopInk,
                modifier = Modifier.size(24.dp),
            )
        }
        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(UgashopOrange)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
fun UgashopSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    placeholder: String = "Search phones, shoes, TVs...",
    readOnlyClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (readOnlyClick != null) Modifier.clickable(onClick = readOnlyClick)
                else Modifier
            ),
        shape = RoundedCornerShape(50),
        color = UgashopSurface,
        shadowElevation = 3.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, UgashopBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = UgashopMuted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (readOnlyClick != null) {
                    Text(
                        text = if (query.isEmpty()) placeholder else query,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                        color = if (query.isEmpty()) UgashopMuted else UgashopInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = UgashopInk,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(UgashopOrange),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input"),
                        decorationBox = { innerTextField ->
                            if (query.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                                    color = UgashopMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        },
                    )
                }
            }
            if (query.isNotEmpty() && readOnlyClick == null) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("clear_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = UgashopMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Surface(
                onClick = {
                    if (readOnlyClick != null) readOnlyClick() else onSearch()
                },
                shape = RoundedCornerShape(50),
                color = UgashopOrange,
                modifier = Modifier.testTag("search_submit_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

fun categoryIconFor(category: String): ImageVector {
    return when {
        category.contains("Phone", ignoreCase = true) -> Icons.Filled.PhoneAndroid
        category.contains("Fashion", ignoreCase = true) -> Icons.Filled.Checkroom
        category.contains("Shoe", ignoreCase = true) -> Icons.Filled.ShoppingBag
        category.contains("Electronic", ignoreCase = true) -> Icons.Filled.ElectricalServices
        category.contains("TV", ignoreCase = true) -> Icons.Filled.Tv
        category.contains("Home", ignoreCase = true) -> Icons.Filled.Weekend
        category.contains("Beauty", ignoreCase = true) -> Icons.Filled.FaceRetouchingNatural
        category.contains("Car", ignoreCase = true) -> Icons.Filled.DirectionsCar
        category.contains("Food", ignoreCase = true) -> Icons.Filled.Restaurant
        category.contains("Building", ignoreCase = true) -> Icons.Filled.Construction
        category.contains("Farm", ignoreCase = true) -> Icons.Filled.Agriculture
        category.contains("Service", ignoreCase = true) -> Icons.Filled.Build
        else -> Icons.Filled.MoreHoriz
    }
}

@Composable
fun ProductPhoto(
    imageUrl: String?,
    category: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_seller_avatar)
    } else {
        null
    }
    Box(
        modifier = modifier.background(UgashopSurfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIconFor(category),
            contentDescription = null,
            tint = UgashopOrange.copy(alpha = 0.35f),
            modifier = Modifier.size(40.dp),
        )
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun LowestPriceBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = LowestPriceGreen,
    ) {
        Text(
            text = "LOWEST PRICE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
            ),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun VerifiedSellerBadge(
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = LowestPriceBg,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 2.dp else 3.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Verified Seller",
                tint = LowestPriceGreen,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "Verified Seller",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 9.5.sp else 10.5.sp,
                ),
                color = LowestPriceGreen,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ProductGridCard(
    product: Product,
    isLowestPrice: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UgashopSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, UgashopBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(UgashopSurfaceVariant),
            ) {
                ProductPhoto(
                    imageUrl = product.imageUrls.firstOrNull(),
                    category = product.category,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                )
                if (isLowestPrice) {
                    LowestPriceBadge(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("fav_button_${product.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                            tint = if (isFavorite) UgashopOrange else UgashopMuted,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                    color = UgashopInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2,
                )
                Text(
                    text = FormatUtils.formatUgx(product.priceUgx),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = UgashopOrange,
                    maxLines = 1,
                )
                if (product.oldPriceUgx != null && product.oldPriceUgx > product.priceUgx) {
                    val discountPct = FormatUtils.discountPercent(product.priceUgx, product.oldPriceUgx)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = FormatUtils.formatUgx(product.oldPriceUgx),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough,
                                fontSize = 11.sp,
                            ),
                            color = UgashopMuted,
                            maxLines = 1,
                        )
                        if (discountPct != null && discountPct > 0) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = UgashopPeach,
                            ) {
                                Text(
                                    text = "-$discountPct%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = UgashopOrangeDark,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = UgashopMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${product.locationArea} • ~${String.format("%.1f", product.distanceKm)} km",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = UgashopMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = UgashopOrange,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = product.shopName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = UgashopInk.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (product.isVerifiedShop) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Verified Seller",
                                tint = LowestPriceGreen,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StarAmber,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format("%.1f", product.rating),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = UgashopInk,
                        )
                    }
                }
                if (product.isVerifiedShop) {
                    VerifiedSellerBadge(
                        compact = true,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
