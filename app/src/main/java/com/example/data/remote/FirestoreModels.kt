package com.example.data.remote

import androidx.annotation.Keep
import com.example.model.NotificationAlert
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.SpecItem
import com.example.model.UserProfile
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.concurrent.TimeUnit

@Keep
@IgnoreExtraProperties
data class CloudListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val title: String = "",
    val compareKey: String = "",
    val category: String = "",
    val priceUgx: Long = 0L,
    val oldPriceUgx: Long? = null,
    val condition: String = "New",
    val description: String = "",
    val shopName: String = "",
    val verifiedShop: Boolean = false,
    val shopSalesCount: Long = 0L,
    val locationArea: String = "",
    val city: String = "Kampala",
    val latitude: Double = 0.3136,
    val longitude: Double = 32.5811,
    val rating: Double = 4.8,
    val shopContact: String = "",
    val imageUrls: List<String> = emptyList(),
    val freeDelivery: Boolean = false,
    val marketStatus: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toProduct(currentUserId: String? = null): Product {
        val createdMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis()
        return Product(
            id = id,
            name = title,
            compareKey = compareKey,
            category = category,
            priceUgx = priceUgx,
            oldPriceUgx = oldPriceUgx,
            condition = condition,
            description = description,
            specifications = listOf(
                SpecItem("Condition", condition),
                SpecItem("Category", category),
                SpecItem("Location", "$locationArea, $city"),
                SpecItem("Delivery", if (freeDelivery) "Available" else "Pickup / Negotiable"),
            ),
            shopName = shopName,
            isVerifiedShop = verifiedShop,
            shopSalesCount = shopSalesCount.toInt(),
            locationArea = locationArea,
            city = city,
            distanceKm = 1.0,
            rating = rating,
            whatsappNumber = shopContact,
            imageUrls = imageUrls,
            freeDelivery = freeDelivery,
            createdAtMillis = createdMillis,
            isUserPosted = currentUserId != null && sellerId == currentUserId,
            latitude = latitude,
            longitude = longitude,
            ownerId = sellerId,
        )
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun toCreateMap(product: Product, sellerId: String): Map<String, Any> {
            val safePrice = product.priceUgx.coerceIn(100L, 500_000_000L)
            val safeOldPrice = product.oldPriceUgx?.coerceIn(0L, 500_000_000L)
            val raw = mutableMapOf<String, Any?>(
                "sellerId" to sellerId,
                "title" to product.name.trim().take(120).ifEmpty { "Ugashop Item" },
                "compareKey" to product.compareKey.trim().take(80).ifEmpty { "item-${product.id}" },
                "category" to product.category.trim().take(50).ifEmpty { "Electronics" },
                "priceUgx" to safePrice,
                "oldPriceUgx" to safeOldPrice,
                "condition" to if (product.condition == "Used") "Used" else "New",
                "description" to product.description.trim().take(1000).ifEmpty { product.name },
                "shopName" to product.shopName.trim().take(80).ifEmpty { "Ugashop Seller" },
                "verifiedShop" to product.isVerifiedShop,
                "shopSalesCount" to product.shopSalesCount.toLong().coerceIn(0L, 1_000_000L),
                "locationArea" to product.locationArea.trim().take(80).ifEmpty { "Kampala" },
                "city" to product.city.trim().take(60).ifEmpty { "Kampala" },
                "latitude" to product.latitude.coerceIn(-90.0, 90.0),
                "longitude" to product.longitude.coerceIn(-180.0, 180.0),
                "rating" to product.rating.coerceIn(0.0, 5.0),
                "shopContact" to product.whatsappNumber.trim().take(30).ifEmpty { "256772410885" },
                "imageUrls" to product.imageUrls.take(5),
                "freeDelivery" to product.freeDelivery,
                "marketStatus" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val shopName: String = "",
    val whatsappNumber: String = "",
    val selectedLocation: String = "Kampala, Uganda",
    val currentCity: String = "Kampala",
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toUserProfile(): UserProfile = UserProfile(
        selectedLocation = selectedLocation.ifBlank { "Kampala, Uganda" },
        shopName = shopName.ifBlank { "Kampala Deals Hub" },
        whatsappNumber = whatsappNumber.ifBlank { "+256 772 410 885" },
        buyerName = displayName.ifBlank { "Ugashop Buyer" },
        notificationsEnabled = notificationsEnabled,
        currentCity = currentCity.ifBlank { "Kampala" },
    )
}

@Keep
@IgnoreExtraProperties
data class UserLikeDoc(
    @DocumentId val id: String = "",
    val productId: String = "",
    val title: String = "",
    val compareKey: String = "",
    val category: String = "",
    val priceUgx: Long = 0L,
    val shopName: String = "",
    val locationArea: String = "",
    val city: String = "Kampala",
    val imageUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toFallbackProduct(): Product = Product(
        id = productId.ifBlank { id },
        name = title,
        compareKey = compareKey,
        category = category,
        priceUgx = priceUgx,
        condition = "New",
        description = "Saved item from $shopName in $locationArea, $city (Available offline).",
        shopName = shopName,
        isVerifiedShop = true,
        locationArea = locationArea,
        city = city,
        distanceKm = 0.0,
        rating = 4.8,
        whatsappNumber = "256772410885",
        imageUrls = if (imageUrl.isNotBlank()) listOf(imageUrl) else emptyList(),
        freeDelivery = true,
        createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    )
}

@Keep
@IgnoreExtraProperties
data class ArrivalNotificationDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val originCity: String = "",
    val arrivedCity: String = "",
    val nearbyArea: String = "",
    val matchedProductId: String = "",
    val matchedCategory: String = "",
    val distanceKm: Double = 0.0,
    val imageUrl: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toNotificationAlert(): NotificationAlert {
        val ts = (updatedAt ?: createdAt)?.toDate()?.time
        val timeLabel = if (ts == null) {
            "Just now"
        } else {
            val mins = TimeUnit.MILLISECONDS.toMinutes((System.currentTimeMillis() - ts).coerceAtLeast(0L))
            when {
                mins < 1 -> "Just now"
                mins < 60 -> "${mins}m ago"
                mins < 1440 -> "${mins / 60}h ago"
                else -> "${mins / 1440}d ago"
            }
        }
        return NotificationAlert(
            id = id,
            title = title,
            message = body,
            timeAgo = timeLabel,
            isUnread = !read,
            targetQuery = null,
            originCity = originCity,
            arrivedCity = arrivedCity,
            nearbyArea = nearbyArea,
            matchedProductId = matchedProductId.ifBlank { null },
            distanceKm = distanceKm,
            imageUrl = imageUrl.ifBlank { null },
        )
    }
}

@Keep
@IgnoreExtraProperties
data class UserOrderDoc(
    @DocumentId val id: String = "",
    val itemsSummary: String = "",
    val totalUgx: Long = 0L,
    val paymentMethod: String = "",
    val status: String = "",
    val deliveryCity: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toOrderRecord(): OrderRecord {
        val method = enumValues<PaymentMethod>().firstOrNull { it.name == paymentMethod || it.label == paymentMethod }
            ?: PaymentMethod.MTN_MOMO
        return OrderRecord(
            id = id.take(8).uppercase(),
            itemsSummary = itemsSummary,
            totalUgx = totalUgx,
            paymentMethod = method,
            status = status,
            dateLabel = deliveryCity.ifBlank { "Today" },
        )
    }
}
