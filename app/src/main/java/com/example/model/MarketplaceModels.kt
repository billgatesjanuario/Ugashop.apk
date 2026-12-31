package com.example.model

enum class SortOption(val label: String) {
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    NEAREST("Nearest"),
    NEWEST("Newest"),
    VERIFIED_SHOPS("Verified Shops"),
}

data class SpecItem(
    val label: String,
    val value: String,
)

data class Product(
    val id: String,
    val name: String,
    val compareKey: String,
    val category: String,
    val priceUgx: Long,
    val oldPriceUgx: Long? = null,
    val condition: String = "New",
    val description: String,
    val specifications: List<SpecItem> = emptyList(),
    val shopName: String,
    val isVerifiedShop: Boolean,
    val shopSalesCount: Int = 120,
    val locationArea: String,
    val city: String = "Kampala",
    val distanceKm: Double,
    val rating: Double,
    val whatsappNumber: String,
    val imageUrls: List<String>,
    val freeDelivery: Boolean = true,
    val createdAtMillis: Long,
    val isUserPosted: Boolean = false,
    val latitude: Double = 0.3136,
    val longitude: Double = 32.5811,
    val ownerId: String = "",
    val sellerAvatarUri: String? = null,
)

data class CategoryInfo(
    val id: String,
    val title: String,
    val shortTitle: String,
    val itemCountLabel: String,
)

data class LocationArea(
    val name: String,
    val subtitle: String,
    val city: String,
    val isAllAreas: Boolean = false,
    val latitude: Double = 0.3136,
    val longitude: Double = 32.5811,
)

data class CartDisplayItem(
    val product: Product,
    val quantity: Int,
)

data class UserProfile(
    val selectedLocation: String = "Kampala, Uganda",
    val shopName: String = "Kampala Deals Hub",
    val whatsappNumber: String = "+256 772 410 885",
    val buyerName: String = "Januario Kato",
    val notificationsEnabled: Boolean = true,
    val currentCity: String = "Kampala",
    val sellerAvatarUri: String? = null,
)

data class NotificationAlert(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean = true,
    val targetQuery: String? = null,
    val originCity: String = "",
    val arrivedCity: String = "",
    val nearbyArea: String = "",
    val matchedProductId: String? = null,
    val distanceKm: Double? = null,
    val imageUrl: String? = null,
)

enum class SellerVerificationStatus(val label: String) {
    UNVERIFIED("Not Verified"),
    PENDING_REVIEW("Pending Review"),
    APPROVED("Verified Seller"),
    REJECTED("Rejected"),
}

enum class MobileMoneyCarrier(val label: String) {
    MTN("MTN MoMo"),
    AIRTEL("Airtel Money"),
}

data class SellerApplication(
    val id: String,
    val shopName: String,
    val district: String,
    val town: String,
    val streetAddress: String,
    val gpsPinLabel: String,
    val shopFrontPhotoUri: String?,
    val idFrontPhotoUri: String?,
    val idBackPhotoUri: String?,
    val nationalIdFullName: String,
    val nin: String,
    val dateOfBirth: String,
    val carrier: MobileMoneyCarrier,
    val phoneNumber: String,
    val mobileMoneyName: String,
    val selfiePhotoUri: String?,
    val status: SellerVerificationStatus = SellerVerificationStatus.PENDING_REVIEW,
    val submittedAtLabel: String = "Just now",
    val isCurrentUser: Boolean = false,
)

enum class AuthProvider(val label: String) {
    PHONE("Phone"),
    GOOGLE("Google"),
    FACEBOOK("Facebook"),
    APPLE("Apple"),
}

data class RegisteredAccount(
    val fullName: String,
    val phone: String,
    val email: String = "",
    val password: String = "",
    val provider: AuthProvider = AuthProvider.PHONE,
)

enum class PaymentMethod(val label: String) {
    MTN_MOMO("MTN MoMo"),
    AIRTEL_MONEY("Airtel Money"),
    CASH_ON_DELIVERY("Cash on Delivery"),
}

data class OrderRecord(
    val id: String,
    val itemsSummary: String,
    val totalUgx: Long,
    val paymentMethod: PaymentMethod,
    val status: String,
    val dateLabel: String,
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timeLabel: String,
    val audioUri: String? = null,
    val audioDurationSec: Int = 0,
)

data class ChatThread(
    val id: String,
    val shopName: String,
    val locationArea: String,
    val isVerified: Boolean,
    val productName: String,
    val productPriceUgx: Long,
    val whatsappNumber: String,
    val messages: List<ChatMessage>,
    val sellerAvatarUri: String? = null,
    val productImageUrl: String? = null,
)
