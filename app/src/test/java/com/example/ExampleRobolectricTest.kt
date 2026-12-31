package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.UgandaMockData
import com.example.data.UgashopRepository
import com.example.data.local.UgashopDatabase
import com.example.model.AuthProvider
import com.example.model.MobileMoneyCarrier
import com.example.model.Product
import com.example.model.RegisteredAccount
import com.example.model.SellerApplication
import com.example.model.SellerVerificationStatus
import com.example.model.UserProfile
import com.example.util.GoogleAuthHelper
import com.example.util.LocationLookupResult
import com.example.util.NationalIdScanner
import com.example.util.NetworkConnectivityMonitor
import com.example.util.VoiceNoteHelper
import com.example.viewmodel.UgashopViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun clearDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking(Dispatchers.IO) {
            UgashopDatabase.getInstance(context).clearAllTables()
        }
    }

    private fun advancePastSplashToAuth() {
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(3_500L)
        composeRule.runOnUiThread {
            ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.runOnUiThread {
                ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            }
            composeRule.onAllNodesWithTag("auth_screen")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("auth_screen").assertIsDisplayed()
    }

    @Test
    fun `launch MainActivity transitions from splash to auth and home without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())

        advancePastSplashToAuth()

        composeRule.onNodeWithTag("auth_list")
            .performScrollToNode(hasTestTag("continue_guest_button"))
        composeRule.onNodeWithTag("continue_guest_button").performClick()

        composeRule.mainClock.advanceTimeBy(1_000L)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.runOnUiThread {
                ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            }
            composeRule.onAllNodesWithTag("location_selector_button")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("location_selector_button").assertIsDisplayed()
        composeRule.onNodeWithTag("notifications_button").assertIsDisplayed()
    }

    @Test
    fun `phone sign up and location dropdown search work cleanly`() {
        advancePastSplashToAuth()

        composeRule.onNodeWithTag("auth_mode_signup").performClick()
        composeRule.onNodeWithTag("auth_name_input").performTextInput("Grace Namukasa")
        composeRule.onNodeWithTag("auth_phone_input").performTextInput("0772410885")
        composeRule.onNodeWithTag("auth_password_input").performTextInput("pass1234")
        composeRule.onNodeWithTag("auth_list")
            .performScrollToNode(hasTestTag("phone_auth_submit_button"))
        composeRule.onNodeWithTag("phone_auth_submit_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.mainClock.advanceTimeBy(200L)
            composeRule.runOnUiThread {
                ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            }
            composeRule.onAllNodesWithTag("location_selector_button")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("location_selector_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onAllNodesWithTag("location_search_input")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("location_search_input").performTextInput("Fort Portal")
        composeRule.onNodeWithTag("location_search_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.mainClock.advanceTimeBy(200L)
            composeRule.runOnUiThread {
                ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            }
            composeRule.onAllNodesWithTag("location_dropdown_sheet")
                .fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("location_selector_button").assertTextContains("Fort Portal")
    }

    @Test
    fun `national id scanner validates Ugandan NIN age OCR match and carrier prefix`() {
        val sampleScan = NationalIdScanner.parseRecognizedIdText(
            rawText = "REPUBLIC OF UGANDA\nMUGISHA\nBRIAN\nCM92015108452K\n14/05/1992",
            imageWidth = 1200,
            imageHeight = 760,
        )
        assertEquals("CM92015108452K", sampleScan.extractedNin)
        assertEquals("14/05/1992", sampleScan.extractedDob)

        val valid = NationalIdScanner.validateUgandanNationalId(
            fullName = "Mugisha Brian",
            nin = "CM92015108452K",
            dob = "14/05/1992",
            idFrontScan = sampleScan,
            idBackScan = null,
            hasFrontImage = true,
            hasBackImage = true,
        )
        assertTrue("Expected valid National ID verification: ${valid.errors}", valid.isValid)

        val yearMismatch = NationalIdScanner.validateUgandanNationalId(
            fullName = "Mugisha Brian",
            nin = "CM95015108452K",
            dob = "14/05/1992",
            idFrontScan = sampleScan,
            idBackScan = null,
            hasFrontImage = true,
            hasBackImage = true,
        )
        assertFalse("Mismatched NIN year and OCR NIN should fail", yearMismatch.isValid)

        val ocrNameMismatch = NationalIdScanner.validateUgandanNationalId(
            fullName = "Kato Emmanuel",
            nin = "CM92015108452K",
            dob = "14/05/1992",
            idFrontScan = sampleScan,
            idBackScan = null,
            hasFrontImage = true,
            hasBackImage = true,
        )
        assertFalse("Mismatched name against scanned ID should fail", ocrNameMismatch.isValid)

        assertNull(NationalIdScanner.validateMobileMoneyCarrier(MobileMoneyCarrier.MTN, "772345678"))
        assertNull(NationalIdScanner.validateMobileMoneyCarrier(MobileMoneyCarrier.AIRTEL, "701345678"))
        assertNotNull(NationalIdScanner.validateMobileMoneyCarrier(MobileMoneyCarrier.MTN, "701345678"))
        assertNotNull(NationalIdScanner.validateMobileMoneyCarrier(MobileMoneyCarrier.AIRTEL, "772345678"))
    }

    @Test
    fun `verified seller status and posted items persist across user switches`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UgashopRepository(UgashopDatabase.getInstance(context).ugashopDao())

        runBlocking(Dispatchers.IO) {
            val account = RegisteredAccount(
                fullName = "Nakato Sarah",
                phone = "772112233",
                email = "",
                password = "secret",
                provider = AuthProvider.PHONE,
            )
            repo.saveUserProfile(
                profile = UserProfile(buyerName = "Nakato Sarah", whatsappNumber = "+256 772112233"),
                authSnapshot = com.example.data.AuthPrefsSnapshot(
                    registeredAccount = account,
                    isSignedIn = true,
                    isGuest = false,
                ),
                overrideSellerOwnerKey = "phone_772112233",
            )
            repo.saveSellerVerification(
                profile = UserProfile(
                    buyerName = "NAKATO SARAH",
                    shopName = "Sarah Fashion Hub",
                    whatsappNumber = "+256 772112233",
                    sellerAvatarUri = "file:///data/user/0/selfie.jpg",
                ),
                application = SellerApplication(
                    id = "app_user_current",
                    shopName = "Sarah Fashion Hub",
                    district = "Kampala",
                    town = "Kikuubo",
                    streetAddress = "Nabugabo Rd",
                    gpsPinLabel = "0.3133 N, 32.5815 E",
                    shopFrontPhotoUri = "file:///shop.jpg",
                    idFrontPhotoUri = "file:///front.jpg",
                    idBackPhotoUri = "file:///back.jpg",
                    nationalIdFullName = "NAKATO SARAH",
                    nin = "CF94015108452K",
                    dateOfBirth = "10/03/1994",
                    carrier = MobileMoneyCarrier.MTN,
                    phoneNumber = "772112233",
                    mobileMoneyName = "NAKATO SARAH",
                    selfiePhotoUri = "file:///data/user/0/selfie.jpg",
                    status = SellerVerificationStatus.APPROVED,
                    submittedAtLabel = "Verified",
                    isCurrentUser = true,
                ),
                ownerKey = "phone_772112233",
            )

            // Updating location must NOT wipe seller verification status
            repo.saveUserProfile(
                profile = UserProfile(
                    selectedLocation = "Mbarara",
                    currentCity = "Mbarara",
                    buyerName = "NAKATO SARAH",
                    shopName = "Sarah Fashion Hub",
                ),
            )

            val savedPrefs = repo.authPrefs.first()
            assertTrue(savedPrefs.isSignedIn)
            assertEquals(SellerVerificationStatus.APPROVED, savedPrefs.sellerStatus)
            assertEquals("file:///data/user/0/selfie.jpg", savedPrefs.sellerSelfieUri)

            val product = Product(
                id = "posted_test_1",
                name = "Solar Inverter 1500W",
                compareKey = "solar-inverter-1500w",
                category = "Electronics",
                priceUgx = 380_000L,
                description = "Heavy duty inverter",
                shopName = "Sarah Fashion Hub",
                isVerifiedShop = true,
                locationArea = "Kikuubo",
                city = "Kampala",
                distanceKm = 0.8,
                rating = 4.9,
                whatsappNumber = "256772112233",
                imageUrls = listOf("file:///item.jpg"),
                createdAtMillis = 1_735_000_000_000L,
                isUserPosted = true,
                ownerId = "phone_772112233",
                sellerAvatarUri = "file:///data/user/0/selfie.jpg",
            )
            repo.addPostedProduct(product)

            val catalog = repo.allProducts.first()
            assertTrue(catalog.any { it.id == "posted_test_1" && it.sellerAvatarUri == "file:///data/user/0/selfie.jpg" })

            // Nearest distance calculation around Rubirizi places Rubirizi closer than Kampala
            val (rubLat, rubLng) = UgandaMockData.coordinatesForArea("Rubirizi")
            val (klaLat, klaLng) = UgandaMockData.coordinatesForArea("Kikuubo")
            val rubDist = UgandaMockData.distanceKm(rubLat, rubLng, rubLat, rubLng)
            val klaDist = UgandaMockData.distanceKm(rubLat, rubLng, klaLat, klaLng)
            assertTrue("Expected Rubirizi ($rubDist km) closer than Kampala ($klaDist km)", rubDist < klaDist)
        }
    }

    @Test
    fun `exact Google account validator and voice note helper work properly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Exact Google account matching
        assertNull(GoogleAuthHelper.validateExactGoogleAccount(null, "buyer@gmail.com"))
        assertNull(GoogleAuthHelper.validateExactGoogleAccount("", "buyer@gmail.com"))
        assertNull(GoogleAuthHelper.validateExactGoogleAccount("Buyer@Gmail.com", "buyer@gmail.com"))
        val mismatch = GoogleAuthHelper.validateExactGoogleAccount("signup@gmail.com", "other@gmail.com")
        assertNotNull(mismatch)
        assertTrue(mismatch!!.contains("signup@gmail.com"))

        // Voice note formatting & file output
        assertEquals("0:00", VoiceNoteHelper.formatDuration(0))
        assertEquals("0:07", VoiceNoteHelper.formatDuration(7))
        assertEquals("1:05", VoiceNoteHelper.formatDuration(65))
        assertEquals("2:05", VoiceNoteHelper.formatDuration(125))
        assertEquals("0:00", VoiceNoteHelper.formatDuration(-5))

        val outputFile = VoiceNoteHelper.createOutputFile(context)
        assertEquals("ugashop_voice", outputFile.parentFile?.name)
        assertTrue(outputFile.name.endsWith(".m4a"))
        assertTrue(outputFile.parentFile?.exists() == true)
    }

    @Test
    fun `chat refreshes product details and displays shop face first with voice button`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UgashopRepository(UgashopDatabase.getInstance(context).ugashopDao())
        val monitor = NetworkConnectivityMonitor(context)
        try {
            val vm = UgashopViewModel(
                currentUserId = null,
                currentUserDisplayName = "Buyer Test",
                currentUserEmail = null,
                isGuestMode = false,
                localAccount = RegisteredAccount(
                    fullName = "Buyer Test",
                    phone = "772000111",
                    email = "",
                    password = "pass",
                    provider = AuthProvider.PHONE,
                ),
                localRepository = repo,
                firestoreRepository = null,
                connectivityMonitor = monitor,
                resolveLocation = { LocationLookupResult.Unavailable("Test") },
                sendArrivalNotification = { _, _, _, _ -> false },
            )

            val updatedItem = Product(
                id = "techhub_new_tv",
                name = "Smart TV 43 Inch 4K",
                compareKey = "smart-tv-43-4k",
                category = "Electronics",
                priceUgx = 980_000L,
                description = "Brand new smart TV",
                shopName = "TechHub UG",
                isVerifiedShop = true,
                locationArea = "Kampala Rd",
                city = "Kampala",
                distanceKm = 0.5,
                rating = 4.8,
                whatsappNumber = "256772410885",
                imageUrls = listOf("https://example.com/tv.jpg"),
                createdAtMillis = 1_735_100_000_000L,
                sellerAvatarUri = "file:///data/user/0/techhub_face.jpg",
            )
            val threadId = vm.openChatForProduct(updatedItem)
            assertEquals("chat_1", threadId)
            vm.sendVoiceNote(threadId, "/data/user/0/voice_test.m4a", 6)

            val latestState = AtomicReference(vm.uiState.value)
            val collectScope = CoroutineScope(Dispatchers.Default)
            val collectJob = collectScope.launch {
                vm.uiState.collect { latestState.set(it) }
            }
            try {
                composeRule.waitUntil(timeoutMillis = 5_000L) {
                    composeRule.mainClock.advanceTimeBy(100L)
                    composeRule.runOnUiThread { ShadowLooper.runUiThreadTasksIncludingDelayedTasks() }
                    latestState.get().chatThreads.any {
                        it.id == threadId &&
                            it.productName == "Smart TV 43 Inch 4K" &&
                            it.messages.any { msg -> msg.audioUri == "/data/user/0/voice_test.m4a" }
                    }
                }
                val thread = latestState.get().chatThreads.first { it.id == threadId }
                assertEquals(980_000L, thread.productPriceUgx)
                assertEquals("https://example.com/tv.jpg", thread.productImageUrl)
                assertEquals("file:///data/user/0/techhub_face.jpg", thread.sellerAvatarUri)
                assertTrue(thread.messages.any { it.audioUri == "/data/user/0/voice_test.m4a" && it.audioDurationSec == 6 })
            } finally {
                collectJob.cancel()
                collectScope.cancel()
            }
        } finally {
            monitor.unregister()
        }

        // Verify Chat UI shows shop hero face card first and voice note record button
        advancePastSplashToAuth()
        composeRule.onNodeWithTag("auth_mode_signup").performClick()
        composeRule.onNodeWithTag("auth_name_input").performTextInput("Grace Namukasa")
        composeRule.onNodeWithTag("auth_phone_input").performTextInput("0772410885")
        composeRule.onNodeWithTag("auth_password_input").performTextInput("pass1234")
        composeRule.onNodeWithTag("auth_list")
            .performScrollToNode(hasTestTag("phone_auth_submit_button"))
        composeRule.onNodeWithTag("phone_auth_submit_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.mainClock.advanceTimeBy(200L)
            composeRule.runOnUiThread { ShadowLooper.runUiThreadTasksIncludingDelayedTasks() }
            composeRule.onAllNodesWithTag("nav_chat").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_chat").performClick()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.mainClock.advanceTimeBy(150L)
            composeRule.onAllNodesWithTag("chat_thread_chat_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("chat_thread_chat_1").performClick()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.mainClock.advanceTimeBy(150L)
            composeRule.onAllNodesWithTag("chat_shop_hero_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("chat_shop_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_hero_shop_face").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_item_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_voice_record_button").assertIsDisplayed()
    }
}
