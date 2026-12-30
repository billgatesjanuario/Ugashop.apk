package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthPrefsSnapshot
import com.example.data.UgandaMockData
import com.example.data.UgashopRepository
import com.example.data.remote.ArrivalNotificationDoc
import com.example.data.remote.CloudListing
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.UserLikeDoc
import com.example.data.remote.UserOrderDoc
import com.example.data.remote.UserProfileDoc
import com.example.model.AuthProvider
import com.example.model.CartDisplayItem
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.MobileMoneyCarrier
import com.example.model.NotificationAlert
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.RegisteredAccount
import com.example.model.SellerApplication
import com.example.model.SellerVerificationStatus
import com.example.model.SortOption
import com.example.model.UserProfile
import com.example.util.FormatUtils
import com.example.util.LocationLookupResult
import com.example.util.NetworkConnectivityMonitor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isSessionActive: Boolean = false,
    val isGuest: Boolean = false,
    val firebaseUid: String? = null,
    val email: String = "",
    val registeredAccount: RegisteredAccount? = null,
    val authNotice: String? = null,
    val authError: String? = null,
)

data class UgashopUiState(
    val allProducts: List<Product> = UgandaMockData.initialProducts,
    val homeProducts: List<Product> = UgandaMockData.initialProducts,
    val searchResults: List<Product> = UgandaMockData.initialProducts,
    val offlineLikedProducts: List<Product> = emptyList(),
    val lowestPriceIds: Set<String> = emptySet(),
    val cartItems: List<CartDisplayItem> = emptyList(),
    val cartCount: Int = 0,
    val cartTotalUgx: Long = 0L,
    val favoriteIds: Set<String> = emptySet(),
    val userProfile: UserProfile = UserProfile(),
    val isOnline: Boolean = true,
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedShopName: String? = null,
    val selectedSort: SortOption = SortOption.PRICE_LOW_TO_HIGH,
    val verifiedOnlyFilter: Boolean = false,
    val areaChipFilter: String? = null,
    val isLocationDropdownOpen: Boolean = false,
    val isNotificationsOpen: Boolean = false,
    val usingCurrentLocationLabel: Boolean = false,
    val isLocating: Boolean = false,
    val detectedGpsLabel: String? = null,
    val locationError: String? = null,
    val sellerStatus: SellerVerificationStatus = SellerVerificationStatus.UNVERIFIED,
    val currentUserApplication: SellerApplication? = null,
    val adminApplications: List<SellerApplication> = emptyList(),
    val auth: AuthUiState = AuthUiState(),
    val chatThreads: List<ChatThread> = emptyList(),
    val activeChatId: String? = null,
    val orders: List<OrderRecord> = emptyList(),
    val notifications: List<NotificationAlert> = UgandaMockData.notifications,
    val unreadNotificationsCount: Int = 2,
    val arrivalBanner: NotificationAlert? = null,
    val requestedAccountTab: Int? = null,
)

class UgashopViewModel(
    private val currentUserId: String?,
    private val currentUserDisplayName: String?,
    private val currentUserEmail: String?,
    private val isGuestMode: Boolean,
    private val localAccount: RegisteredAccount? = null,
    private val localRepository: UgashopRepository,
    private val firestoreRepository: FirestoreRepository?,
    private val connectivityMonitor: NetworkConnectivityMonitor,
    private val resolveLocation: suspend () -> LocationLookupResult,
    private val searchPlace: suspend (String) -> LocationLookupResult.Success = { query ->
        val (lat, lng) = UgandaMockData.coordinatesForArea(query)
        LocationLookupResult.Success(
            areaName = query,
            city = query,
            district = query,
            street = null,
            coordinatesLabel = "",
            latitude = lat,
            longitude = lng,
        )
    },
    private val sendArrivalNotification: suspend (Product, String, String, Double) -> Boolean,
) : ViewModel() {

    private val isSignedInSession: Boolean
        get() = currentUserId != null || localAccount != null

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val selectedShopName = MutableStateFlow<String?>(null)
    private val selectedSort = MutableStateFlow(SortOption.PRICE_LOW_TO_HIGH)
    private val verifiedOnlyFilter = MutableStateFlow(false)
    private val areaChipFilter = MutableStateFlow<String?>(null)
    private val isLocationDropdownOpen = MutableStateFlow(false)
    private val isNotificationsOpen = MutableStateFlow(false)
    private val usingCurrentLocationLabel = MutableStateFlow(false)
    private val isLocating = MutableStateFlow(false)
    private val detectedGpsLabel = MutableStateFlow<String?>(null)
    private val locationError = MutableStateFlow<String?>(null)
    private val userCoordinates = MutableStateFlow(0.3136 to 32.5811)

    private val sellerStatus = MutableStateFlow(SellerVerificationStatus.UNVERIFIED)
    private val adminApplications = MutableStateFlow(initialMockSellerApplications())

    private val chatThreads = MutableStateFlow(initialMockChats())
    private val activeChatId = MutableStateFlow<String?>(null)
    private val localOrders = MutableStateFlow<List<OrderRecord>>(emptyList())
    private val localArrivalAlerts = MutableStateFlow<List<NotificationAlert>>(emptyList())
    private val arrivalBanner = MutableStateFlow<NotificationAlert?>(null)
    private val requestedAccountTab = MutableStateFlow<Int?>(null)

    private fun <T> Flow<T>.safeCloudCatch(label: String, fallback: T): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Cloud stream warning ($label)", rootError)
            emit(fallback)
        }

    // Auth-gated Firestore streams (ONLY attached when currentUserId != null)
    private val cloudListingsFlow: Flow<List<CloudListing>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeActiveListings()
                .safeCloudCatch("listings", emptyList())
        } else {
            flowOf(emptyList())
        }

    private val cloudProfileFlow: Flow<UserProfileDoc?> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeUserProfile(currentUserId)
                .safeCloudCatch("userProfile", null)
        } else {
            flowOf(null)
        }

    private val cloudLikesFlow: Flow<List<UserLikeDoc>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeUserLikes(currentUserId)
                .safeCloudCatch("likes", emptyList())
        } else {
            flowOf(emptyList())
        }

    private val cloudNotificationsFlow: Flow<List<ArrivalNotificationDoc>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeArrivalNotifications(currentUserId)
                .safeCloudCatch("notifications", emptyList())
        } else {
            flowOf(emptyList())
        }

    private val cloudOrdersFlow: Flow<List<UserOrderDoc>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeUserOrders(currentUserId)
                .safeCloudCatch("orders", emptyList())
        } else {
            flowOf(emptyList())
        }

    private data class FilterParams(
        val query: String,
        val category: String?,
        val shopName: String?,
        val sort: SortOption,
        val verifiedOnly: Boolean,
        val areaChip: String?,
    )

    private val filterParams = combine(
        searchQuery,
        selectedCategory,
        selectedShopName,
        selectedSort,
        verifiedOnlyFilter,
    ) { q, cat, shop, sort, verified ->
        FilterParams(q, cat, shop, sort, verified, null)
    }.combine(areaChipFilter) { params, areaChip ->
        params.copy(areaChip = areaChip)
    }

    private data class LocationUiFlags(
        val locOpen: Boolean,
        val notifOpen: Boolean,
        val gpsUsed: Boolean,
        val locating: Boolean,
        val gpsLabel: String?,
        val locError: String?,
        val coords: Pair<Double, Double>,
    )

    private val locationUiFlags = combine(
        combine(isLocationDropdownOpen, isNotificationsOpen, usingCurrentLocationLabel) { a, b, c ->
            Triple(a, b, c)
        },
        combine(isLocating, detectedGpsLabel, locationError) { d, e, f ->
            Triple(d, e, f)
        },
        userCoordinates,
    ) { (locOpen, notifOpen, gpsUsed), (locating, gpsLabel, locError), coords ->
        LocationUiFlags(locOpen, notifOpen, gpsUsed, locating, gpsLabel, locError, coords)
    }

    private data class CloudSnapshotBundle(
        val cloudListings: List<CloudListing>,
        val cloudProfile: UserProfileDoc?,
        val cloudLikes: List<UserLikeDoc>,
        val cloudNotifications: List<ArrivalNotificationDoc>,
        val cloudOrders: List<UserOrderDoc>,
    )

    private val cloudBundleFlow = combine(
        cloudListingsFlow,
        cloudProfileFlow,
        cloudLikesFlow,
        cloudNotificationsFlow,
        cloudOrdersFlow,
    ) { listings, profile, likes, notifs, orders ->
        CloudSnapshotBundle(listings, profile, likes, notifs, orders)
    }

    private data class LocalBundle(
        val products: List<Product>,
        val cartMap: Map<String, Int>,
        val favIds: Set<String>,
        val favProducts: List<Product>,
        val localProfile: UserProfile,
    )

    private val localBundleFlow = combine(
        localRepository.allProducts,
        localRepository.cartQuantities,
        localRepository.favoriteIds,
        localRepository.favoriteProducts,
        localRepository.userProfile,
    ) { products, cartMap, favIds, favProducts, profile ->
        LocalBundle(products, cartMap, favIds, favProducts, profile)
    }

    private data class SocialBundle(
        val status: SellerVerificationStatus,
        val apps: List<SellerApplication>,
        val chats: List<ChatThread>,
        val activeChatId: String?,
        val localOrders: List<OrderRecord>,
        val localAlerts: List<NotificationAlert>,
        val banner: NotificationAlert?,
        val requestedTab: Int?,
    )

    private val socialBundleFlow = combine(
        combine(sellerStatus, adminApplications, chatThreads) { s, a, c -> Triple(s, a, c) },
        combine(activeChatId, localOrders, localArrivalAlerts) { cId, ord, alerts -> Triple(cId, ord, alerts) },
        combine(arrivalBanner, requestedAccountTab) { b, t -> b to t },
    ) { (status, apps, chats), (cId, ord, alerts), (banner, tab) ->
        SocialBundle(status, apps, chats, cId, ord, alerts, banner, tab)
    }

    val uiState: StateFlow<UgashopUiState> = combine(
        localBundleFlow,
        cloudBundleFlow,
        filterParams,
        locationUiFlags,
        combine(connectivityMonitor.isOnline, socialBundleFlow) { online, social -> online to social },
    ) { local, cloud, params, uiFlags, (online, social) ->
        val effectiveProfile = when {
            cloud.cloudProfile != null -> cloud.cloudProfile.toUserProfile()
            currentUserDisplayName != null && local.localProfile.buyerName == "Januario Kato" ->
                local.localProfile.copy(buyerName = currentUserDisplayName)
            localAccount != null && localAccount.fullName.isNotBlank() && local.localProfile.buyerName == "Januario Kato" ->
                local.localProfile.copy(
                    buyerName = localAccount.fullName,
                    whatsappNumber = if (localAccount.phone.isNotBlank()) "+256 ${localAccount.phone}" else local.localProfile.whatsappNumber,
                )
            else -> local.localProfile
        }

        val (userLat, userLng) = uiFlags.coords
        val cloudConverted = cloud.cloudListings.map { it.toProduct(currentUserId) }
        val mergedRaw = if (cloudConverted.isNotEmpty()) {
            val cloudIds = cloudConverted.map { it.id }.toSet()
            cloudConverted + local.products.filterNot { it.id in cloudIds }
        } else {
            local.products
        }

        // Compute live distanceKm from user's active coordinates to each shop
        val products = mergedRaw.map { p ->
            val dKm = UgandaMockData.distanceKm(userLat, userLng, p.latitude, p.longitude)
            p.copy(distanceKm = dKm)
        }

        val lowestIds = products.groupBy { it.compareKey }
            .values
            .mapNotNull { group -> group.minByOrNull { it.priceUgx }?.id }
            .toSet()

        val allFavIds = local.favIds + cloud.cloudLikes.map { it.productId }
        val productById = products.associateBy { it.id }
        val likedFromCloud = cloud.cloudLikes.map { doc ->
            productById[doc.productId] ?: doc.toFallbackProduct()
        }
        val likedFromLocal = local.favProducts.map { fav ->
            productById[fav.id] ?: fav
        }
        val mergedLiked = (likedFromCloud + likedFromLocal + products.filter { it.id in allFavIds })
            .distinctBy { it.id }

        val activeLocation = effectiveProfile.selectedLocation
        val isSpecificLocation = activeLocation != "Kampala, Uganda"

        // OFFLINE RULE: If user is offline, nearby marketplace discovery returns empty
        // and only Liked items remain accessible!
        val homeSorted = if (!online) {
            emptyList()
        } else if (isSpecificLocation) {
            val matching = products.filter {
                it.locationArea.equals(activeLocation, ignoreCase = true) ||
                    it.city.equals(activeLocation, ignoreCase = true)
            }.sortedBy { it.priceUgx }
            val others = products.filterNot {
                it.locationArea.equals(activeLocation, ignoreCase = true) ||
                    it.city.equals(activeLocation, ignoreCase = true)
            }.sortedBy { it.priceUgx }
            matching + others
        } else {
            val userPosted = products.filter { it.isUserPosted }
            val seeded = products.filterNot { it.isUserPosted }
            userPosted + seeded
        }

        val sortedResults = if (!online) {
            emptyList()
        } else {
            val queryTrimmed = params.query.trim().lowercase()
            val effectiveArea = params.areaChip ?: if (isSpecificLocation) activeLocation else null

            var filtered = products.filter { product ->
                val matchesQuery = if (queryTrimmed.isEmpty()) {
                    true
                } else {
                    product.name.lowercase().contains(queryTrimmed) ||
                        product.category.lowercase().contains(queryTrimmed) ||
                        product.shopName.lowercase().contains(queryTrimmed) ||
                        product.locationArea.lowercase().contains(queryTrimmed) ||
                        product.city.lowercase().contains(queryTrimmed) ||
                        product.description.lowercase().contains(queryTrimmed)
                }
                val matchesCategory = params.category == null ||
                    product.category.equals(params.category, ignoreCase = true)
                val matchesShop = params.shopName == null ||
                    product.shopName.equals(params.shopName, ignoreCase = true)
                val matchesVerified = if (params.verifiedOnly || params.sort == SortOption.VERIFIED_SHOPS) {
                    product.isVerifiedShop
                } else {
                    true
                }
                matchesQuery && matchesCategory && matchesShop && matchesVerified
            }

            if (params.areaChip != null) {
                filtered = filtered.filter {
                    it.locationArea.equals(params.areaChip, ignoreCase = true) ||
                        it.city.equals(params.areaChip, ignoreCase = true)
                }
            }

            when (params.sort) {
                SortOption.PRICE_LOW_TO_HIGH -> {
                    if (effectiveArea != null && params.areaChip == null) {
                        val inArea = filtered.filter {
                            it.locationArea.equals(effectiveArea, ignoreCase = true) ||
                                it.city.equals(effectiveArea, ignoreCase = true)
                        }.sortedBy { it.priceUgx }
                        val rest = filtered.filterNot {
                            it.locationArea.equals(effectiveArea, ignoreCase = true) ||
                                it.city.equals(effectiveArea, ignoreCase = true)
                        }.sortedBy { it.priceUgx }
                        inArea + rest
                    } else {
                        filtered.sortedBy { it.priceUgx }
                    }
                }
                SortOption.NEAREST -> filtered.sortedBy { it.distanceKm }
                SortOption.NEWEST -> filtered.sortedByDescending { it.createdAtMillis }
                SortOption.VERIFIED_SHOPS -> filtered.sortedWith(
                    compareByDescending<Product> { it.isVerifiedShop }.thenBy { it.priceUgx }
                )
            }
        }

        val cartList = local.cartMap.mapNotNull { (id, qty) ->
            productById[id]?.let { CartDisplayItem(it, qty) }
        }
        val totalCount = cartList.sumOf { it.quantity }
        val totalPrice = cartList.sumOf { it.product.priceUgx * it.quantity }

        val cloudAlerts = cloud.cloudNotifications.map { it.toNotificationAlert() }
        val combinedAlerts = (cloudAlerts + social.localAlerts + UgandaMockData.notifications)
            .distinctBy { it.id }

        val combinedOrders = (cloud.cloudOrders.map { it.toOrderRecord() } + social.localOrders)
            .distinctBy { it.id }

        val userApp = social.apps.firstOrNull { it.isCurrentUser }

        val resolvedAccount = when {
            currentUserId != null -> RegisteredAccount(
                fullName = effectiveProfile.buyerName,
                phone = effectiveProfile.whatsappNumber.filter { it.isDigit() }.takeLast(9),
                email = currentUserEmail ?: "",
                provider = AuthProvider.GOOGLE,
            )
            localAccount != null -> localAccount
            else -> null
        }

        val authUi = AuthUiState(
            isSessionActive = true,
            isGuest = isGuestMode,
            firebaseUid = currentUserId,
            email = currentUserEmail ?: resolvedAccount?.email ?: "",
            registeredAccount = resolvedAccount,
        )

        UgashopUiState(
            allProducts = products,
            homeProducts = homeSorted,
            searchResults = sortedResults,
            offlineLikedProducts = mergedLiked,
            lowestPriceIds = lowestIds,
            cartItems = cartList,
            cartCount = totalCount,
            cartTotalUgx = totalPrice,
            favoriteIds = allFavIds,
            userProfile = effectiveProfile,
            isOnline = online,
            searchQuery = params.query,
            selectedCategory = params.category,
            selectedShopName = params.shopName,
            selectedSort = params.sort,
            verifiedOnlyFilter = params.verifiedOnly,
            areaChipFilter = params.areaChip,
            isLocationDropdownOpen = uiFlags.locOpen,
            isNotificationsOpen = uiFlags.notifOpen,
            usingCurrentLocationLabel = uiFlags.gpsUsed,
            isLocating = uiFlags.locating,
            detectedGpsLabel = uiFlags.gpsLabel,
            locationError = uiFlags.locError,
            sellerStatus = social.status,
            currentUserApplication = userApp,
            adminApplications = social.apps,
            auth = authUi,
            chatThreads = social.chats,
            activeChatId = social.activeChatId,
            orders = combinedOrders,
            notifications = combinedAlerts,
            unreadNotificationsCount = combinedAlerts.count { it.isUnread },
            arrivalBanner = social.banner,
            requestedAccountTab = social.requestedTab,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UgashopUiState(
            isOnline = connectivityMonitor.isOnline.value,
            adminApplications = initialMockSellerApplications(),
            chatThreads = initialMockChats(),
            auth = AuthUiState(
                isSessionActive = true,
                isGuest = isGuestMode,
                firebaseUid = currentUserId,
                email = currentUserEmail ?: "",
            ),
        ),
    )

    init {
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                if (connectivityMonitor.checkCurrentConnectivity()) {
                    firestoreRepository.seedInitialCatalogIfEmpty(UgandaMockData.initialProducts)
                }
            }
            // Mirror cloud likes into Room so offline liked items always stay up to date
            viewModelScope.launch {
                cloudLikesFlow.collect { cloudLikes ->
                    if (cloudLikes.isNotEmpty()) {
                        localRepository.syncFavoritesFromCloud(cloudLikes.map { it.toFallbackProduct() })
                    }
                }
            }
        }
    }

    fun requestAccountTab(tabIndex: Int?) {
        requestedAccountTab.value = tabIndex
    }

    fun dismissArrivalBanner() {
        arrivalBanner.value = null
    }

    fun markNotificationRead(notificationId: String) {
        localArrivalAlerts.value = localArrivalAlerts.value.map {
            if (it.id == notificationId) it.copy(isUnread = false) else it
        }
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                firestoreRepository.markNotificationRead(notificationId)
            }
        }
    }

    // --- Chat ---
    fun openChatForProduct(product: Product): String {
        val existing = chatThreads.value.firstOrNull {
            it.shopName.equals(product.shopName, ignoreCase = true)
        }
        if (existing != null) {
            activeChatId.value = existing.id
            return existing.id
        }
        val newThread = ChatThread(
            id = "chat_${System.currentTimeMillis()}",
            shopName = product.shopName,
            locationArea = "${product.locationArea}, ${product.city}",
            isVerified = product.isVerifiedShop,
            productName = product.name,
            productPriceUgx = product.priceUgx,
            whatsappNumber = product.whatsappNumber,
            messages = listOf(
                ChatMessage(
                    id = "m_init",
                    text = "Webale kujja ku ${product.shopName}! Interested in ${product.name} (${FormatUtils.formatUgx(product.priceUgx)})?",
                    isFromMe = false,
                    timeLabel = "Now",
                )
            ),
        )
        chatThreads.value = listOf(newThread) + chatThreads.value
        activeChatId.value = newThread.id
        return newThread.id
    }

    fun selectChatThread(threadId: String?) {
        activeChatId.value = threadId
    }

    fun sendChatMessage(threadId: String, messageText: String) {
        val trimmed = messageText.trim()
        if (trimmed.isEmpty()) return
        val myMsg = ChatMessage(
            id = "m_${System.currentTimeMillis()}",
            text = trimmed,
            isFromMe = true,
            timeLabel = "Now",
        )
        chatThreads.value = chatThreads.value.map { thread ->
            if (thread.id == threadId) thread.copy(messages = thread.messages + myMsg) else thread
        }
        viewModelScope.launch {
            delay(700L)
            val target = chatThreads.value.firstOrNull { it.id == threadId } ?: return@launch
            val reply = ChatMessage(
                id = "m_rep_${System.currentTimeMillis()}",
                text = "Yes, it's in stock at ${target.locationArea}! Ready for same-day boda delivery or pickup.",
                isFromMe = false,
                timeLabel = "Just now",
            )
            chatThreads.value = chatThreads.value.map { thread ->
                if (thread.id == threadId) thread.copy(messages = thread.messages + reply) else thread
            }
        }
    }

    // --- Cart & Orders ---
    fun placeOrder(paymentMethod: PaymentMethod, deliveryFeeUgx: Long): OrderRecord? {
        val items = uiState.value.cartItems
        if (items.isEmpty()) return null
        val summary = items.joinToString(", ") { "${it.quantity}x ${it.product.name}" }
        val total = uiState.value.cartTotalUgx + deliveryFeeUgx
        val order = OrderRecord(
            id = "UGA-${(1000..9999).random()}",
            itemsSummary = summary,
            totalUgx = total,
            paymentMethod = paymentMethod,
            status = "Confirmed • Preparing Boda",
            dateLabel = "Today",
        )
        localOrders.value = listOf(order) + localOrders.value
        val deliveryCity = uiState.value.userProfile.currentCity
        if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
            viewModelScope.launch {
                firestoreRepository.saveOrder(order, deliveryCity)
            }
        }
        clearCart()
        return order
    }

    // --- Search, Location & Travel Arrival Matching ---
    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun startSearch(query: String = searchQuery.value, category: String? = null, shopName: String? = null) {
        searchQuery.value = query
        selectedCategory.value = category
        selectedShopName.value = shopName
        selectedSort.value = SortOption.PRICE_LOW_TO_HIGH
        areaChipFilter.value = null
    }

    fun selectCategory(category: String?) {
        selectedCategory.value = category
        selectedShopName.value = null
        searchQuery.value = ""
        selectedSort.value = SortOption.PRICE_LOW_TO_HIGH
    }

    fun selectShop(shopName: String) {
        selectedShopName.value = shopName
        selectedCategory.value = null
        searchQuery.value = ""
        selectedSort.value = SortOption.PRICE_LOW_TO_HIGH
    }

    fun selectSort(sort: SortOption) {
        selectedSort.value = sort
        verifiedOnlyFilter.value = sort == SortOption.VERIFIED_SHOPS
    }

    fun toggleAreaChip(area: String?) {
        areaChipFilter.value = if (areaChipFilter.value == area) null else area
    }

    fun setLocationDropdownOpen(open: Boolean) {
        isLocationDropdownOpen.value = open
        if (!open) {
            locationError.value = null
        }
    }

    fun setNotificationsOpen(open: Boolean) {
        isNotificationsOpen.value = open
    }

    fun selectLocation(
        areaName: String,
        isGps: Boolean = false,
        gpsLabel: String? = null,
        gpsLat: Double? = null,
        gpsLng: Double? = null,
        gpsCity: String? = null,
    ) {
        val current = uiState.value.userProfile
        val previousCity = current.currentCity.ifBlank { "Kampala" }
        val resolvedCity = gpsCity?.takeIf { it.isNotBlank() }
            ?: UgandaMockData.locations.firstOrNull { it.name.equals(areaName, ignoreCase = true) }?.city
            ?: areaName

        val (lat, lng) = if (gpsLat != null && gpsLng != null) {
            gpsLat to gpsLng
        } else {
            UgandaMockData.coordinatesForArea(areaName)
        }
        userCoordinates.value = lat to lng

        usingCurrentLocationLabel.value = isGps
        detectedGpsLabel.value = gpsLabel
        locationError.value = null
        isLocationDropdownOpen.value = false
        areaChipFilter.value = null

        viewModelScope.launch {
            val updated = current.copy(
                selectedLocation = areaName,
                currentCity = resolvedCity,
            )
            localRepository.saveUserProfile(
                profile = updated,
                authSnapshot = AuthPrefsSnapshot(
                    registeredAccount = uiState.value.auth.registeredAccount ?: localAccount,
                    isSignedIn = isSignedInSession,
                    isGuest = isGuestMode,
                ),
            )
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.upsertUserProfile(updated)
            }

            if (!previousCity.equals(resolvedCity, ignoreCase = true)) {
                triggerArrivalLikedDealMatch(
                    originCity = previousCity,
                    arrivedCity = resolvedCity,
                    lat = lat,
                    lng = lng,
                )
            }
        }
    }

    fun searchAndSelectLocation(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || isLocating.value) return
        isLocating.value = true
        locationError.value = null
        viewModelScope.launch {
            val result = runCatching { searchPlace(trimmed) }.getOrElse {
                val (lat, lng) = UgandaMockData.coordinatesForArea(trimmed)
                LocationLookupResult.Success(
                    areaName = trimmed,
                    city = trimmed,
                    district = trimmed,
                    street = null,
                    coordinatesLabel = "",
                    latitude = lat,
                    longitude = lng,
                )
            }
            isLocating.value = false
            selectLocation(
                areaName = result.areaName,
                isGps = false,
                gpsLabel = result.coordinatesLabel.ifBlank { null },
                gpsLat = result.latitude,
                gpsLng = result.longitude,
                gpsCity = result.city,
            )
        }
    }

    /**
     * Evaluates liked items when user moves from [originCity] (e.g. Rubirizi) to [arrivedCity] (e.g. Kampala).
     * Strictly skipped when offline per user's offline rule.
     */
    fun triggerArrivalLikedDealMatch(
        originCity: String,
        arrivedCity: String,
        lat: Double,
        lng: Double,
        forceEvenIfSameCity: Boolean = false,
    ) {
        if (!connectivityMonitor.checkCurrentConnectivity()) {
            arrivalBanner.value = null
            return
        }
        val state = uiState.value
        if (!state.userProfile.notificationsEnabled) return
        val liked = state.offlineLikedProducts
        if (liked.isEmpty()) return
        if (!forceEvenIfSameCity && originCity.equals(arrivedCity, ignoreCase = true)) return

        viewModelScope.launch {
            // Query cloud listings in the arrived city first
            val cloudInCity = if (currentUserId != null && firestoreRepository != null) {
                firestoreRepository.queryActiveListingsInCity(arrivedCity)
                    .getOrNull()
                    ?.map { it.toProduct(currentUserId) }
                    ?: emptyList()
            } else {
                emptyList()
            }

            val candidatePool = if (cloudInCity.isNotEmpty()) {
                cloudInCity
            } else {
                state.allProducts.filter { it.city.equals(arrivedCity, ignoreCase = true) }
            }

            val likedCompareKeys = liked.map { it.compareKey.lowercase() }.toSet()
            val likedCategories = liked.map { it.category.lowercase() }.toSet()

            val exactMatches = candidatePool.filter { item ->
                item.compareKey.lowercase() in likedCompareKeys
            }
            val categoryMatches = candidatePool.filter { item ->
                item.compareKey.lowercase() !in likedCompareKeys &&
                    item.category.lowercase() in likedCategories
            }

            val rankedMatches = (exactMatches + categoryMatches)
                .map { item ->
                    val dist = UgandaMockData.distanceKm(lat, lng, item.latitude, item.longitude)
                    item.copy(distanceKm = dist)
                }
                .sortedWith(compareBy<Product> { it.distanceKm }.thenBy { it.priceUgx })
                .take(3)

            if (rankedMatches.isEmpty()) return@launch

            val primary = rankedMatches.first()
            val distanceLabel = String.format("%.1f km", primary.distanceKm)
            val title = "Arrived in $arrivedCity • Liked item near you!"
            val body = "${primary.name} (${FormatUtils.formatUgx(primary.priceUgx)}) is at ${primary.shopName} in ${primary.locationArea} — $distanceLabel away."

            val alert = NotificationAlert(
                id = "arrival_${System.currentTimeMillis()}",
                title = title,
                message = body,
                timeAgo = "Just now",
                isUnread = true,
                originCity = originCity,
                arrivedCity = arrivedCity,
                nearbyArea = primary.locationArea,
                matchedProductId = primary.id,
                distanceKm = primary.distanceKm,
                imageUrl = primary.imageUrls.firstOrNull(),
            )
            localArrivalAlerts.value = listOf(alert) + localArrivalAlerts.value
            arrivalBanner.value = alert

            if (currentUserId != null && firestoreRepository != null) {
                rankedMatches.forEach { matched ->
                    val matchDist = String.format("%.1f km", matched.distanceKm)
                    val matchBody = "${matched.name} (${FormatUtils.formatUgx(matched.priceUgx)}) is at ${matched.shopName} in ${matched.locationArea} — $matchDist away."
                    firestoreRepository.saveArrivalNotification(
                        title = "Arrived in $arrivedCity • ${matched.locationArea} ($matchDist)",
                        body = matchBody,
                        originCity = originCity,
                        arrivedCity = arrivedCity,
                        nearbyArea = matched.locationArea,
                        matchedProductId = matched.id,
                        matchedCategory = matched.category,
                        distanceKm = matched.distanceKm,
                        imageUrl = matched.imageUrls.firstOrNull() ?: "",
                    )
                }
            }

            // Fire Android system notification with item image (or words-only fallback if image fails)
            sendArrivalNotification(primary, originCity, arrivedCity, primary.distanceKm)
        }
    }

    fun simulateRubiriziToKampalaTrip() {
        viewModelScope.launch {
            if (!connectivityMonitor.checkCurrentConnectivity()) {
                locationError.value = "You are offline — connect to internet to receive nearby Kampala deals."
                return@launch
            }
            val currentFavs = uiState.value.offlineLikedProducts
            if (currentFavs.isEmpty()) {
                // Auto-like the Rubirizi Galaxy A15 so the user immediately sees the full Rubirizi -> Kampala match!
                val rubiriziSample = uiState.value.allProducts.firstOrNull { it.id == "p_samsung_rubirizi" }
                    ?: UgandaMockData.initialProducts.first { it.city == "Rubirizi" }
                localRepository.toggleFavorite(rubiriziSample, currentlyFavorite = false)
                if (currentUserId != null && firestoreRepository != null) {
                    firestoreRepository.toggleLike(rubiriziSample, currentlyLiked = false)
                }
            }
            val (kampalaLat, kampalaLng) = UgandaMockData.coordinatesForArea("Kampala, Uganda")
            userCoordinates.value = kampalaLat to kampalaLng
            val updated = uiState.value.userProfile.copy(
                selectedLocation = "Kampala, Uganda",
                currentCity = "Kampala",
            )
            localRepository.saveUserProfile(
                profile = updated,
                authSnapshot = AuthPrefsSnapshot(
                    registeredAccount = uiState.value.auth.registeredAccount ?: localAccount,
                    isSignedIn = isSignedInSession,
                    isGuest = isGuestMode,
                ),
            )
            if (currentUserId != null && firestoreRepository != null) {
                firestoreRepository.upsertUserProfile(updated)
            }
            triggerArrivalLikedDealMatch(
                originCity = "Rubirizi",
                arrivedCity = "Kampala",
                lat = kampalaLat,
                lng = kampalaLng,
                forceEvenIfSameCity = true,
            )
        }
    }

    fun reportLocationPermissionDenied() {
        isLocating.value = false
        locationError.value = "Location permission was denied. Allow location access in Settings or pick an area above."
    }

    fun clearLocationError() {
        locationError.value = null
    }

    fun resolveDeviceLocation(onResult: (LocationLookupResult) -> Unit = {}) {
        if (isLocating.value) return
        isLocating.value = true
        locationError.value = null
        viewModelScope.launch {
            val result = resolveLocation()
            isLocating.value = false
            when (result) {
                is LocationLookupResult.Success -> {
                    selectLocation(
                        areaName = result.areaName,
                        isGps = true,
                        gpsLabel = result.coordinatesLabel,
                        gpsLat = result.latitude,
                        gpsLng = result.longitude,
                        gpsCity = result.city,
                    )
                }
                LocationLookupResult.PermissionMissing -> {
                    locationError.value = "Location permission is required to detect where you are."
                }
                LocationLookupResult.LocationServicesDisabled -> {
                    locationError.value = "Device Location (GPS) is turned off. Turn it on in Settings or pick an area above."
                }
                is LocationLookupResult.Unavailable -> {
                    locationError.value = result.reason
                }
            }
            onResult(result)
        }
    }

    fun toggleFavorite(productId: String) {
        val product = findProductById(productId) ?: return
        val currentlyFav = uiState.value.favoriteIds.contains(productId)
        viewModelScope.launch {
            localRepository.toggleFavorite(product, currentlyFav)
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.toggleLike(product, currentlyFav)
            }
        }
    }

    fun addToCart(productId: String) {
        val currentQty = uiState.value.cartItems.firstOrNull { it.product.id == productId }?.quantity ?: 0
        viewModelScope.launch {
            localRepository.setCartQuantity(productId, currentQty + 1)
        }
    }

    fun updateCartQuantity(productId: String, newQty: Int) {
        viewModelScope.launch {
            localRepository.setCartQuantity(productId, newQty)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            localRepository.clearCart()
        }
    }

    fun postNewItem(
        name: String,
        category: String,
        priceUgx: Long,
        condition: String,
        description: String,
        shopName: String,
        whatsappNumber: String,
        locationArea: String,
        imageUrls: List<String>,
        freeDelivery: Boolean,
    ) {
        if (sellerStatus.value != SellerVerificationStatus.APPROVED) return

        val locObj = UgandaMockData.locations.firstOrNull { it.name == locationArea }
        val city = locObj?.city ?: "Kampala"
        val (lat, lng) = UgandaMockData.coordinatesForArea(locationArea)
        val cleanPhone = FormatUtils.normalizeUgandanPhone(whatsappNumber)
        val fallbackImage = UgandaMockData.initialProducts
            .firstOrNull { it.category == category }?.imageUrls?.firstOrNull()
            ?: UgandaMockData.samplePhotoChoices.first().second

        val resolvedImages = if (imageUrls.isNotEmpty()) imageUrls else listOf(fallbackImage)
        val compareKey = name.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(36)
            .ifEmpty { "custom-item-${System.currentTimeMillis()}" }

        val newProduct = Product(
            id = "user_${System.currentTimeMillis()}",
            name = name.trim(),
            compareKey = compareKey,
            category = category,
            priceUgx = priceUgx,
            oldPriceUgx = (priceUgx * 1.15).toLong(),
            condition = condition,
            description = description.trim(),
            shopName = shopName.trim(),
            isVerifiedShop = true,
            shopSalesCount = 1,
            locationArea = locationArea,
            city = city,
            distanceKm = 0.9,
            rating = 5.0,
            whatsappNumber = cleanPhone,
            imageUrls = resolvedImages,
            freeDelivery = freeDelivery,
            createdAtMillis = System.currentTimeMillis(),
            isUserPosted = true,
            latitude = lat,
            longitude = lng,
        )

        viewModelScope.launch {
            localRepository.addPostedProduct(newProduct)
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.addListing(newProduct)
            }
            val current = uiState.value.userProfile
            val updatedProfile = current.copy(
                shopName = shopName.trim(),
                whatsappNumber = whatsappNumber.trim(),
            )
            localRepository.saveUserProfile(
                profile = updatedProfile,
                authSnapshot = AuthPrefsSnapshot(
                    registeredAccount = uiState.value.auth.registeredAccount ?: localAccount,
                    isSignedIn = isSignedInSession,
                    isGuest = isGuestMode,
                ),
            )
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.upsertUserProfile(updatedProfile)
            }
        }
    }

    fun deletePostedItem(productId: String) {
        viewModelScope.launch {
            localRepository.deletePostedProduct(productId)
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.deleteListing(productId)
            }
        }
    }

    fun updateUserProfile(buyerName: String, shopName: String, whatsappNumber: String, notificationsEnabled: Boolean) {
        viewModelScope.launch {
            val current = uiState.value.userProfile
            val updated = current.copy(
                buyerName = buyerName.trim().ifEmpty { current.buyerName },
                shopName = shopName.trim().ifEmpty { current.shopName },
                whatsappNumber = whatsappNumber.trim().ifEmpty { current.whatsappNumber },
                notificationsEnabled = notificationsEnabled,
            )
            localRepository.saveUserProfile(
                profile = updated,
                authSnapshot = AuthPrefsSnapshot(
                    registeredAccount = uiState.value.auth.registeredAccount ?: localAccount,
                    isSignedIn = isSignedInSession,
                    isGuest = isGuestMode,
                ),
            )
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.upsertUserProfile(updated)
            }
        }
    }

    fun submitSellerApplication(application: SellerApplication) {
        val cleanApp = application.copy(
            id = "app_user_current",
            status = SellerVerificationStatus.PENDING_REVIEW,
            submittedAtLabel = "Just now",
            isCurrentUser = true,
        )
        val withoutOldUser = adminApplications.value.filterNot { it.isCurrentUser }
        adminApplications.value = listOf(cleanApp) + withoutOldUser
        sellerStatus.value = SellerVerificationStatus.PENDING_REVIEW

        viewModelScope.launch {
            val current = uiState.value.userProfile
            val updated = current.copy(
                buyerName = cleanApp.nationalIdFullName,
                shopName = cleanApp.shopName,
                whatsappNumber = "+256 ${cleanApp.phoneNumber}",
            )
            localRepository.saveUserProfile(
                profile = updated,
                authSnapshot = AuthPrefsSnapshot(
                    registeredAccount = uiState.value.auth.registeredAccount ?: localAccount,
                    isSignedIn = isSignedInSession,
                    isGuest = isGuestMode,
                ),
            )
            if (currentUserId != null && firestoreRepository != null && connectivityMonitor.checkCurrentConnectivity()) {
                firestoreRepository.upsertUserProfile(updated)
            }
        }
    }

    fun approveSellerApplication(applicationId: String) {
        adminApplications.value = adminApplications.value.map { app ->
            if (app.id == applicationId) {
                if (app.isCurrentUser) sellerStatus.value = SellerVerificationStatus.APPROVED
                app.copy(status = SellerVerificationStatus.APPROVED)
            } else app
        }
    }

    fun rejectSellerApplication(applicationId: String) {
        adminApplications.value = adminApplications.value.map { app ->
            if (app.id == applicationId) {
                if (app.isCurrentUser) sellerStatus.value = SellerVerificationStatus.REJECTED
                app.copy(status = SellerVerificationStatus.REJECTED)
            } else app
        }
    }

    fun resetVerificationForResubmit() {
        sellerStatus.value = SellerVerificationStatus.UNVERIFIED
    }

    fun findProductById(productId: String): Product? {
        return uiState.value.allProducts.firstOrNull { it.id == productId }
            ?: uiState.value.offlineLikedProducts.firstOrNull { it.id == productId }
    }

    fun getSimilarProducts(product: Product): List<Product> {
        if (!uiState.value.isOnline) return emptyList()
        val all = uiState.value.allProducts
        val sameKey = all.filter { it.id != product.id && it.compareKey == product.compareKey }
            .sortedBy { it.priceUgx }
        val sameCat = all.filter {
            it.id != product.id && it.compareKey != product.compareKey && it.category == product.category
        }.sortedBy { it.priceUgx }
        return (sameKey + sameCat).take(6)
    }

    companion object {
        private const val TAG = "UgashopVM"

        private fun initialMockSellerApplications(): List<SellerApplication> = listOf(
            SellerApplication(
                id = "app_mock_1",
                shopName = "Namirembe Digital Hub",
                district = "Kampala",
                town = "Namirembe",
                streetAddress = "Mengo Plaza, Shop 14",
                gpsPinLabel = "0.3121° N, 32.5612° E",
                shopFrontPhotoUri = "sample_shop",
                idFrontPhotoUri = "sample_id_front",
                idBackPhotoUri = "sample_id_back",
                nationalIdFullName = "MUGISHA BRIAN",
                nin = "CM92015108452K",
                dateOfBirth = "14/05/1992",
                carrier = MobileMoneyCarrier.MTN,
                phoneNumber = "772345678",
                mobileMoneyName = "Mugisha Brian",
                selfiePhotoUri = "sample_selfie",
                status = SellerVerificationStatus.PENDING_REVIEW,
                submittedAtLabel = "25m ago",
            ),
            SellerApplication(
                id = "app_mock_2",
                shopName = "Owino Smart Styles",
                district = "Kampala",
                town = "Owino",
                streetAddress = "St. Balikuddembe Stall B22",
                gpsPinLabel = "0.3088° N, 32.5738° E",
                shopFrontPhotoUri = "sample_shop",
                idFrontPhotoUri = "sample_id_front",
                idBackPhotoUri = "sample_id_back",
                nationalIdFullName = "NAMUKASA GRACE",
                nin = "CF94088102311A",
                dateOfBirth = "03/11/1994",
                carrier = MobileMoneyCarrier.AIRTEL,
                phoneNumber = "752998811",
                mobileMoneyName = "Namukasa Grace",
                selfiePhotoUri = "sample_selfie",
                status = SellerVerificationStatus.PENDING_REVIEW,
                submittedAtLabel = "2h ago",
            ),
            SellerApplication(
                id = "app_mock_3",
                shopName = "TechHub UG",
                district = "Kampala",
                town = "Kikuubo",
                streetAddress = "Nabugabo House, Rm 12",
                gpsPinLabel = "0.3133° N, 32.5815° E",
                shopFrontPhotoUri = "sample_shop",
                idFrontPhotoUri = "sample_id_front",
                idBackPhotoUri = "sample_id_back",
                nationalIdFullName = "SSEKITO ALEX",
                nin = "CM89044100921E",
                dateOfBirth = "22/08/1989",
                carrier = MobileMoneyCarrier.MTN,
                phoneNumber = "772410885",
                mobileMoneyName = "Ssekito Alex",
                selfiePhotoUri = "sample_selfie",
                status = SellerVerificationStatus.APPROVED,
                submittedAtLabel = "2d ago",
            ),
        )

        private fun initialMockChats(): List<ChatThread> = listOf(
            ChatThread(
                id = "chat_1",
                shopName = "TechHub UG",
                locationArea = "Kikuubo, Kampala",
                isVerified = true,
                productName = "Samsung Galaxy A15 5G (128GB)",
                productPriceUgx = 520_000,
                whatsappNumber = "256772410885",
                messages = listOf(
                    ChatMessage("c1m1", "Hello! Is the Samsung Galaxy A15 still UGX 520,000?", true, "10:15 AM"),
                    ChatMessage("c1m2", "Yes! Brand new sealed box at Nabugabo House Rm 12, Kikuubo.", false, "10:16 AM"),
                ),
            ),
            ChatThread(
                id = "chat_2",
                shopName = "Kampala Kicks",
                locationArea = "Owino, Kampala",
                isVerified = true,
                productName = "Nike Air Force 1 Low White",
                productPriceUgx = 95_000,
                whatsappNumber = "256789112450",
                messages = listOf(
                    ChatMessage("c2m1", "Do you have size 42 in Triple White?", true, "Yesterday"),
                    ChatMessage("c2m2", "Yes size 42 is ready! We can send via boda.", false, "Yesterday"),
                ),
            ),
        )
    }
}
