package com.example.data

import com.example.data.local.CartEntryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PostedProductEntity
import com.example.data.local.UgashopDao
import com.example.data.local.UserPrefsEntity
import com.example.model.AuthProvider
import com.example.model.MobileMoneyCarrier
import com.example.model.Product
import com.example.model.RegisteredAccount
import com.example.model.SellerApplication
import com.example.model.SellerVerificationStatus
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AuthPrefsSnapshot(
    val isLoaded: Boolean = false,
    val registeredAccount: RegisteredAccount? = null,
    val isSignedIn: Boolean = false,
    val isGuest: Boolean = false,
    val sellerStatus: SellerVerificationStatus = SellerVerificationStatus.UNVERIFIED,
    val sellerSelfieUri: String? = null,
    val sellerApplication: SellerApplication? = null,
    val sellerOwnerKey: String = "",
)

class UgashopRepository(private val dao: UgashopDao) {

    val allProducts: Flow<List<Product>> = dao.observePostedProducts()
        .map { posted ->
            val userProducts = posted.map { it.toProduct() }
            userProducts + UgandaMockData.initialProducts
        }

    val cartQuantities: Flow<Map<String, Int>> = dao.observeCartEntries()
        .map { entries -> entries.associate { it.productId to it.quantity } }

    val favoriteIds: Flow<Set<String>> = dao.observeFavorites()
        .map { favs -> favs.map { it.productId }.toSet() }

    val favoriteProducts: Flow<List<Product>> = dao.observeFavorites()
        .map { favs -> favs.map { it.toOfflineProduct() } }

    val userProfile: Flow<UserProfile> = dao.observeUserPrefs()
        .map { prefs ->
            if (prefs == null) {
                UserProfile()
            } else {
                UserProfile(
                    selectedLocation = prefs.selectedLocation,
                    shopName = prefs.shopName,
                    whatsappNumber = prefs.whatsappNumber,
                    buyerName = prefs.buyerName,
                    notificationsEnabled = prefs.notificationsEnabled,
                    currentCity = prefs.currentCity.ifBlank { "Kampala" },
                    sellerAvatarUri = prefs.sellerSelfieUri.ifBlank { null },
                )
            }
        }

    val authPrefs: Flow<AuthPrefsSnapshot> = dao.observeUserPrefs()
        .map { prefs ->
            if (prefs == null) {
                AuthPrefsSnapshot(isLoaded = true)
            } else {
                val hasRegistered = prefs.registeredPhone.isNotBlank() || prefs.registeredEmail.isNotBlank()
                val account = if (hasRegistered) {
                    RegisteredAccount(
                        fullName = prefs.registeredName,
                        phone = prefs.registeredPhone,
                        email = prefs.registeredEmail,
                        password = prefs.registeredPassword,
                        provider = runCatching { AuthProvider.valueOf(prefs.registeredProvider) }
                            .getOrDefault(AuthProvider.PHONE),
                    )
                } else {
                    null
                }
                val parsedStatus = runCatching {
                    SellerVerificationStatus.valueOf(prefs.sellerStatus)
                }.getOrDefault(SellerVerificationStatus.UNVERIFIED)

                val sellerApp = if (parsedStatus == SellerVerificationStatus.APPROVED || prefs.sellerShopName.isNotBlank()) {
                    SellerApplication(
                        id = "app_user_current",
                        shopName = prefs.sellerShopName.ifBlank { prefs.shopName },
                        district = prefs.sellerDistrict.ifBlank { "Kampala" },
                        town = prefs.sellerTown.ifBlank { prefs.currentCity },
                        streetAddress = prefs.sellerStreet,
                        gpsPinLabel = "",
                        shopFrontPhotoUri = null,
                        idFrontPhotoUri = null,
                        idBackPhotoUri = null,
                        nationalIdFullName = prefs.buyerName,
                        nin = prefs.sellerNin,
                        dateOfBirth = prefs.sellerDob,
                        carrier = runCatching { MobileMoneyCarrier.valueOf(prefs.sellerCarrier) }
                            .getOrDefault(MobileMoneyCarrier.MTN),
                        phoneNumber = prefs.sellerPhone,
                        mobileMoneyName = prefs.buyerName,
                        selfiePhotoUri = prefs.sellerSelfieUri.ifBlank { null },
                        status = parsedStatus,
                        submittedAtLabel = "Verified",
                        isCurrentUser = true,
                    )
                } else {
                    null
                }

                AuthPrefsSnapshot(
                    isLoaded = true,
                    registeredAccount = account,
                    isSignedIn = prefs.isSignedIn,
                    isGuest = prefs.isGuest,
                    sellerStatus = parsedStatus,
                    sellerSelfieUri = prefs.sellerSelfieUri.ifBlank { null },
                    sellerApplication = sellerApp,
                    sellerOwnerKey = prefs.sellerOwnerKey,
                )
            }
        }

    val lowestPriceProductIds: Flow<Set<String>> = allProducts.map { products ->
        products.groupBy { it.compareKey }
            .values
            .mapNotNull { group -> group.minByOrNull { it.priceUgx }?.id }
            .toSet()
    }

    suspend fun addPostedProduct(product: Product) {
        dao.insertPostedProduct(PostedProductEntity.fromProduct(product))
    }

    suspend fun cacheCloudListings(cloudProducts: List<Product>, seedIds: Set<String>) {
        val entities = cloudProducts
            .filter { it.id.isNotBlank() && it.id !in seedIds }
            .map { PostedProductEntity.fromProduct(it) }
        if (entities.isNotEmpty()) {
            dao.insertPostedProducts(entities)
        }
    }

    suspend fun deletePostedProduct(productId: String) {
        dao.deletePostedProduct(productId)
    }

    suspend fun setCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartEntry(productId)
        } else {
            dao.upsertCartEntry(CartEntryEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun toggleFavorite(product: Product, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavorite(product.id)
        } else {
            dao.insertFavorite(FavoriteEntity.fromProduct(product))
        }
    }

    suspend fun syncFavoritesFromCloud(cloudLikedProducts: List<Product>) {
        cloudLikedProducts.forEach { product ->
            dao.insertFavorite(FavoriteEntity.fromProduct(product))
        }
    }

    suspend fun saveUserProfile(
        profile: UserProfile,
        authSnapshot: AuthPrefsSnapshot? = null,
        overrideSellerStatus: SellerVerificationStatus? = null,
        overrideSellerOwnerKey: String? = null,
        resetSellerDetails: Boolean = false,
    ) {
        val existing = dao.getUserPrefsOnce()
        val account = authSnapshot?.registeredAccount ?: existing?.let {
            if (it.registeredPhone.isNotBlank() || it.registeredEmail.isNotBlank()) {
                RegisteredAccount(
                    fullName = it.registeredName,
                    phone = it.registeredPhone,
                    email = it.registeredEmail,
                    password = it.registeredPassword,
                    provider = runCatching { AuthProvider.valueOf(it.registeredProvider) }
                        .getOrDefault(AuthProvider.PHONE),
                )
            } else {
                null
            }
        }

        val resolvedSellerStatus = when {
            resetSellerDetails -> SellerVerificationStatus.UNVERIFIED.name
            overrideSellerStatus != null -> overrideSellerStatus.name
            else -> existing?.sellerStatus ?: SellerVerificationStatus.UNVERIFIED.name
        }
        val resolvedSelfieUri = when {
            resetSellerDetails -> ""
            else -> profile.sellerAvatarUri
                ?: authSnapshot?.sellerSelfieUri
                ?: existing?.sellerSelfieUri
                ?: ""
        }
        val resolvedOwnerKey = overrideSellerOwnerKey ?: existing?.sellerOwnerKey ?: ""

        dao.saveUserPrefs(
            UserPrefsEntity(
                id = 1,
                selectedLocation = profile.selectedLocation,
                shopName = profile.shopName,
                whatsappNumber = profile.whatsappNumber,
                buyerName = profile.buyerName,
                notificationsEnabled = profile.notificationsEnabled,
                currentCity = profile.currentCity,
                registeredName = account?.fullName ?: "",
                registeredPhone = account?.phone ?: "",
                registeredEmail = account?.email ?: "",
                registeredPassword = account?.password ?: "",
                registeredProvider = account?.provider?.name ?: AuthProvider.PHONE.name,
                isSignedIn = authSnapshot?.isSignedIn ?: existing?.isSignedIn ?: false,
                isGuest = authSnapshot?.isGuest ?: existing?.isGuest ?: false,
                sellerStatus = resolvedSellerStatus,
                sellerSelfieUri = resolvedSelfieUri,
                sellerShopName = if (resetSellerDetails) "" else existing?.sellerShopName ?: "",
                sellerDistrict = if (resetSellerDetails) "Kampala" else existing?.sellerDistrict ?: "Kampala",
                sellerTown = if (resetSellerDetails) "" else existing?.sellerTown ?: "",
                sellerStreet = if (resetSellerDetails) "" else existing?.sellerStreet ?: "",
                sellerNin = if (resetSellerDetails) "" else existing?.sellerNin ?: "",
                sellerDob = if (resetSellerDetails) "" else existing?.sellerDob ?: "",
                sellerPhone = if (resetSellerDetails) "" else existing?.sellerPhone ?: "",
                sellerCarrier = if (resetSellerDetails) MobileMoneyCarrier.MTN.name else existing?.sellerCarrier ?: MobileMoneyCarrier.MTN.name,
                sellerOwnerKey = resolvedOwnerKey,
            )
        )
    }

    suspend fun saveSellerVerification(
        profile: UserProfile,
        application: SellerApplication,
        ownerKey: String,
    ) {
        val existing = dao.getUserPrefsOnce()
        dao.saveUserPrefs(
            UserPrefsEntity(
                id = 1,
                selectedLocation = profile.selectedLocation,
                shopName = application.shopName.ifBlank { profile.shopName },
                whatsappNumber = "+256 ${application.phoneNumber}",
                buyerName = application.nationalIdFullName.ifBlank { profile.buyerName },
                notificationsEnabled = profile.notificationsEnabled,
                currentCity = profile.currentCity,
                registeredName = existing?.registeredName ?: "",
                registeredPhone = existing?.registeredPhone ?: "",
                registeredEmail = existing?.registeredEmail ?: "",
                registeredPassword = existing?.registeredPassword ?: "",
                registeredProvider = existing?.registeredProvider ?: AuthProvider.PHONE.name,
                isSignedIn = existing?.isSignedIn ?: true,
                isGuest = false,
                sellerStatus = application.status.name,
                sellerSelfieUri = application.selfiePhotoUri ?: existing?.sellerSelfieUri ?: "",
                sellerShopName = application.shopName,
                sellerDistrict = application.district,
                sellerTown = application.town,
                sellerStreet = application.streetAddress,
                sellerNin = application.nin,
                sellerDob = application.dateOfBirth,
                sellerPhone = application.phoneNumber,
                sellerCarrier = application.carrier.name,
                sellerOwnerKey = ownerKey,
            )
        )
    }
}
