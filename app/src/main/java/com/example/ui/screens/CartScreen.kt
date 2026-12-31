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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CartDisplayItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.ui.components.AirtelMoneyIcon
import com.example.ui.components.MtnMomoIcon
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.UgashopSurfaceVariant
import com.example.util.FormatUtils
import com.example.viewmodel.UgashopUiState

@Composable
fun CartScreen(
    uiState: UgashopUiState,
    onBack: () -> Unit,
    onProductClick: (Product) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: (PaymentMethod, Long) -> OrderRecord?,
    onBrowseDeals: () -> Unit,
) {
    var selectedPayment by remember { mutableStateOf(PaymentMethod.MTN_MOMO) }
    var confirmedOrder by remember { mutableStateOf<OrderRecord?>(null) }

    val deliveryFeeUgx = remember(uiState.cartTotalUgx) {
        if (uiState.cartTotalUgx == 0L || uiState.cartTotalUgx >= 100_000L) 0L else 5_000L
    }
    val grandTotalUgx = uiState.cartTotalUgx + deliveryFeeUgx

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = UgashopInk)
                }
                Column {
                    Text(
                        text = "Shopping Cart",
                        style = MaterialTheme.typography.titleLarge,
                        color = UgashopInk,
                    )
                    Text(
                        text = "${uiState.cartCount} items",
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                    )
                }
            }
            if (uiState.cartItems.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Text("Clear all", color = UgashopOrange)
                }
            }
        }

        if (uiState.cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .padding(bottom = 84.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(84.dp),
                        shape = CircleShape,
                        color = UgashopPeach,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = null,
                                tint = UgashopOrange,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }
                    Text(
                        text = "Your Ugashop cart is empty",
                        style = MaterialTheme.typography.titleLarge,
                        color = UgashopInk,
                    )
                    Text(
                        text = "Compare lowest prices from Kampala, Owino, Wandegeya & Jinja, then add items here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = UgashopMuted,
                    )
                    Button(
                        onClick = onBrowseDeals,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Browse Lowest Prices")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.cartItems, key = { it.product.id }) { item ->
                    CartItemRow(
                        item = item,
                        onClick = { onProductClick(item.product) },
                        onDecrease = { onUpdateQuantity(item.product.id, item.quantity - 1) },
                        onIncrease = { onUpdateQuantity(item.product.id, item.quantity + 1) },
                        onRemove = { onUpdateQuantity(item.product.id, 0) },
                    )
                }

                // Payment Method Selection: MTN MoMo / Airtel Money / Cash on Delivery
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Payment Method",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = UgashopInk,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PaymentOptionChip(
                            label = "MTN MoMo",
                            selected = selectedPayment == PaymentMethod.MTN_MOMO,
                            activeBg = Color(0xFFFEF08A),
                            activeBorder = Color(0xFFEAB308),
                            activeText = Color(0xFF111827),
                            onClick = { selectedPayment = PaymentMethod.MTN_MOMO },
                            brandIcon = { MtnMomoIcon(size = 24.dp) },
                            modifier = Modifier
                                .weight(1.05f)
                                .testTag("cart_pay_mtn"),
                        )
                        PaymentOptionChip(
                            label = "Airtel Money",
                            selected = selectedPayment == PaymentMethod.AIRTEL_MONEY,
                            activeBg = Color(0xFFFEE2E2),
                            activeBorder = Color(0xFFDC2626),
                            activeText = Color(0xFFB91C1C),
                            onClick = { selectedPayment = PaymentMethod.AIRTEL_MONEY },
                            brandIcon = { AirtelMoneyIcon(size = 24.dp) },
                            modifier = Modifier
                                .weight(1.05f)
                                .testTag("cart_pay_airtel"),
                        )
                        PaymentOptionChip(
                            label = "Cash",
                            selected = selectedPayment == PaymentMethod.CASH_ON_DELIVERY,
                            activeBg = UgashopPeach,
                            activeBorder = UgashopOrange,
                            activeText = UgashopOrange,
                            onClick = { selectedPayment = PaymentMethod.CASH_ON_DELIVERY },
                            modifier = Modifier
                                .weight(0.7f)
                                .testTag("cart_pay_cash"),
                        )
                    }
                }
            }

            // Subtotal, Delivery Fee, Total UGX & Checkout Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                shape = RoundedCornerShape(20.dp),
                color = UgashopSurface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, UgashopBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = UgashopMuted)
                        Text(FormatUtils.formatUgx(uiState.cartTotalUgx), style = MaterialTheme.typography.titleSmall, color = UgashopInk)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Delivery Fee (Kampala)", style = MaterialTheme.typography.bodyMedium, color = UgashopMuted)
                        Text(
                            text = if (deliveryFeeUgx == 0L) "Free" else FormatUtils.formatUgx(deliveryFeeUgx),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (deliveryFeeUgx == 0L) LowestPriceGreen else UgashopInk,
                        )
                    }
                    HorizontalDivider(color = UgashopBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, color = UgashopInk)
                        Text(
                            text = FormatUtils.formatUgx(grandTotalUgx),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = UgashopOrange,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val order = onCheckout(selectedPayment, deliveryFeeUgx)
                            if (order != null) {
                                confirmedOrder = order
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("cart_checkout_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                    ) {
                        Text(
                            text = "Checkout • Pay with ${selectedPayment.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }

    val orderDone = confirmedOrder
    if (orderDone != null) {
        AlertDialog(
            onDismissRequest = { confirmedOrder = null },
            icon = {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LowestPriceGreen, modifier = Modifier.size(44.dp))
            },
            title = { Text("Order Placed!") },
            text = {
                Text("Order ${orderDone.id} via ${orderDone.paymentMethod.label} for ${FormatUtils.formatUgx(orderDone.totalUgx)} is confirmed. Track it in Profile > My Orders.")
            },
            confirmButton = {
                Button(
                    onClick = { confirmedOrder = null },
                    colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                ) {
                    Text("Done")
                }
            },
        )
    }
}

@Composable
private fun PaymentOptionChip(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeBorder: Color,
    activeText: Color,
    onClick: () -> Unit,
    brandIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeBg else UgashopSurfaceVariant,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeBorder else UgashopBorder,
        ),
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (brandIcon != null) {
                brandIcon()
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.5.sp,
                ),
                color = if (selected) activeText else UgashopMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartDisplayItem,
    onClick: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        onClick = onClick,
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
                imageUrl = item.product.imageUrls.firstOrNull(),
                category = item.product.category,
                contentDescription = item.product.name,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = UgashopInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.product.shopName} • ${item.product.locationArea}",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopMuted,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = FormatUtils.formatUgx(item.product.priceUgx * item.quantity),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    ),
                    color = UgashopOrange,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove item",
                        tint = UgashopMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrease) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Decrease quantity",
                            tint = UgashopInk,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = UgashopInk,
                    )
                    IconButton(onClick = onIncrease) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Increase quantity",
                            tint = UgashopOrange,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
