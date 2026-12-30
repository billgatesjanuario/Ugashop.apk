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
import com.example.data.local.UgashopDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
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

        // Scroll AuthScreen LazyColumn to Continue as Guest button and tap it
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
}
