package com.example.ui

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.AuthPrefsSnapshot
import com.example.data.UgashopRepository
import com.example.data.local.UgashopDatabase
import com.example.data.remote.FirestoreRepository
import com.example.model.AuthProvider
import com.example.model.NotificationAlert
import com.example.model.RegisteredAccount
import com.example.model.SellerVerificationStatus
import com.example.model.UserProfile
import com.example.ui.components.BottomTab
import com.example.ui.components.LocationDropdownOverlay
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.UgashopBottomNavBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PostItemScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.screens.SellerVerificationGateScreen
import com.example.ui.screens.SellerVerificationScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.UgashopCreamBg
import com.example.util.DeviceLocationHelper
import com.example.util.GoogleAuthHelper
import com.example.util.LocationDealNotifier
import com.example.util.LocationLookupResult
import com.example.util.NetworkConnectivityMonitor
import com.example.util.authStateFlow
import com.example.viewmodel.UgashopViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

object UgashopRoutes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val SEARCH = "search"
    const val DETAILS = "details/{productId}"
    const val SELL = "sell"
    const val CART = "cart"
    const val CHAT = "chat"
    const val ACCOUNT = "account"
    const val SELLER_VERIFICATION = "seller_verification"

    fun details(productId: String): String = "details/${Uri.encode(productId)}"
}

@Composable
fun UgashopApp(
    notificationProductId: String? = null,
    onConsumeNotificationProduct: () -> Unit = {},
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isFirebaseReady = remember(context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            runCatching { FirebaseApp.initializeApp(context) }
        }
        FirebaseApp.getApps(context).isNotEmpty()
    }
    val authFlow = remember(isFirebaseReady) {
        if (isFirebaseReady) {
            runCatching { Firebase.auth.authStateFlow().catch { emit(null) } }
                .getOrElse { flowOf(null) }
        } else {
            flowOf(null)
        }
    }
    val currentUser by authFlow.collectAsStateWithLifecycle(
        initialValue = if (isFirebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null,
    )

    val appContext = context.applicationContext
    val localRepository = remember(appContext) {
        UgashopRepository(UgashopDatabase.getInstance(appContext).ugashopDao())
    }
    val authPrefs by localRepository.authPrefs.collectAsStateWithLifecycle(initialValue = AuthPrefsSnapshot())
    val storedProfile by localRepository.userProfile.collectAsStateWithLifecycle(initialValue = UserProfile())

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var isGuestSession by rememberSaveable { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }
    var authNotice by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (showSplash) {
            GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = coroutineScope,
                onAuthSuccess = { user ->
                    if (user != null) {
                        isGuestSession = false
                        authNotice = null
                    }
                },
                onUnauthenticated = {},
            )
            delay(2500L)
            showSplash = false
        }
    }

    LaunchedEffect(currentUser, authPrefs.isLoaded, isLoggingOut) {
        if (currentUser != null && authPrefs.isLoaded && !isLoggingOut) {
            isGuestSession = false
            authNotice = null
            val googleEmail = currentUser?.email.orEmpty()
            val googleName = currentUser?.displayName.orEmpty().ifBlank { storedProfile.buyerName }
            val currentSaved = authPrefs.registeredAccount
            if (!authPrefs.isSignedIn || currentSaved?.provider != AuthProvider.GOOGLE || !currentSaved.email.equals(googleEmail, ignoreCase = true)) {
                val googleAccount = RegisteredAccount(
                    fullName = googleName,
                    phone = currentSaved?.phone.orEmpty(),
                    email = googleEmail,
                    password = "",
                    provider = AuthProvider.GOOGLE,
                )
                localRepository.saveUserProfile(
                    profile = storedProfile.copy(buyerName = googleName),
                    authSnapshot = AuthPrefsSnapshot(
                        registeredAccount = googleAccount,
                        isSignedIn = true,
                        isGuest = false,
                    ),
                )
            }
        }
    }

    val isReady = !showSplash && authPrefs.isLoaded
    val isLocalSignedIn = authPrefs.isLoaded && authPrefs.isSignedIn && authPrefs.registeredAccount != null
    val isSessionActive = currentUser != null || isLocalSignedIn || isGuestSession

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize(),
        ) {
            AnimatedVisibility(
                visible = isReady && !isSessionActive,
                enter = fadeIn(animationSpec = tween(durationMillis = 400)),
                exit = fadeOut(animationSpec = tween(durationMillis = 300)),
            ) {
                AuthScreen(
                    authNotice = authNotice,
                    savedAccount = authPrefs.registeredAccount,
                    onAuthSuccess = { user ->
                        if (user != null) {
                            isGuestSession = false
                            authNotice = null
                        }
                    },
                    onLocalSignUp = { fullName, phone, password ->
                        val account = RegisteredAccount(
                            fullName = fullName,
                            phone = phone,
                            email = "",
                            password = password,
                            provider = AuthProvider.PHONE,
                        )
                        val newOwnerKey = "phone_$phone"
                        val isNewDifferentOwner = authPrefs.sellerOwnerKey.isNotBlank() &&
                            authPrefs.sellerOwnerKey != newOwnerKey
                        isGuestSession = false
                        authNotice = null
                        coroutineScope.launch {
                            localRepository.saveUserProfile(
                                profile = storedProfile.copy(
                                    buyerName = fullName,
                                    whatsappNumber = "+256 $phone",
                                ),
                                authSnapshot = AuthPrefsSnapshot(
                                    registeredAccount = account,
                                    isSignedIn = true,
                                    isGuest = false,
                                ),
                                overrideSellerOwnerKey = newOwnerKey,
                                resetSellerDetails = isNewDifferentOwner,
                            )
                        }
                    },
                    onLocalSignIn = { _, _ ->
                        val existing = authPrefs.registeredAccount
                        if (existing != null) {
                            isGuestSession = false
                            authNotice = null
                            coroutineScope.launch {
                                localRepository.saveUserProfile(
                                    profile = storedProfile.copy(
                                        buyerName = existing.fullName.ifBlank { storedProfile.buyerName },
                                        whatsappNumber = if (existing.phone.isNotBlank()) "+256 ${existing.phone}" else storedProfile.whatsappNumber,
                                    ),
                                    authSnapshot = AuthPrefsSnapshot(
                                        registeredAccount = existing,
                                        isSignedIn = true,
                                        isGuest = false,
                                    ),
                                )
                            }
                        }
                    },
                    onContinueAsGuest = {
                        authNotice = null
                        isGuestSession = true
                    },
                )
            }

            AnimatedVisibility(
                visible = isReady && isSessionActive,
                enter = fadeIn(animationSpec = tween(durationMillis = 450)),
                exit = fadeOut(animationSpec = tween(durationMillis = 300)),
            ) {
                val sessionKey = currentUser?.uid
                    ?: if (isLocalSignedIn) "phone_${authPrefs.registeredAccount?.phone.orEmpty()}" else "guest"
                key(sessionKey) {
                    UgashopMarketplaceSession(
                        sessionKey = sessionKey,
                        currentUser = currentUser,
                        isGuestMode = currentUser == null && !isLocalSignedIn && isGuestSession,
                        localAccount = if (currentUser == null && isLocalSignedIn) authPrefs.registeredAccount else null,
                        localRepository = localRepository,
                        notificationProductId = notificationProductId,
                        onConsumeNotificationProduct = onConsumeNotificationProduct,
                        onPromptSignUp = { notice ->
                            authNotice = notice
                            isGuestSession = false
                        },
                        onLogout = {
                            isLoggingOut = true
                            isGuestSession = false
                            authNotice = null
                            coroutineScope.launch {
                                localRepository.saveUserProfile(
                                    profile = storedProfile,
                                    authSnapshot = AuthPrefsSnapshot(
                                        registeredAccount = authPrefs.registeredAccount,
                                        isSignedIn = false,
                                        isGuest = false,
                                    ),
                                )
                            }
                            GoogleAuthHelper.signOut(
                                credentialManager = credentialManager,
                                scope = coroutineScope,
                                onSignOutComplete = {
                                    isLoggingOut = false
                                },
                            )
                        },
                    )
                }
            }

            AnimatedVisibility(
                visible = !isReady,
                enter = fadeIn(animationSpec = tween(durationMillis = 150)),
                exit = fadeOut(animationSpec = tween(durationMillis = 450)),
            ) {
                SplashScreen()
            }
        }
    }
}

@Composable
private fun UgashopMarketplaceSession(
    sessionKey: String,
    currentUser: FirebaseUser?,
    isGuestMode: Boolean,
    localAccount: RegisteredAccount?,
    localRepository: UgashopRepository,
    notificationProductId: String?,
    onConsumeNotificationProduct: () -> Unit,
    onPromptSignUp: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val databaseId = remember(appContext) {
        appContext.getString(R.string.firestore_database_id)
    }
    val connectivityMonitor = remember(appContext) { NetworkConnectivityMonitor(appContext) }

    DisposableEffect(connectivityMonitor) {
        onDispose {
            connectivityMonitor.unregister()
        }
    }

    val viewModel: UgashopViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val firestoreRepo = if (currentUser != null && FirebaseApp.getApps(appContext).isNotEmpty()) {
                    runCatching {
                        FirestoreRepository(FirebaseFirestore.getInstance(databaseId))
                    }.getOrNull()
                } else {
                    null
                }
                UgashopViewModel(
                    currentUserId = currentUser?.uid,
                    currentUserDisplayName = currentUser?.displayName,
                    currentUserEmail = currentUser?.email,
                    isGuestMode = isGuestMode,
                    localAccount = localAccount,
                    localRepository = localRepository,
                    firestoreRepository = firestoreRepo,
                    connectivityMonitor = connectivityMonitor,
                    resolveLocation = { DeviceLocationHelper.fetchCurrentLocation(appContext) },
                    searchPlace = { query -> DeviceLocationHelper.searchPlaceByName(appContext, query) },
                    sendArrivalNotification = { product, originCity, arrivedCity, distanceKm ->
                        LocationDealNotifier.showArrivalDealNotification(
                            context = appContext,
                            product = product,
                            originCity = originCity,
                            arrivedCity = arrivedCity,
                            distanceKm = distanceKm,
                        )
                    },
                )
            }
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: UgashopRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var hasNotifPermission by remember {
        mutableStateOf(LocationDealNotifier.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted || LocationDealNotifier.hasNotificationPermission(context)
        coroutineScope.launch {
            if (hasNotifPermission) {
                snackbarHostState.showSnackbar("Arrival deal alerts enabled!")
            } else {
                snackbarHostState.showSnackbar("Allow notifications in Settings for arrival deal alerts.")
            }
        }
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !LocationDealNotifier.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun triggerLocationResolve() {
        viewModel.resolveDeviceLocation { result ->
            coroutineScope.launch {
                when (result) {
                    is LocationLookupResult.Success -> {
                        snackbarHostState.showSnackbar("Location set to ${result.areaName}")
                    }
                    LocationLookupResult.LocationServicesDisabled -> {
                        val action = snackbarHostState.showSnackbar(
                            message = "Device Location (GPS) is turned off.",
                            actionLabel = "Turn On",
                        )
                        if (action == SnackbarResult.ActionPerformed) {
                            DeviceLocationHelper.openLocationSettings(context)
                        }
                    }
                    is LocationLookupResult.Unavailable -> {
                        snackbarHostState.showSnackbar(result.reason)
                    }
                    LocationLookupResult.PermissionMissing -> Unit
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            DeviceLocationHelper.hasLocationPermission(context)
        if (granted) {
            triggerLocationResolve()
        } else {
            viewModel.reportLocationPermissionDenied()
            coroutineScope.launch {
                val action = snackbarHostState.showSnackbar(
                    message = "Location permission refused. Enable it in Settings.",
                    actionLabel = "Settings",
                )
                if (action == SnackbarResult.ActionPerformed) {
                    DeviceLocationHelper.openAppSettings(context)
                }
            }
        }
    }

    LaunchedEffect(notificationProductId) {
        val targetId = notificationProductId
        if (!targetId.isNullOrBlank()) {
            navController.navigate(UgashopRoutes.details(targetId)) {
                launchSingleTop = true
            }
            onConsumeNotificationProduct()
        }
    }

    val activeBottomTab = when {
        currentRoute == UgashopRoutes.HOME -> BottomTab.HOME
        currentRoute == UgashopRoutes.CATEGORIES -> BottomTab.CATEGORIES
        currentRoute == UgashopRoutes.SELL -> BottomTab.SELL
        currentRoute == UgashopRoutes.CHAT -> BottomTab.CHAT
        currentRoute == UgashopRoutes.ACCOUNT ||
            currentRoute == UgashopRoutes.SELLER_VERIFICATION -> BottomTab.PROFILE
        else -> BottomTab.HOME
    }

    val showBottomBar = currentRoute != UgashopRoutes.SELLER_VERIFICATION &&
        !(currentRoute == UgashopRoutes.CHAT && uiState.activeChatId != null)

    fun navigateTopTab(tab: BottomTab) {
        if (tab == BottomTab.SELL && uiState.auth.isGuest) {
            onPromptSignUp("Sign in or create an account to become a seller and post items.")
            return
        }
        val target = when (tab) {
            BottomTab.HOME -> UgashopRoutes.HOME
            BottomTab.CATEGORIES -> UgashopRoutes.CATEGORIES
            BottomTab.SELL -> UgashopRoutes.SELL
            BottomTab.CHAT -> UgashopRoutes.CHAT
            BottomTab.PROFILE -> UgashopRoutes.ACCOUNT
        }
        if (tab == BottomTab.CHAT) {
            viewModel.selectChatThread(null)
        }
        navController.navigate(target) {
            popUpTo(UgashopRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openAlertDestination(alert: NotificationAlert) {
        viewModel.markNotificationRead(alert.id)
        viewModel.setNotificationsOpen(false)
        val matchedId = alert.matchedProductId
        val targetQuery = alert.targetQuery
        if (!matchedId.isNullOrBlank()) {
            navController.navigate(UgashopRoutes.details(matchedId)) {
                launchSingleTop = true
            }
        } else if (!targetQuery.isNullOrBlank()) {
            viewModel.startSearch(query = targetQuery)
            navController.navigate(UgashopRoutes.SEARCH)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = UgashopCreamBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 96.dp),
                )
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = UgashopRoutes.HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(UgashopRoutes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onOpenLocationPicker = { viewModel.setLocationDropdownOpen(true) },
                        onOpenNotifications = { viewModel.setNotificationsOpen(true) },
                        onOpenCart = { navController.navigate(UgashopRoutes.CART) },
                        onSearchClick = {
                            viewModel.startSearch(query = "", category = null, shopName = null)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                        onCategoryClick = { category ->
                            viewModel.selectCategory(category)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                        onMoreCategoriesClick = {
                            navigateTopTab(BottomTab.CATEGORIES)
                        },
                        onSeeAllDealsClick = {
                            viewModel.startSearch(query = "", category = null, shopName = null)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                        onProductClick = { product ->
                            navController.navigate(UgashopRoutes.details(product.id))
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onResetLocation = { viewModel.selectLocation("Kampala, Uganda") },
                        onOpenLikedOffline = {
                            viewModel.requestAccountTab(1)
                            navigateTopTab(BottomTab.PROFILE)
                        },
                        onOpenArrivalAlert = { alert ->
                            openAlertDestination(alert)
                        },
                        onDismissArrivalBanner = {
                            viewModel.dismissArrivalBanner()
                        },
                    )
                }

                composable(UgashopRoutes.CATEGORIES) {
                    CategoriesScreen(
                        uiState = uiState,
                        onOpenLocationPicker = { viewModel.setLocationDropdownOpen(true) },
                        onOpenNotifications = { viewModel.setNotificationsOpen(true) },
                        onCategorySelected = { category ->
                            viewModel.selectCategory(category)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                        onBrowseAllClick = {
                            viewModel.startSearch(query = "", category = null, shopName = null)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                    )
                }

                composable(UgashopRoutes.SEARCH) {
                    SearchResultsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onSelectSort = { viewModel.selectSort(it) },
                        onToggleAreaChip = { viewModel.toggleAreaChip(it) },
                        onClearCategoryOrShop = {
                            viewModel.selectCategory(null)
                        },
                        onProductClick = { product ->
                            navController.navigate(UgashopRoutes.details(product.id))
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onAddToCart = { product ->
                            viewModel.addToCart(product.id)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Added ${product.name} to cart")
                            }
                        },
                        onOpenLikedOffline = {
                            viewModel.requestAccountTab(1)
                            navigateTopTab(BottomTab.PROFILE)
                        },
                    )
                }

                composable(
                    route = UgashopRoutes.DETAILS,
                    arguments = listOf(navArgument("productId") { type = NavType.StringType }),
                ) { entry ->
                    val productId = Uri.decode(entry.arguments?.getString("productId") ?: "")
                    val product = viewModel.findProductById(productId) ?: uiState.allProducts.first()
                    val similar = remember(product.id, uiState.allProducts, uiState.isOnline) {
                        viewModel.getSimilarProducts(product)
                    }
                    ProductDetailsScreen(
                        product = product,
                        isLowestPrice = uiState.lowestPriceIds.contains(product.id),
                        isFavorite = uiState.favoriteIds.contains(product.id),
                        similarProducts = similar,
                        lowestPriceIds = uiState.lowestPriceIds,
                        favoriteIds = uiState.favoriteIds,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onViewShop = { shopName ->
                            viewModel.selectShop(shopName)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                        onAddToCart = { item ->
                            viewModel.addToCart(item.id)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Added ${item.name} to cart")
                            }
                        },
                        onChatSeller = { item ->
                            if (uiState.auth.isGuest) {
                                onPromptSignUp("Sign in or create an account to chat directly with ${item.shopName}.")
                            } else {
                                viewModel.openChatForProduct(item)
                                navController.navigate(UgashopRoutes.CHAT) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onBuyNow = { item ->
                            if (uiState.auth.isGuest) {
                                onPromptSignUp("Sign in or create an account to buy items on Ugashop.")
                            } else {
                                viewModel.addToCart(item.id)
                                navController.navigate(UgashopRoutes.CART)
                            }
                        },
                        onSelectProduct = { next ->
                            navController.navigate(UgashopRoutes.details(next.id))
                        },
                    )
                }

                // SELL TAB — Gated by Google Auth + Seller Verification Status!
                composable(UgashopRoutes.SELL) {
                    if (uiState.auth.isGuest) {
                        SellerVerificationGateScreen(
                            status = SellerVerificationStatus.UNVERIFIED,
                            onStartVerification = {
                                onPromptSignUp("Sign in or create an account to become a seller and post items.")
                            },
                            onGoBack = { navigateTopTab(BottomTab.HOME) },
                        )
                    } else {
                        when (uiState.sellerStatus) {
                            SellerVerificationStatus.APPROVED,
                            SellerVerificationStatus.PENDING_REVIEW,
                            -> {
                                PostItemScreen(
                                    userProfile = uiState.userProfile,
                                    onBack = { navigateTopTab(BottomTab.HOME) },
                                    onSubmitItem = { name, category, price, condition, desc, shop, whatsapp, area, imgs, delivery ->
                                        viewModel.postNewItem(
                                            name = name,
                                            category = category,
                                            priceUgx = price,
                                            condition = condition,
                                            description = desc,
                                            shopName = shop,
                                            whatsappNumber = whatsapp,
                                            locationArea = area,
                                            imageUrls = imgs,
                                            freeDelivery = delivery,
                                        )
                                        navigateTopTab(BottomTab.HOME)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Posted \"$name\" on Ugashop!")
                                        }
                                    },
                                )
                            }

                            SellerVerificationStatus.UNVERIFIED,
                            SellerVerificationStatus.REJECTED,
                            -> {
                                SellerVerificationGateScreen(
                                    status = uiState.sellerStatus,
                                    onStartVerification = {
                                        navController.navigate(UgashopRoutes.SELLER_VERIFICATION)
                                    },
                                    onGoBack = { navigateTopTab(BottomTab.HOME) },
                                )
                            }
                        }
                    }
                }

                composable(UgashopRoutes.CART) {
                    CartScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onProductClick = { product ->
                            navController.navigate(UgashopRoutes.details(product.id))
                        },
                        onUpdateQuantity = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                        onClearCart = { viewModel.clearCart() },
                        onCheckout = { method, deliveryFee ->
                            if (uiState.auth.isGuest) {
                                onPromptSignUp("Sign in or create an account to complete your Ugashop order.")
                                null
                            } else {
                                viewModel.placeOrder(method, deliveryFee)
                            }
                        },
                        onBrowseDeals = {
                            viewModel.startSearch(query = "", category = null, shopName = null)
                            navController.navigate(UgashopRoutes.SEARCH)
                        },
                    )
                }

                composable(UgashopRoutes.CHAT) {
                    ChatScreen(
                        threads = uiState.chatThreads,
                        activeThreadId = uiState.activeChatId,
                        onSelectThread = { threadId ->
                            if (uiState.auth.isGuest && threadId != null) {
                                onPromptSignUp("Sign in or create an account to chat with Ugandan sellers.")
                            } else {
                                viewModel.selectChatThread(threadId)
                            }
                        },
                        onSendMessage = { threadId, text ->
                            if (uiState.auth.isGuest) {
                                onPromptSignUp("Sign in or create an account to send messages to sellers.")
                            } else {
                                viewModel.sendChatMessage(threadId, text)
                            }
                        },
                        onSendVoiceNote = { threadId, audioUri, durationSec ->
                            if (uiState.auth.isGuest) {
                                onPromptSignUp("Sign in or create an account to send voice notes to sellers.")
                            } else {
                                viewModel.sendVoiceNote(threadId, audioUri, durationSec)
                            }
                        },
                    )
                }

                composable(UgashopRoutes.ACCOUNT) {
                    AccountScreen(
                        uiState = uiState,
                        onProductClick = { product ->
                            navController.navigate(UgashopRoutes.details(product.id))
                        },
                        onDeletePostedItem = { viewModel.deletePostedItem(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onPostNewClick = { navigateTopTab(BottomTab.SELL) },
                        onBecomeSellerClick = {
                            if (uiState.auth.isGuest) {
                                onPromptSignUp("Sign in or create an account to become a verified seller.")
                            } else {
                                if (uiState.sellerStatus == SellerVerificationStatus.REJECTED) {
                                    viewModel.resetVerificationForResubmit()
                                }
                                navController.navigate(UgashopRoutes.SELLER_VERIFICATION)
                            }
                        },
                        onGuestSignUpClick = {
                            onPromptSignUp("Sign in with Google or Phone to sync your liked items and alerts across Uganda.")
                        },
                        onLogoutClick = onLogout,
                        onUpdateProfile = { buyer, shop, phone, notif ->
                            viewModel.updateUserProfile(buyer, shop, phone, notif)
                        },
                        onConsumeRequestedTab = {
                            viewModel.requestAccountTab(null)
                        },
                    )
                }

                composable(UgashopRoutes.SELLER_VERIFICATION) {
                    SellerVerificationScreen(
                        existingApplication = uiState.currentUserApplication,
                        defaultShopName = uiState.userProfile.shopName,
                        defaultFullName = uiState.userProfile.buyerName,
                        onBackExit = { navController.popBackStack() },
                        onSubmitForReview = { app ->
                            viewModel.submitSellerApplication(app)
                            navController.navigate(UgashopRoutes.SELL) {
                                popUpTo(UgashopRoutes.SELLER_VERIFICATION) { inclusive = true }
                            }
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Verified Seller activated! You can now add products.")
                            }
                        },
                    )
                }
            }
        }

        if (showBottomBar) {
            UgashopBottomNavBar(
                activeTab = activeBottomTab,
                unreadChatCount = uiState.chatThreads.size,
                onSelectTab = { tab -> navigateTopTab(tab) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        LocationDropdownOverlay(
            visible = uiState.isLocationDropdownOpen,
            selectedLocation = uiState.userProfile.selectedLocation,
            usingCurrentLocation = uiState.usingCurrentLocationLabel,
            isLocating = uiState.isLocating,
            detectedGpsLabel = uiState.detectedGpsLabel,
            locationError = uiState.locationError,
            onSelectLocation = { area -> viewModel.selectLocation(area) },
            onSearchLocation = { query -> viewModel.searchAndSelectLocation(query) },
            onUseCurrentLocation = {
                if (DeviceLocationHelper.hasLocationPermission(context)) {
                    triggerLocationResolve()
                } else {
                    locationPermissionLauncher.launch(DeviceLocationHelper.REQUIRED_PERMISSIONS)
                }
            },
            onOpenSettings = {
                if (DeviceLocationHelper.hasLocationPermission(context) && !DeviceLocationHelper.isLocationEnabled(context)) {
                    DeviceLocationHelper.openLocationSettings(context)
                } else {
                    DeviceLocationHelper.openAppSettings(context)
                }
            },
            onDismiss = { viewModel.setLocationDropdownOpen(false) },
        )

        NotificationsSheet(
            visible = uiState.isNotificationsOpen,
            notifications = uiState.notifications,
            isOnline = uiState.isOnline,
            hasNotificationPermission = hasNotifPermission,
            onRequestNotificationPermission = { requestNotificationPermissionIfNeeded() },
            onSimulateRubiriziToKampala = {
                requestNotificationPermissionIfNeeded()
                viewModel.simulateRubiriziToKampalaTrip()
            },
            onDismiss = { viewModel.setNotificationsOpen(false) },
            onAlertClick = { alert ->
                openAlertDestination(alert)
            },
        )
    }
}
