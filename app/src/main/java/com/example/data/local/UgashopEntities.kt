package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.MobileMoneyCarrier
import com.example.model.Product
import com.example.model.SellerVerificationStatus
import com.example.model.SpecItem

@Entity(tableName = "posted_products")
data class PostedProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val compareKey: String,
    val category: String,
    val priceUgx: Long,
    val oldPriceUgx: Long?,
    val condition: String,
    val description: String,
    val shopName: String,
    val isVerifiedShop: Boolean,
    val locationArea: String,
    val city: String,
    val distanceKm: Double,
    val rating: Double,
    val whatsappNumber: String,
    val imageUrlsSerialized: String,
    val freeDelivery: Boolean,
    val createdAtMillis: Long,
    val ownerId: String = "",
    val sellerAvatarUri: String = "",
    val latitude: Double = 0.3136,
    val longitude: Double = 32.5811,
) {
    fun toProduct(): Product {
        val urls = imageUrlsSerialized
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return Product(
            id = id,
            name = name,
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
            isVerifiedShop = isVerifiedShop,
            shopSalesCount = 1,
            locationArea = locationArea,
            city = city,
            distanceKm = distanceKm,
            rating = rating,
            whatsappNumber = whatsappNumber,
            imageUrls = urls,
            freeDelivery = freeDelivery,
            createdAtMillis = createdAtMillis,
            isUserPosted = true,
            latitude = latitude,
            longitude = longitude,
            ownerId = ownerId,
            sellerAvatarUri = sellerAvatarUri.ifBlank { null },
        )
    }

    companion object {
        fun fromProduct(product: Product): PostedProductEntity = PostedProductEntity(
            id = product.id,
            name = product.name,
            compareKey = product.compareKey,
            category = product.category,
            priceUgx = product.priceUgx,
            oldPriceUgx = product.oldPriceUgx,
            condition = product.condition,
            description = product.description,
            shopName = product.shopName,
            isVerifiedShop = product.isVerifiedShop,
            locationArea = product.locationArea,
            city = product.city,
            distanceKm = product.distanceKm,
            rating = product.rating,
            whatsappNumber = product.whatsappNumber,
            imageUrlsSerialized = product.imageUrls.joinToString("|"),
            freeDelivery = product.freeDelivery,
            createdAtMillis = product.createdAtMillis,
            ownerId = product.ownerId,
            sellerAvatarUri = product.sellerAvatarUri ?: "",
            latitude = product.latitude,
            longitude = product.longitude,
        )
    }
}

@Entity(tableName = "cart_entries")
data class CartEntryEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val name: String = "",
    val compareKey: String = "",
    val category: String = "",
    val priceUgx: Long = 0L,
    val shopName: String = "",
    val locationArea: String = "",
    val city: String = "Kampala",
    val imageUrl: String = "",
    val whatsappNumber: String = "256772410885",
) {
    fun toOfflineProduct(): Product = Product(
        id = productId,
        name = name.ifBlank { "Saved Item" },
        compareKey = compareKey.ifBlank { productId },
        category = category.ifBlank { "Electronics" },
        priceUgx = priceUgx,
        condition = "New",
        description = "Saved to your Liked items (${shopName.ifBlank { "Ugashop" }}, $locationArea). Available offline.",
        shopName = shopName.ifBlank { "Ugashop Seller" },
        isVerifiedShop = true,
        locationArea = locationArea.ifBlank { city },
        city = city.ifBlank { "Kampala" },
        distanceKm = 0.0,
        rating = 4.8,
        whatsappNumber = whatsappNumber.ifBlank { "256772410885" },
        imageUrls = if (imageUrl.isNotBlank()) listOf(imageUrl) else emptyList(),
        freeDelivery = true,
        createdAtMillis = System.currentTimeMillis(),
    )

    companion object {
        fun fromProduct(product: Product): FavoriteEntity = FavoriteEntity(
            productId = product.id,
            name = product.name,
            compareKey = product.compareKey,
            category = product.category,
            priceUgx = product.priceUgx,
            shopName = product.shopName,
            locationArea = product.locationArea,
            city = product.city,
            imageUrl = product.imageUrls.firstOrNull() ?: "",
            whatsappNumber = product.whatsappNumber,
        )
    }
}

@Entity(tableName = "user_prefs")
data class UserPrefsEntity(
    @PrimaryKey val id: Int = 1,
    val selectedLocation: String,
    val shopName: String,
    val whatsappNumber: String,
    val buyerName: String,
    val notificationsEnabled: Boolean,
    val currentCity: String = "Kampala",
    val registeredName: String = "",
    val registeredPhone: String = "",
    val registeredEmail: String = "",
    val registeredPassword: String = "",
    val registeredProvider: String = "PHONE",
    val isSignedIn: Boolean = false,
    val isGuest: Boolean = false,
    val sellerStatus: String = SellerVerificationStatus.UNVERIFIED.name,
    val sellerSelfieUri: String = "",
    val sellerShopName: String = "",
    val sellerDistrict: String = "Kampala",
    val sellerTown: String = "",
    val sellerStreet: String = "",
    val sellerNin: String = "",
    val sellerDob: String = "",
    val sellerPhone: String = "",
    val sellerCarrier: String = MobileMoneyCarrier.MTN.name,
    val sellerOwnerKey: String = "",
)
