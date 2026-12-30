package com.example.data

import com.example.data.local.CartEntryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PostedProductEntity
import com.example.data.local.UgashopDao
import com.example.data.local.UserPrefsEntity
import com.example.model.AuthProvider
import com.example.model.Product
import com.example.model.RegisteredAccount
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AuthPrefsSnapshot(
    val registeredAccount: RegisteredAccount? = null,
    val isSignedIn: Boolean = false,
    val isGuest: Boolean = false,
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
                )
            }
        }

    val authPrefs: Flow<AuthPrefsSnapshot> = dao.observeUserPrefs()
        .map { prefs ->
            if (prefs == null) {
                AuthPrefsSnapshot()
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
                AuthPrefsSnapshot(
                    registeredAccount = account,
                    isSignedIn = prefs.isSignedIn,
                    isGuest = prefs.isGuest,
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
    ) {
        val account = authSnapshot?.registeredAccount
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
                isSignedIn = authSnapshot?.isSignedIn ?: false,
                isGuest = authSnapshot?.isGuest ?: false,
            )
        )
    }
}
