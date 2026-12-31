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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.model.SortOption
import com.example.ui.components.LowestPriceBadge
import com.example.ui.components.ProductPhoto
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.StarAmber
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopSurface
import com.example.util.FormatUtils
import com.example.viewmodel.UgashopUiState

@Composable
fun SearchResultsScreen(
    uiState: UgashopUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onToggleAreaChip: (String?) -> Unit,
    onClearCategoryOrShop: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onOpenLikedOffline: () -> Unit = {},
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val areaQuickChips = listOf("Rubirizi", "Kikuubo", "Owino", "Namirembe", "Ntinda", "Wandegeya", "Jinja", "Gulu", "Mbale")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Top search bar with Back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("search_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = UgashopInk,
                )
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                color = UgashopSurface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = UgashopMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = UgashopInk,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(UgashopOrange),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_results_input"),
                        decorationBox = { inner ->
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search phones, shoes, TVs...",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = UgashopMuted,
                                )
                            }
                            inner()
                        },
                    )
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear",
                                tint = UgashopOrange,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                onClick = {
                    val nextSort = when (uiState.selectedSort) {
                        SortOption.PRICE_LOW_TO_HIGH -> SortOption.NEAREST
                        SortOption.NEAREST -> SortOption.NEWEST
                        SortOption.NEWEST -> SortOption.VERIFIED_SHOPS
                        SortOption.VERIFIED_SHOPS -> SortOption.PRICE_LOW_TO_HIGH
                    }
                    onSelectSort(nextSort)
                },
                shape = RoundedCornerShape(14.dp),
                color = UgashopOrange,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Cycle sort filter",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Results summary + active context tag
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${uiState.searchResults.size} results",
                    style = MaterialTheme.typography.titleSmall,
                    color = UgashopInk,
                )
                val activeTag = uiState.selectedShopName ?: uiState.selectedCategory
                if (activeTag != null) {
                    Surface(
                        onClick = onClearCategoryOrShop,
                        shape = RoundedCornerShape(50),
                        color = UgashopPeach,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = activeTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = UgashopOrange,
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear filter",
                                tint = UgashopOrange,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = UgashopSurface,
                border = BorderStroke(1.dp, UgashopBorder),
            ) {
                Text(
                    text = "Sort: ${uiState.selectedSort.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = UgashopInk,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Primary Sort / Filter Chips: Price: Low to High (default), Nearest, Newest, Verified Shops
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SortOption.entries) { option ->
                val selected = uiState.selectedSort == option
                Surface(
                    onClick = { onSelectSort(option) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) UgashopOrange else UgashopSurface,
                    border = if (selected) null else BorderStroke(1.dp, UgashopBorder),
                    modifier = Modifier.testTag("filter_chip_${option.name}"),
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        color = if (selected) Color.White else UgashopInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Quick Area Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                val allSelected = uiState.areaChipFilter == null
                Surface(
                    onClick = { onToggleAreaChip(null) },
                    shape = RoundedCornerShape(50),
                    color = if (allSelected) UgashopInk else UgashopSurface,
                    border = if (allSelected) null else BorderStroke(1.dp, UgashopBorder),
                ) {
                    Text(
                        text = "All Areas",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (allSelected) Color.White else UgashopMuted,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }
            items(areaQuickChips) { area ->
                val selected = uiState.areaChipFilter == area
                Surface(
                    onClick = { onToggleAreaChip(area) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) UgashopPeach else UgashopSurface,
                    border = BorderStroke(1.dp, if (selected) UgashopOrange else UgashopBorder),
                ) {
                    Text(
                        text = area,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) UgashopOrange else UgashopInk,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (!uiState.isOnline) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .testTag("search_offline_notice"),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(56.dp),
                    )
                    Text(
                        text = "Nearby items unreachable offline",
                        style = MaterialTheme.typography.titleMedium,
                        color = UgashopInk,
                    )
                    Text(
                        text = "Connect to internet to browse shops near ${uiState.userProfile.selectedLocation}. Your Liked items remain accessible offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                    )
                    Button(
                        onClick = onOpenLikedOffline,
                        colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                        shape = RoundedCornerShape(50),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View Liked Items (${uiState.offlineLikedProducts.size})")
                    }
                }
            }
        } else if (uiState.searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SearchOff,
                        contentDescription = null,
                        tint = UgashopOrange.copy(alpha = 0.6f),
                        modifier = Modifier.size(56.dp),
                    )
                    Text(
                        text = "No matching items found",
                        style = MaterialTheme.typography.titleMedium,
                        color = UgashopInk,
                    )
                    Text(
                        text = "Try searching another item or clearing your area/category filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = UgashopMuted,
                    )
                    Button(
                        onClick = {
                            onQueryChange("")
                            onClearCategoryOrShop()
                            onToggleAreaChip(null)
                            onSelectSort(SortOption.PRICE_LOW_TO_HIGH)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text("Show All Lowest Prices")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.searchResults, key = { it.id }) { product ->
                    SearchResultCard(
                        product = product,
                        isLowestPrice = uiState.lowestPriceIds.contains(product.id),
                        isFavorite = uiState.favoriteIds.contains(product.id),
                        onClick = { onProductClick(product) },
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        onAddToCart = { onAddToCart(product) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    product: Product,
    isLowestPrice: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_result_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UgashopSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(0.5.dp, UgashopBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(106.dp)
                    .clip(RoundedCornerShape(12.dp)),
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
                            .align(Alignment.TopStart)
                            .padding(5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                        color = UgashopInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Save favorite",
                        tint = if (isFavorite) UgashopOrange else UgashopMuted,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(20.dp)
                            .clickable(onClick = onToggleFavorite),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = FormatUtils.formatUgx(product.priceUgx),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = UgashopOrange,
                    )
                    if (product.oldPriceUgx != null && product.oldPriceUgx > product.priceUgx) {
                        Text(
                            text = FormatUtils.formatUgx(product.oldPriceUgx),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = UgashopMuted,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = UgashopMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "${product.city} • ${product.locationArea} • ~${String.format("%.1f", product.distanceKm)} km",
                        style = MaterialTheme.typography.bodySmall,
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = UgashopOrange,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = product.shopName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = UgashopInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (product.isVerifiedShop) {
                            VerifiedSellerBadge(compact = true)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StarAmber,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = String.format("%.1f", product.rating),
                            style = MaterialTheme.typography.labelMedium,
                            color = UgashopInk,
                        )
                    }

                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier.testTag("add_cart_${product.id}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(UgashopOrange),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add to Cart",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
