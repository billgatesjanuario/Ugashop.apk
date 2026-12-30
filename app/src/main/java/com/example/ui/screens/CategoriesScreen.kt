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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UgandaMockData
import com.example.model.CategoryInfo
import com.example.ui.components.LocationSelectorPill
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.UgashopSearchBar
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopOrangeDark
import com.example.ui.theme.UgashopOrangeLight
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopSurface
import com.example.viewmodel.UgashopUiState

@Composable
fun CategoriesScreen(
    uiState: UgashopUiState,
    onOpenLocationPicker: () -> Unit,
    onOpenNotifications: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onBrowseAllClick: () -> Unit,
) {
    var filterText by remember { mutableStateOf("") }

    val filteredCategories = remember(filterText) {
        val q = filterText.trim().lowercase()
        if (q.isEmpty()) {
            UgandaMockData.allCategories
        } else {
            UgandaMockData.allCategories.filter {
                it.title.lowercase().contains(q)
            }
        }
    }
    val categoryPairs = filteredCategories.chunked(2)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LocationSelectorPill(
                        selectedLocation = uiState.userProfile.selectedLocation,
                        onClick = onOpenLocationPicker,
                    )
                    NotificationBellButton(
                        unreadCount = 2,
                        onClick = onOpenNotifications,
                    )
                }

                UgashopSearchBar(
                    query = filterText,
                    onQueryChange = { filterText = it },
                    onSearch = {
                        filteredCategories.firstOrNull()?.let { onCategorySelected(it.title) }
                    },
                    placeholder = "Search categories...",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "All Categories",
                            style = MaterialTheme.typography.headlineMedium,
                            color = UgashopInk,
                        )
                        Text(
                            text = "Shop everything you need",
                            style = MaterialTheme.typography.bodyMedium,
                            color = UgashopMuted,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = UgashopPeach,
                    ) {
                        Text(
                            text = "${UgandaMockData.allCategories.size} Categories",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = UgashopOrangeDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        items(categoryPairs, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CategoryGridCard(
                    category = pair[0],
                    onClick = { onCategorySelected(pair[0].title) },
                    modifier = Modifier.weight(1f),
                )
                if (pair.size > 1) {
                    CategoryGridCard(
                        category = pair[1],
                        onClick = { onCategorySelected(pair[1].title) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Bottom Promo Banner matching mockup
        item {
            Surface(
                onClick = onBrowseAllClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("categories_browse_all_banner"),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(UgashopOrange, UgashopOrangeLight)
                            )
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need something specific?",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Find it from trusted sellers near you",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                onClick = onBrowseAllClick,
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Browse All",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = UgashopOrangeDark,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = UgashopOrangeDark,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    category: CategoryInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UgashopSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(0.5.dp, UgashopBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = UgashopPeach,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIconFor(category.title),
                        contentDescription = null,
                        tint = UgashopOrange,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                    color = UgashopInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.itemCountLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = UgashopMuted,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = UgashopOrange,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
