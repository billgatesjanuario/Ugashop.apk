package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `launch MainActivity transitions from splash to auth and home without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())

        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()

        // Advance both Compose frame clock and Android looper past the 2.5s splash delay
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
}
